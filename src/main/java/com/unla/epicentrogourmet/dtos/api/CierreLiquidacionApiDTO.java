package com.unla.epicentrogourmet.dtos.api;

import com.unla.epicentrogourmet.enums.PeriodoLiquidacion;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Cuerpo del POST de cierres. Solo lleva el período: la unidad sale del responsable autenticado y los
// días, el porcentaje y los montos se calculan con los datos de la base
@Getter @Setter @NoArgsConstructor
@Schema(description = "Período a cerrar en la unidad del responsable autenticado")
public class CierreLiquidacionApiDTO {

    @NotNull(message = "Indicá el período")
    @Schema(description = "QUINCENA (15 días), MES (30 días) o HASTA_HOY. Arranca el día siguiente al último "
            + "liquidado de cada empleado y no pasa de hoy ni del fin del festival",
            example = "QUINCENA", allowableValues = { "QUINCENA", "MES", "HASTA_HOY" })
    private PeriodoLiquidacion periodo;
}