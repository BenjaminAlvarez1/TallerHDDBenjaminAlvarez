package com.sansaweigh.util;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class SansaConverterTest {

    @Test
    void kgToSansas_shouldConvertCorrectly() {
        double result = SansaConverter.kgToSansas(13.37);
        assertThat(result).isCloseTo(10.0, within(0.01));
    }

    @Test
    void sansasToKg_shouldConvertCorrectly() {
        double result = SansaConverter.sansasToKg(10.0);
        assertThat(result).isCloseTo(13.37, within(0.01));
    }

    @Test
    void kgToSansas_zero() {
        assertThat(SansaConverter.kgToSansas(0)).isEqualTo(0.0);
    }

    @Test
    void sansasToKg_zero() {
        assertThat(SansaConverter.sansasToKg(0)).isEqualTo(0.0);
    }

    @Test
    void roundTrip_shouldBeConsistent() {
        double originalKg = 50.0;
        double sansas = SansaConverter.kgToSansas(originalKg);
        double backToKg = SansaConverter.sansasToKg(sansas);
        assertThat(backToKg).isCloseTo(originalKg, within(0.001));
    }

    @Test
    void sansaToKgConstant_isCorrect() {
        assertThat(SansaConverter.SANSA_TO_KG).isEqualTo(1.337);
    }
}
