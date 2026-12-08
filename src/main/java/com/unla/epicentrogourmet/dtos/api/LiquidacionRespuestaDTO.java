package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.unla.epicentrogourmet.dtos.LiquidacionHaberesDTO;

import io.swagger.v3.oas.annotations.media.Schema;

// Lo que devuelve la API por cada liquidación cerrada: lo mismo que ve el responsable en el recibo
@Schema(description = "Una liquidación cerrada")
public record LiquidacionRespuestaDTO(
        @Schema(example = "1") Integer id,
        @Schema(description = "Día en que se cerró la liquidación", example = "2026-12-08") LocalDate fechaCierre,
        @Schema(example = "18") Integer empleadoId,
        @Schema(example = "Marcos Silva") String empleado,
        @Schema(example = "30222009") String dni,
        @Schema(description = "Categoría o rol al momento de liquidar", example = "Cocinero") String puesto,
        @Schema(example = "Mariscos del Mar") String unidad,
        @Schema(example = "Festival del Verano") String festival,
        @Schema(description = "Primer día liquidado", example = "2026-12-01") LocalDate desde,
        @Schema(description = "Último día liquidado", example = "2026-12-08") LocalDate hasta,
        @Schema(description = "Días del tramo liquidado", example = "8") long dias,
        @Schema(description = "Días desde su primer día hasta el fin del tramo: con ellos se aplica la escala",
                example = "8") long diasAcumulados,
        @Schema(example = "100000.00") BigDecimal sueldoBase,
        @Schema(example = "Plus por categoría") String conceptoAdicional,
        @Schema(example = "150000.00") BigDecimal adicional,
        @Schema(description = "Sueldo base más adicional", example = "250000.00") BigDecimal subtotal,
        @Schema(description = "Porcentaje de la escala, según los días acumulados", example = "50") int porcentaje,
        @Schema(description = "Lo que le corresponde cobrar en total hasta el fin del tramo",
                example = "125000.00") BigDecimal corresponde,
        @Schema(description = "Lo liquidado en cierres anteriores", example = "0.00") BigDecimal yaPagado,
        @Schema(description = "Lo que se paga en este cierre: corresponde menos yaPagado",
                example = "125000.00") BigDecimal total) {

    public static LiquidacionRespuestaDTO de(LiquidacionHaberesDTO liquidacion) {
        return new LiquidacionRespuestaDTO(liquidacion.getLiquidacionId(), liquidacion.getFechaCierre(),
                liquidacion.getEmpleadoId(), liquidacion.getEmpleado(), liquidacion.getDni(),
                liquidacion.getPuesto(), liquidacion.getUnidad(), liquidacion.getFestival(),
                liquidacion.getFechaInicio(), liquidacion.getFechaFin(), liquidacion.getDias(),
                liquidacion.getDiasAcumulados(), liquidacion.getSueldoBase(), liquidacion.getConceptoAdicional(),
                liquidacion.getAdicional(), liquidacion.getSubtotal(), liquidacion.getPorcentaje(),
                liquidacion.getCorresponde(), liquidacion.getYaPagado(), liquidacion.getTotal());
    }
}