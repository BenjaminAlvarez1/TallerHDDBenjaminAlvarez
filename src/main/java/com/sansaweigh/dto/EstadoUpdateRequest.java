package com.sansaweigh.dto;

import com.sansaweigh.domain.EstadoPesaje;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoUpdateRequest {
    @NotNull
    private EstadoPesaje nuevoEstado;
}
