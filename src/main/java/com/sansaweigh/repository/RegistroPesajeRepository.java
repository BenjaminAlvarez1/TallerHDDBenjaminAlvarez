package com.sansaweigh.repository;

import com.sansaweigh.domain.EstadoPesaje;
import com.sansaweigh.domain.RegistroPesaje;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface RegistroPesajeRepository extends MongoRepository<RegistroPesaje, String> {
    List<RegistroPesaje> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<RegistroPesaje> findByEstadoActual(EstadoPesaje estado);
    List<RegistroPesaje> findByScaleId(String scaleId);
}
