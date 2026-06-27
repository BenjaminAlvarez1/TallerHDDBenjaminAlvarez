package com.sansaweigh.service;

import com.sansaweigh.client.ExternalScaleClient;
import com.sansaweigh.domain.*;
import com.sansaweigh.dto.PesajeRequest;
import com.sansaweigh.dto.PesajeResponse;
import com.sansaweigh.exception.*;
import com.sansaweigh.repository.RegistroPesajeRepository;
import com.sansaweigh.util.PrimeChecker;
import com.sansaweigh.util.SansaConverter;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WeighingService {

    private final RegistroPesajeRepository repository;
    private final ExternalScaleClient scaleClient;

    private static final Map<EstadoPesaje, Set<EstadoPesaje>> VALID_TRANSITIONS = Map.of(
            EstadoPesaje.INGRESADO, Set.of(EstadoPesaje.PESADO),
            EstadoPesaje.PESADO, Set.of(EstadoPesaje.APROBADO, EstadoPesaje.RECHAZADO),
            EstadoPesaje.APROBADO, Set.of(EstadoPesaje.DESPACHADO),
            EstadoPesaje.RECHAZADO, Set.of(EstadoPesaje.DESPACHADO)
    );

    public WeighingService(RegistroPesajeRepository repository, ExternalScaleClient scaleClient) {
        this.repository = repository;
        this.scaleClient = scaleClient;
    }

    public PesajeResponse registrarPesaje(PesajeRequest request) {
        double weightInSansas = SansaConverter.kgToSansas(request.getPesoKg());
        CategoriaPeso categoria = clasificar(weightInSansas);

        ScaleSpecification spec = scaleClient.getScaleSpecification(request.getScaleId());

        if (request.getPesoKg() > spec.getMaxCapacity()) {
            throw new PesoExcedeCapacidadException(
                    "El peso " + request.getPesoKg() + " kg excede la capacidad máxima de la balanza: " + spec.getMaxCapacity() + " kg");
        }

        if (categoria == CategoriaPeso.PESADO) {
            validarRestriccionHoraria();
            validarBalanzaPrima(request.getScaleId());
        }

        RegistroPesaje registro = RegistroPesaje.builder()
                .scaleId(request.getScaleId())
                .packageId(request.getPackageId())
                .pesoKg(request.getPesoKg())
                .weightInSansas(weightInSansas)
                .categoriaPeso(categoria)
                .estadoActual(EstadoPesaje.INGRESADO)
                .build();

        return PesajeResponse.fromEntity(repository.save(registro));
    }

    public PesajeResponse actualizarEstado(String id, EstadoPesaje nuevoEstado) {
        RegistroPesaje registro = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registro no encontrado: " + id));

        Set<EstadoPesaje> permitidos = VALID_TRANSITIONS.get(registro.getEstadoActual());
        if (permitidos == null || !permitidos.contains(nuevoEstado)) {
            throw new IllegalWeighingStateException(
                    "Transición no permitida: " + registro.getEstadoActual() + " -> " + nuevoEstado);
        }

        if (registro.getCategoriaPeso() == CategoriaPeso.PESADO) {
            validarRestriccionHoraria();
        }

        registro.setEstadoActual(nuevoEstado);
        return PesajeResponse.fromEntity(repository.save(registro));
    }

    public PesajeResponse obtenerPorId(String id) {
        return PesajeResponse.fromEntity(
                repository.findById(id).orElseThrow(() -> new RuntimeException("Registro no encontrado: " + id)));
    }

    public List<PesajeResponse> obtenerPorFechas(LocalDateTime desde, LocalDateTime hasta) {
        return repository.findByCreatedAtBetween(desde, hasta).stream()
                .map(PesajeResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<PesajeResponse> obtenerTodos() {
        return repository.findAll().stream()
                .map(PesajeResponse::fromEntity)
                .collect(Collectors.toList());
    }

    public List<PesajeResponse> obtenerPorEstado(EstadoPesaje estado) {
        return repository.findByEstadoActual(estado).stream()
                .map(PesajeResponse::fromEntity)
                .collect(Collectors.toList());
    }

    CategoriaPeso clasificar(double weightInSansas) {
        if (weightInSansas <= 10) return CategoriaPeso.LIVIANO;
        if (weightInSansas <= 50) return CategoriaPeso.MEDIANO;
        return CategoriaPeso.PESADO;
    }

    void validarRestriccionHoraria() {
        LocalTime now = LocalTime.now();
        if (now.isAfter(LocalTime.of(20, 0)) || now.isBefore(LocalTime.of(6, 0))) {
            throw new RestriccionHorariaException(
                    "No se permite procesar paquetes pesados en horario nocturno (20:00 - 06:00)");
        }
    }

    void validarBalanzaPrima(String scaleId) {
        int numericId = PrimeChecker.extractNumericId(scaleId);
        if (PrimeChecker.isPrime(numericId) && LocalDate.now().getDayOfMonth() % 2 != 0) {
            throw new BalanzaPrimaException(
                    "La balanza " + scaleId + " (ID primo) no puede registrar paquetes pesados en días impares");
        }
    }
}
