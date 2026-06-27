package com.sansaweigh.domain;

import lombok.*;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScaleSpecification implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String brand;
    private Double maxCapacity;
    private Double precision;
    private Double lastCalibrationOffset;
}
