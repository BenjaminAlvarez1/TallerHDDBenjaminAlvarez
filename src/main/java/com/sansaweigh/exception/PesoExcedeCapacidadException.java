package com.sansaweigh.exception;

public class PesoExcedeCapacidadException extends RuntimeException {
    public PesoExcedeCapacidadException(String message) {
        super(message);
    }
}
