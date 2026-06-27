package com.sansaweigh.service;

import com.sansaweigh.client.ExternalScaleClient;
import com.sansaweigh.domain.*;
import com.sansaweigh.dto.PesajeRequest;
import com.sansaweigh.dto.PesajeResponse;
import com.sansaweigh.exception.*;
import com.sansaweigh.repository.RegistroPesajeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeighingServiceTest {

    @Mock
    private RegistroPesajeRepository repository;

    @Mock
    private ExternalScaleClient scaleClient;

    @InjectMocks
    private WeighingService service;

    private ScaleSpecification defaultSpec;

    @BeforeEach
    void setUp() {
        defaultSpec = ScaleSpecification.builder()
                .id("100")
                .name("Test Scale")
                .brand("TestBrand")
                .maxCapacity(1000.0)
                .precision(0.01)
                .lastCalibrationOffset(0.0)
                .build();
    }

    @Test
    void registrarPesaje_liviano_shouldSucceed() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .build();

        when(scaleClient.getScaleSpecification("100")).thenReturn(defaultSpec);
        when(repository.save(any(RegistroPesaje.class))).thenAnswer(inv -> {
            RegistroPesaje r = inv.getArgument(0);
            r.setId("generated-id");
            return r;
        });

        PesajeResponse response = service.registrarPesaje(request);

        assertThat(response.getCategoriaPeso()).isEqualTo(CategoriaPeso.LIVIANO);
        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.INGRESADO);
        verify(repository).save(any(RegistroPesaje.class));
    }

    @Test
    void registrarPesaje_mediano_shouldSucceed() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100")
                .packageId("PKG-002")
                .pesoKg(30.0)
                .build();

        when(scaleClient.getScaleSpecification("100")).thenReturn(defaultSpec);
        when(repository.save(any(RegistroPesaje.class))).thenAnswer(inv -> {
            RegistroPesaje r = inv.getArgument(0);
            r.setId("generated-id");
            return r;
        });

        PesajeResponse response = service.registrarPesaje(request);

        assertThat(response.getCategoriaPeso()).isEqualTo(CategoriaPeso.MEDIANO);
    }

    @Test
    void registrarPesaje_pesado_horarioDiurno_diaParBalanzaNoPrima_shouldSucceed() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100")
                .packageId("PKG-003")
                .pesoKg(100.0)
                .build();

        when(scaleClient.getScaleSpecification("100")).thenReturn(defaultSpec);
        when(repository.save(any(RegistroPesaje.class))).thenAnswer(inv -> {
            RegistroPesaje r = inv.getArgument(0);
            r.setId("generated-id");
            return r;
        });

        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class);
             MockedStatic<LocalDate> dateMock = mockStatic(LocalDate.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(12, 0));
            dateMock.when(LocalDate::now).thenReturn(LocalDate.of(2026, 6, 2));

            PesajeResponse response = service.registrarPesaje(request);

            assertThat(response.getCategoriaPeso()).isEqualTo(CategoriaPeso.PESADO);
        }
    }

    @Test
    void registrarPesaje_pesado_horarioNocturno_shouldThrow() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100")
                .packageId("PKG-004")
                .pesoKg(100.0)
                .build();

        when(scaleClient.getScaleSpecification("100")).thenReturn(defaultSpec);

        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(21, 0));

            assertThatThrownBy(() -> service.registrarPesaje(request))
                    .isInstanceOf(RestriccionHorariaException.class);
        }
    }

    @Test
    void registrarPesaje_pesado_horarioNocturnoTemprano_shouldThrow() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100")
                .packageId("PKG-005")
                .pesoKg(100.0)
                .build();

        when(scaleClient.getScaleSpecification("100")).thenReturn(defaultSpec);

        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(3, 0));

            assertThatThrownBy(() -> service.registrarPesaje(request))
                    .isInstanceOf(RestriccionHorariaException.class);
        }
    }

    @Test
    void registrarPesaje_pesado_balanzaPrima_diaImpar_shouldThrow() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("SCALE-7")
                .packageId("PKG-006")
                .pesoKg(100.0)
                .build();

        when(scaleClient.getScaleSpecification("SCALE-7")).thenReturn(defaultSpec);

        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class);
             MockedStatic<LocalDate> dateMock = mockStatic(LocalDate.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(12, 0));
            dateMock.when(LocalDate::now).thenReturn(LocalDate.of(2026, 6, 3));

            assertThatThrownBy(() -> service.registrarPesaje(request))
                    .isInstanceOf(BalanzaPrimaException.class);
        }
    }

    @Test
    void registrarPesaje_pesado_balanzaPrima_diaPar_shouldSucceed() {
        PesajeRequest request = PesajeRequest.builder()
                .scaleId("SCALE-7")
                .packageId("PKG-007")
                .pesoKg(100.0)
                .build();

        when(scaleClient.getScaleSpecification("SCALE-7")).thenReturn(defaultSpec);
        when(repository.save(any(RegistroPesaje.class))).thenAnswer(inv -> {
            RegistroPesaje r = inv.getArgument(0);
            r.setId("generated-id");
            return r;
        });

        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class);
             MockedStatic<LocalDate> dateMock = mockStatic(LocalDate.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(12, 0));
            dateMock.when(LocalDate::now).thenReturn(LocalDate.of(2026, 6, 2));

            PesajeResponse response = service.registrarPesaje(request);

            assertThat(response.getCategoriaPeso()).isEqualTo(CategoriaPeso.PESADO);
        }
    }

    @Test
    void registrarPesaje_pesoExcedeCapacidad_shouldThrow() {
        ScaleSpecification limitedSpec = ScaleSpecification.builder()
                .id("100")
                .name("Small Scale")
                .brand("TestBrand")
                .maxCapacity(50.0)
                .precision(0.01)
                .lastCalibrationOffset(0.0)
                .build();

        PesajeRequest request = PesajeRequest.builder()
                .scaleId("100")
                .packageId("PKG-008")
                .pesoKg(60.0)
                .build();

        when(scaleClient.getScaleSpecification("100")).thenReturn(limitedSpec);

        assertThatThrownBy(() -> service.registrarPesaje(request))
                .isInstanceOf(PesoExcedeCapacidadException.class);
    }

    @Test
    void actualizarEstado_ingresadoAPesado_shouldSucceed() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.INGRESADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));
        when(repository.save(any(RegistroPesaje.class))).thenReturn(registro);

        PesajeResponse response = service.actualizarEstado("1", EstadoPesaje.PESADO);

        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.PESADO);
    }

    @Test
    void actualizarEstado_pesadoAAprobado_shouldSucceed() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.PESADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));
        when(repository.save(any(RegistroPesaje.class))).thenReturn(registro);

        PesajeResponse response = service.actualizarEstado("1", EstadoPesaje.APROBADO);

        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.APROBADO);
    }

    @Test
    void actualizarEstado_pesadoARechazado_shouldSucceed() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.PESADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));
        when(repository.save(any(RegistroPesaje.class))).thenReturn(registro);

        PesajeResponse response = service.actualizarEstado("1", EstadoPesaje.RECHAZADO);

        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.RECHAZADO);
    }

    @Test
    void actualizarEstado_aprobadoADespachado_shouldSucceed() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.APROBADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));
        when(repository.save(any(RegistroPesaje.class))).thenReturn(registro);

        PesajeResponse response = service.actualizarEstado("1", EstadoPesaje.DESPACHADO);

        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.DESPACHADO);
    }

    @Test
    void actualizarEstado_rechazadoADespachado_shouldSucceed() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.RECHAZADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));
        when(repository.save(any(RegistroPesaje.class))).thenReturn(registro);

        PesajeResponse response = service.actualizarEstado("1", EstadoPesaje.DESPACHADO);

        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.DESPACHADO);
    }

    @Test
    void actualizarEstado_ingresadoAAprobado_shouldThrow() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .estadoActual(EstadoPesaje.INGRESADO)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));

        assertThatThrownBy(() -> service.actualizarEstado("1", EstadoPesaje.APROBADO))
                .isInstanceOf(IllegalWeighingStateException.class);
    }

    @Test
    void actualizarEstado_ingresadoARechazado_shouldThrow() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .estadoActual(EstadoPesaje.INGRESADO)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));

        assertThatThrownBy(() -> service.actualizarEstado("1", EstadoPesaje.RECHAZADO))
                .isInstanceOf(IllegalWeighingStateException.class);
    }

    @Test
    void actualizarEstado_ingresadoADespachado_shouldThrow() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .estadoActual(EstadoPesaje.INGRESADO)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));

        assertThatThrownBy(() -> service.actualizarEstado("1", EstadoPesaje.DESPACHADO))
                .isInstanceOf(IllegalWeighingStateException.class);
    }

    @Test
    void actualizarEstado_despachadoACualquiera_shouldThrow() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .estadoActual(EstadoPesaje.DESPACHADO)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));

        assertThatThrownBy(() -> service.actualizarEstado("1", EstadoPesaje.INGRESADO))
                .isInstanceOf(IllegalWeighingStateException.class);
    }

    @Test
    void actualizarEstado_registroNoExiste_shouldThrow() {
        when(repository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizarEstado("nonexistent", EstadoPesaje.PESADO))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("no encontrado");
    }

    @Test
    void actualizarEstado_pesadoConRestriccionHoraria_shouldThrow() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .estadoActual(EstadoPesaje.INGRESADO)
                .categoriaPeso(CategoriaPeso.PESADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));

        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(22, 0));

            assertThatThrownBy(() -> service.actualizarEstado("1", EstadoPesaje.PESADO))
                    .isInstanceOf(RestriccionHorariaException.class);
        }
    }

    @Test
    void obtenerPorId_exists_shouldReturn() {
        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.INGRESADO)
                .build();

        when(repository.findById("1")).thenReturn(Optional.of(registro));

        PesajeResponse response = service.obtenerPorId("1");

        assertThat(response.getId()).isEqualTo("1");
    }

    @Test
    void obtenerPorId_notExists_shouldThrow() {
        when(repository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId("nonexistent"))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void obtenerPorFechas_shouldReturnFiltered() {
        LocalDateTime desde = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime hasta = LocalDateTime.of(2026, 12, 31, 23, 59);

        RegistroPesaje registro = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(5.0)
                .weightInSansas(3.74)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.INGRESADO)
                .build();

        when(repository.findByCreatedAtBetween(desde, hasta)).thenReturn(List.of(registro));

        List<PesajeResponse> responses = service.obtenerPorFechas(desde, hasta);

        assertThat(responses).hasSize(1);
    }

    @Test
    void obtenerTodos_shouldReturnAll() {
        RegistroPesaje r1 = RegistroPesaje.builder().id("1").scaleId("100").packageId("P1")
                .pesoKg(5.0).weightInSansas(3.74).categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.INGRESADO).build();
        RegistroPesaje r2 = RegistroPesaje.builder().id("2").scaleId("101").packageId("P2")
                .pesoKg(30.0).weightInSansas(22.44).categoriaPeso(CategoriaPeso.MEDIANO)
                .estadoActual(EstadoPesaje.PESADO).build();

        when(repository.findAll()).thenReturn(List.of(r1, r2));

        List<PesajeResponse> responses = service.obtenerTodos();

        assertThat(responses).hasSize(2);
    }

    @Test
    void obtenerPorEstado_shouldFilter() {
        RegistroPesaje registro = RegistroPesaje.builder().id("1").scaleId("100").packageId("P1")
                .pesoKg(5.0).weightInSansas(3.74).categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.APROBADO).build();

        when(repository.findByEstadoActual(EstadoPesaje.APROBADO)).thenReturn(List.of(registro));

        List<PesajeResponse> responses = service.obtenerPorEstado(EstadoPesaje.APROBADO);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getEstadoActual()).isEqualTo(EstadoPesaje.APROBADO);
    }

    @Test
    void clasificar_boundary_10_shouldBeLiviano() {
        assertThat(service.clasificar(10.0)).isEqualTo(CategoriaPeso.LIVIANO);
    }

    @Test
    void clasificar_boundary_10point1_shouldBeMediano() {
        assertThat(service.clasificar(10.1)).isEqualTo(CategoriaPeso.MEDIANO);
    }

    @Test
    void clasificar_boundary_50_shouldBeMediano() {
        assertThat(service.clasificar(50.0)).isEqualTo(CategoriaPeso.MEDIANO);
    }

    @Test
    void clasificar_boundary_50point1_shouldBePesado() {
        assertThat(service.clasificar(50.1)).isEqualTo(CategoriaPeso.PESADO);
    }

    @Test
    void validarRestriccionHoraria_horarioDiurno_shouldNotThrow() {
        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(10, 0));
            assertThatCode(() -> service.validarRestriccionHoraria()).doesNotThrowAnyException();
        }
    }

    @Test
    void validarRestriccionHoraria_horarioNocturno20_shouldThrow() {
        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(20, 1));
            assertThatThrownBy(() -> service.validarRestriccionHoraria())
                    .isInstanceOf(RestriccionHorariaException.class);
        }
    }

    @Test
    void validarRestriccionHoraria_horarioNocturno5am_shouldThrow() {
        try (MockedStatic<LocalTime> timeMock = mockStatic(LocalTime.class)) {
            timeMock.when(LocalTime::now).thenReturn(LocalTime.of(5, 0));
            assertThatThrownBy(() -> service.validarRestriccionHoraria())
                    .isInstanceOf(RestriccionHorariaException.class);
        }
    }

    @Test
    void validarBalanzaPrima_noPrime_shouldNotThrow() {
        try (MockedStatic<LocalDate> dateMock = mockStatic(LocalDate.class)) {
            dateMock.when(LocalDate::now).thenReturn(LocalDate.of(2026, 6, 3));
            assertThatCode(() -> service.validarBalanzaPrima("SCALE-100")).doesNotThrowAnyException();
        }
    }

    @Test
    void validarBalanzaPrima_prime_evenDay_shouldNotThrow() {
        try (MockedStatic<LocalDate> dateMock = mockStatic(LocalDate.class)) {
            dateMock.when(LocalDate::now).thenReturn(LocalDate.of(2026, 6, 2));
            assertThatCode(() -> service.validarBalanzaPrima("SCALE-7")).doesNotThrowAnyException();
        }
    }

    @Test
    void validarBalanzaPrima_prime_oddDay_shouldThrow() {
        try (MockedStatic<LocalDate> dateMock = mockStatic(LocalDate.class)) {
            dateMock.when(LocalDate::now).thenReturn(LocalDate.of(2026, 6, 3));
            assertThatThrownBy(() -> service.validarBalanzaPrima("SCALE-7"))
                    .isInstanceOf(BalanzaPrimaException.class);
        }
    }
}
