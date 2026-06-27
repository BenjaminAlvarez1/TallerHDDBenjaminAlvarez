package com.sansaweigh.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PrimeChecker {
    private PrimeChecker() {}

    public static boolean isPrime(int n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static int extractNumericId(String scaleId) {
        Matcher matcher = Pattern.compile("\\d+").matcher(scaleId);
        return matcher.find() ? Integer.parseInt(matcher.group()) : 0;
    }
}
