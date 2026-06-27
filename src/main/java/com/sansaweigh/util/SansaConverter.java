package com.sansaweigh.util;

public final class SansaConverter {
    public static final double SANSA_TO_KG = 1.337;

    private SansaConverter() {}

    public static double kgToSansas(double kg) {
        return kg / SANSA_TO_KG;
    }

    public static double sansasToKg(double sansas) {
        return sansas * SANSA_TO_KG;
    }
}
