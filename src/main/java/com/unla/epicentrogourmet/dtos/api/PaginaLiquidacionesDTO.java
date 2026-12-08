package com.unla.epicentrogourmet.dtos.api;

import java.util.List;

import org.springframework.data.domain.Page;

import com.unla.epicentrogourmet.dtos.LiquidacionHaberesDTO;

import io.swagger.v3.oas.annotations.media.Schema;

// Una página de resultados del GET de liquidaciones
@Schema(description = "Una página de liquidaciones que cumplen los filtros")
public record PaginaLiquidacionesDTO(
        @Schema(description = "Número de página, empieza en 0", example = "0") int pagina,
        @Schema(description = "Liquidaciones por página", example = "10") int tamanio,
        @Schema(description = "Liquidaciones que cumplen los filtros, en todas las páginas", example = "25") long totalLiquidaciones,
        @Schema(example = "3") int totalPaginas,
        List<LiquidacionRespuestaDTO> liquidaciones) {

    public static PaginaLiquidacionesDTO de(Page<LiquidacionHaberesDTO> pagina) {
        return new PaginaLiquidacionesDTO(pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(),
                pagina.getTotalPages(), pagina.getContent().stream().map(LiquidacionRespuestaDTO::de).toList());
    }
}