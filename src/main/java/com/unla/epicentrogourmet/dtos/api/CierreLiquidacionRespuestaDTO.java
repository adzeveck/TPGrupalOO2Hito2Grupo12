package com.unla.epicentrogourmet.dtos.api;

import com.unla.epicentrogourmet.enums.PeriodoLiquidacion;

import io.swagger.v3.oas.annotations.media.Schema;

// Lo que devuelve el POST de cierres
@Schema(description = "Resultado del cierre de liquidación")
public record CierreLiquidacionRespuestaDTO(
        @Schema(description = "Período que se cerró", example = "QUINCENA") PeriodoLiquidacion periodo,
        @Schema(description = "Liquidaciones guardadas: una por cada empleado activo con días pendientes",
                example = "2") int liquidacionesGuardadas) {
}