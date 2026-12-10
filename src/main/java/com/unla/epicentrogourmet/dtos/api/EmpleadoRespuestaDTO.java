package com.unla.epicentrogourmet.dtos.api;

import com.unla.epicentrogourmet.entities.Cajero;
import com.unla.epicentrogourmet.entities.Cocinero;
import com.unla.epicentrogourmet.entities.Personal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un empleado de la unidad")
public record EmpleadoRespuestaDTO(
        @Schema(description = "Identificador del empleado", example = "15")
        Integer id,

        @Schema(example = "Ana")
        String nombre,

        @Schema(example = "García")
        String apellido,

        @Schema(example = "30123456")
        String dni,

        @Schema(description = "Correo y usuario de acceso", example = "ana@example.com")
        String email,

        @Schema(description = "Tipo de empleado", example = "COCINERO")
        String tipo,

        @Schema(description = "Categoría del cocinero")
        String categoria,

        @Schema(description = "Turno del cajero")
        String turno,

        @Schema(description = "Indica si la cuenta está activa", example = "true")
        boolean activo) {

    public static EmpleadoRespuestaDTO de(Personal empleado) {
        String tipo;
        String categoria = null;
        String turno = null;

        if (empleado instanceof Cocinero cocinero) {
            tipo = "COCINERO";
            categoria = cocinero.getCategoria() == null
                    ? null
                    : cocinero.getCategoria().name();
        } else if (empleado instanceof Cajero cajero) {
            tipo = "CAJERO";
            turno = cajero.getTurno() == null
                    ? null
                    : cajero.getTurno().name();
        } else {
            tipo = "EMPLEADO";
        }

        return new EmpleadoRespuestaDTO(
                empleado.getId(),
                empleado.getNombre(),
                empleado.getApellido(),
                empleado.getDni(),
                empleado.getUsuario().getUsername(),
                tipo,
                categoria,
                turno,
                empleado.getUsuario().isEnabled());
    }
}