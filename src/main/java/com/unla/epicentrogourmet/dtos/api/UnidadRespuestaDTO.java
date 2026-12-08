package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.unla.epicentrogourmet.entities.UnidadDeVenta;

import io.swagger.v3.oas.annotations.media.Schema;

// Lo que devuelve la API por cada unidad de venta. No se expone la entidad: tiene relaciones LAZY
// (festival, platos, staff, pedidos) y el User del responsable trae su contraseña hasheada
@Schema(description = "Una unidad de venta con el canon que paga en su festival")
public record UnidadRespuestaDTO(
        @Schema(example = "10") Integer id,
        @Schema(example = "PD00000010") String codigo,
        @Schema(example = "Arepas del Norte") String nombreComercial,
        @Schema(description = "Food Truck o Puesto Desarmable", example = "Puesto Desarmable") String tipo,
        @Schema(description = "Superficie en m²", example = "8.00") BigDecimal superficie,
        @Schema(description = "Email del responsable (es su usuario)", example = "responsable10@epicentro.com") String responsable,
        @Schema(example = "1") Integer festivalId,
        @Schema(example = "Festival Gourmet de Primavera") String festival,
        @Schema(description = "Se calcula en el momento con los costos del festival; no se guarda", example = "3700.00") BigDecimal canon) {

    // Usa el festival y su costo: tienen que venir cargados (el costo es EAGER; el GET los traerá con JOIN FETCH)
    public static UnidadRespuestaDTO de(UnidadDeVenta unidad) {
        return new UnidadRespuestaDTO(
                unidad.getId(),
                unidad.getCodigo(),
                unidad.getNombreComercial(),
                unidad.getTipo(),
                unidad.getSuperficie(),
                unidad.getResponsable().getUsername(),
                unidad.getFestival().getId(),
                unidad.getFestival().getNombre(),
                unidad.calcularCanon(unidad.getFestival().getCosto()).setScale(2, RoundingMode.HALF_UP));
    }
}