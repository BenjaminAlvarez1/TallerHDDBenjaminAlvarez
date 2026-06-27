package com.sansaweigh.util;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class PrimeCheckerTest {

    @Test
    void isPrime_two_shouldBeTrue() {
        assertThat(PrimeChecker.isPrime(2)).isTrue();
    }

    @Test
    void isPrime_three_shouldBeTrue() {
        assertThat(PrimeChecker.isPrime(3)).isTrue();
    }

    @Test
    void isPrime_four_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(4)).isFalse();
    }

    @Test
    void isPrime_one_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(1)).isFalse();
    }

    @Test
    void isPrime_zero_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(0)).isFalse();
    }

    @Test
    void isPrime_negative_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(-5)).isFalse();
    }

    @Test
    void isPrime_largePrime_shouldBeTrue() {
        assertThat(PrimeChecker.isPrime(97)).isTrue();
    }

    @Test
    void isPrime_largeNonPrime_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(100)).isFalse();
    }

    @Test
    void isPrime_evenNumber_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(6)).isFalse();
    }

    @Test
    void isPrime_nine_shouldBeFalse() {
        assertThat(PrimeChecker.isPrime(9)).isFalse();
    }

    @Test
    void extractNumericId_withPrefix() {
        assertThat(PrimeChecker.extractNumericId("SCALE-101")).isEqualTo(101);
    }

    @Test
    void extractNumericId_pureNumber() {
        assertThat(PrimeChecker.extractNumericId("42")).isEqualTo(42);
    }

    @Test
    void extractNumericId_noNumber() {
        assertThat(PrimeChecker.extractNumericId("abc")).isEqualTo(0);
    }

    @Test
    void extractNumericId_emptyString() {
        assertThat(PrimeChecker.extractNumericId("")).isEqualTo(0);
    }

    @Test
    void extractNumericId_multipleNumbers_returnsFirst() {
        assertThat(PrimeChecker.extractNumericId("A7B13")).isEqualTo(7);
    }
}
