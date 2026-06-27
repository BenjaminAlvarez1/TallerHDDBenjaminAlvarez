package com.sansaweigh.exception;

import com.sansaweigh.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleIllegalState_shouldReturn400() {
        ResponseEntity<ErrorResponse> response = handler.handleIllegalState(
                new IllegalWeighingStateException("Transición no permitida"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Transición no permitida");
        assertThat(response.getBody().getStatus()).isEqualTo(400);
    }

    @Test
    void handleRestriccionHoraria_shouldReturn403() {
        ResponseEntity<ErrorResponse> response = handler.handleRestriccionHoraria(
                new RestriccionHorariaException("Horario nocturno"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getMessage()).isEqualTo("Horario nocturno");
    }

    @Test
    void handleBalanzaPrima_shouldReturn403() {
        ResponseEntity<ErrorResponse> response = handler.handleBalanzaPrima(
                new BalanzaPrimaException("Balanza prima en día impar"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getMessage()).isEqualTo("Balanza prima en día impar");
    }

    @Test
    void handlePesoExcede_shouldReturn400() {
        ResponseEntity<ErrorResponse> response = handler.handlePesoExcede(
                new PesoExcedeCapacidadException("Peso excede capacidad"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).isEqualTo("Peso excede capacidad");
    }

    @Test
    void handleValidation_shouldReturn400WithFieldErrors() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("pesajeRequest", "pesoKg", "must not be null");

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        ResponseEntity<ErrorResponse> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getMessage()).contains("pesoKg");
    }

    @Test
    void handleGeneric_shouldReturn500() {
        ResponseEntity<ErrorResponse> response = handler.handleGeneric(
                new RuntimeException("Error inesperado"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getMessage()).isEqualTo("Error inesperado");
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }
}
