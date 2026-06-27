package com.sansaweigh.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sansaweigh.domain.CategoriaPeso;
import com.sansaweigh.domain.EstadoPesaje;
import com.sansaweigh.dto.EstadoUpdateRequest;
import com.sansaweigh.dto.PesajeRequest;
import com.sansaweigh.dto.PesajeResponse;
import com.sansaweigh.exception.BalanzaPrimaException;
import com.sansaweigh.exception.IllegalWeighingStateException;
import com.sansaweigh.exception.PesoExcedeCapacidadException;
import com.sansaweigh.exception.RestriccionHorariaException;
import com.sansaweigh.service.WeighingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WeighingController.class)
class WeighingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeighingService service;

    @Autowired
    private ObjectMapper objectMapper;

    private PesajeResponse buildResponse() {
        return PesajeResponse.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.INGRESADO)
                .createdAt(LocalDateTime.of(2026, 6, 26, 12, 0))
                .build();
    }

    @Test
    void registrar_validRequest_shouldReturn201() throws Exception {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100").packageId("PKG-001").pesoKg(5.0).build();

        when(service.registrarPesaje(any(PesajeRequest.class))).thenReturn(buildResponse());

        mockMvc.perform(post("/api/pesajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.categoriaPeso").value("LIVIANO"));
    }

    @Test
    void registrar_invalidRequest_shouldReturn400() throws Exception {
        PesajeRequest request = new PesajeRequest();

        mockMvc.perform(post("/api/pesajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrar_negativePeso_shouldReturn400() throws Exception {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100").packageId("PKG-001").pesoKg(-5.0).build();

        mockMvc.perform(post("/api/pesajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registrar_restriccionHoraria_shouldReturn403() throws Exception {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100").packageId("PKG-001").pesoKg(100.0).build();

        when(service.registrarPesaje(any())).thenThrow(new RestriccionHorariaException("Horario nocturno"));

        mockMvc.perform(post("/api/pesajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Horario nocturno"));
    }

    @Test
    void registrar_balanzaPrima_shouldReturn403() throws Exception {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("7").packageId("PKG-001").pesoKg(100.0).build();

        when(service.registrarPesaje(any())).thenThrow(new BalanzaPrimaException("Balanza prima"));

        mockMvc.perform(post("/api/pesajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrar_pesoExcede_shouldReturn400() throws Exception {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100").packageId("PKG-001").pesoKg(500.0).build();

        when(service.registrarPesaje(any())).thenThrow(new PesoExcedeCapacidadException("Excede capacidad"));

        mockMvc.perform(post("/api/pesajes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarEstado_validTransition_shouldReturn200() throws Exception {
        PesajeResponse response = buildResponse();
        response.setEstadoActual(EstadoPesaje.PESADO);

        when(service.actualizarEstado(eq("1"), eq(EstadoPesaje.PESADO))).thenReturn(response);

        EstadoUpdateRequest updateReq = new EstadoUpdateRequest(EstadoPesaje.PESADO);

        mockMvc.perform(put("/api/pesajes/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoActual").value("PESADO"));
    }

    @Test
    void actualizarEstado_invalidTransition_shouldReturn400() throws Exception {
        when(service.actualizarEstado(eq("1"), eq(EstadoPesaje.APROBADO)))
                .thenThrow(new IllegalWeighingStateException("Transición no permitida"));

        EstadoUpdateRequest updateReq = new EstadoUpdateRequest(EstadoPesaje.APROBADO);

        mockMvc.perform(put("/api/pesajes/1/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void obtenerPorId_shouldReturn200() throws Exception {
        when(service.obtenerPorId("1")).thenReturn(buildResponse());

        mockMvc.perform(get("/api/pesajes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void obtenerTodos_shouldReturn200() throws Exception {
        when(service.obtenerTodos()).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/api/pesajes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void filtrarPorFechas_shouldReturn200() throws Exception {
        when(service.obtenerPorFechas(any(), any())).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/api/pesajes/filtrar")
                        .param("desde", "2026-01-01T00:00:00")
                        .param("hasta", "2026-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void obtenerPorEstado_shouldReturn200() throws Exception {
        when(service.obtenerPorEstado(EstadoPesaje.INGRESADO)).thenReturn(List.of(buildResponse()));

        mockMvc.perform(get("/api/pesajes/estado/INGRESADO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
