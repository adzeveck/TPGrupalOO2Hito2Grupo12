package com.unla.epicentrogourmet.controllers.api;

import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.unla.epicentrogourmet.exceptions.ValidacionException;

@RestControllerAdvice(basePackages = "com.unla.epicentrogourmet.controllers.api")
public class ApiExceptionHandler {

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<ApiError> manejarValidacionDeNegocio(
            ValidacionException e) {

        return ResponseEntity
                .badRequest()
                .body(new ApiError(e.getCampo(), e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacionDeCampos(
            MethodArgumentNotValidException e) {

        FieldError error = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .orElse(null);

        if (error != null) {
            return ResponseEntity
                    .badRequest()
                    .body(new ApiError(error.getField(), error.getDefaultMessage()));
        }

        String mensaje = e.getBindingResult()
                .getAllErrors()
                .stream()
                .findFirst()
                .map(errorGeneral -> errorGeneral.getDefaultMessage())
                .orElse("Los datos enviados no son válidos");

        return ResponseEntity
                .badRequest()
                .body(new ApiError("_general", mensaje));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> manejarJsonInvalido(
            HttpMessageNotReadableException e) {

        return ResponseEntity
                .badRequest()
                .body(new ApiError(
                        "_general",
                        "El JSON es inválido o contiene una fecha o un valor de enum incorrecto"));
    }

    public record ApiError(String campo, String mensaje) {
    }
}