package com.sansaweigh.dto;

import com.sansaweigh.domain.CategoriaPeso;
import com.sansaweigh.domain.EstadoPesaje;
import com.sansaweigh.domain.RegistroPesaje;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PesajeResponse {
    private String id;
    private String scaleId;
    private String packageId;
    private Double pesoKg;
    private Double weightInSansas;
    private CategoriaPeso categoriaPeso;
    private EstadoPesaje estadoActual;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PesajeResponse fromEntity(RegistroPesaje r) {
        return PesajeResponse.builder()
                .id(r.getId())
                .scaleId(r.getScaleId())
                .packageId(r.getPackageId())
                .pesoKg(r.getPesoKg())
                .weightInSansas(r.getWeightInSansas())
                .categoriaPeso(r.getCategoriaPeso())
                .estadoActual(r.getEstadoActual())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
