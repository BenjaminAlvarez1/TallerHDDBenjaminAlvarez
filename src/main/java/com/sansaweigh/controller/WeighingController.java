package com.sansaweigh.controller;

import com.sansaweigh.domain.EstadoPesaje;
import com.sansaweigh.dto.EstadoUpdateRequest;
import com.sansaweigh.dto.PesajeRequest;
import com.sansaweigh.dto.PesajeResponse;
import com.sansaweigh.service.WeighingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/pesajes")
@Tag(name = "Pesajes", description = "Operaciones de pesaje SansaWeigh")
public class WeighingController {

    private final WeighingService service;

    public WeighingController(WeighingService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo pesaje")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pesaje registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "Restricción de negocio")
    })
    public ResponseEntity<PesajeResponse> registrar(@Valid @RequestBody PesajeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarPesaje(request));
    }

    @PutMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de un pesaje")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado"),
            @ApiResponse(responseCode = "400", description = "Transición no permitida")
    })
    public PesajeResponse actualizarEstado(@PathVariable String id, @Valid @RequestBody EstadoUpdateRequest request) {
        return service.actualizarEstado(id, request.getNuevoEstado());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener pesaje por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pesaje encontrado"),
            @ApiResponse(responseCode = "404", description = "No encontrado")
    })
    public PesajeResponse obtenerPorId(@PathVariable String id) {
        return service.obtenerPorId(id);
    }

    @GetMapping
    @Operation(summary = "Obtener todos los pesajes")
    public List<PesajeResponse> obtenerTodos() {
        return service.obtenerTodos();
    }

    @GetMapping("/filtrar")
    @Operation(summary = "Filtrar pesajes por rango de fechas")
    public List<PesajeResponse> filtrarPorFechas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return service.obtenerPorFechas(desde, hasta);
    }

    @GetMapping("/estado/{estado}")
    @Operation(summary = "Obtener pesajes por estado")
    public List<PesajeResponse> obtenerPorEstado(@PathVariable EstadoPesaje estado) {
        return service.obtenerPorEstado(estado);
    }
}
