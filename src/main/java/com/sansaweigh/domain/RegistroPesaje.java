package com.sansaweigh.domain;

import lombok.*;
import org.springframework.data.annotation.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "registros_pesaje")
public class RegistroPesaje {
    @Id
    private String id;
    private String scaleId;
    private String packageId;
    private Double pesoKg;
    private Double weightInSansas;
    private CategoriaPeso categoriaPeso;
    @Builder.Default
    private EstadoPesaje estadoActual = EstadoPesaje.INGRESADO;
    @CreatedDate
    private LocalDateTime createdAt;
    @LastModifiedDate
    private LocalDateTime updatedAt;
}
