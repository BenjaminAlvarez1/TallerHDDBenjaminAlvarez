package com.sansaweigh.dto;

import com.sansaweigh.domain.CategoriaPeso;
import com.sansaweigh.domain.EstadoPesaje;
import com.sansaweigh.domain.RegistroPesaje;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class PesajeResponseTest {

    @Test
    void fromEntity_shouldMapAllFields() {
        LocalDateTime now = LocalDateTime.now();
        RegistroPesaje entity = RegistroPesaje.builder()
                .id("1")
                .scaleId("100")
                .packageId("PKG-001")
                .pesoKg(13.37)
                .weightInSansas(10.0)
                .categoriaPeso(CategoriaPeso.LIVIANO)
                .estadoActual(EstadoPesaje.INGRESADO)
                .createdAt(now)
                .updatedAt(now)
                .build();

        PesajeResponse response = PesajeResponse.fromEntity(entity);

        assertThat(response.getId()).isEqualTo("1");
        assertThat(response.getScaleId()).isEqualTo("100");
        assertThat(response.getPackageId()).isEqualTo("PKG-001");
        assertThat(response.getPesoKg()).isEqualTo(13.37);
        assertThat(response.getWeightInSansas()).isEqualTo(10.0);
        assertThat(response.getCategoriaPeso()).isEqualTo(CategoriaPeso.LIVIANO);
        assertThat(response.getEstadoActual()).isEqualTo(EstadoPesaje.INGRESADO);
        assertThat(response.getCreatedAt()).isEqualTo(now);
        assertThat(response.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void fromEntity_nullTimestamps_shouldWork() {
        RegistroPesaje entity = RegistroPesaje.builder()
                .id("2")
                .scaleId("200")
                .packageId("PKG-002")
                .pesoKg(50.0)
                .weightInSansas(37.4)
                .categoriaPeso(CategoriaPeso.MEDIANO)
                .estadoActual(EstadoPesaje.PESADO)
                .build();

        PesajeResponse response = PesajeResponse.fromEntity(entity);

        assertThat(response.getCreatedAt()).isNull();
        assertThat(response.getUpdatedAt()).isNull();
    }
}
