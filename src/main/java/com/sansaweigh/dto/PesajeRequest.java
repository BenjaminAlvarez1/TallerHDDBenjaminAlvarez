package com.sansaweigh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PesajeRequest {
    @NotBlank
    private String scaleId;
    @NotBlank
    private String packageId;
    @NotNull
    @Positive
    private Double pesoKg;
}
