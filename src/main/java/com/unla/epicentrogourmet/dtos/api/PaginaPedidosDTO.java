package com.unla.epicentrogourmet.dtos.api;

import java.util.List;

import org.springframework.data.domain.Page;

import com.unla.epicentrogourmet.entities.Pedido;

import io.swagger.v3.oas.annotations.media.Schema;

// Una página de resultados del GET de pedidos
@Schema(description = "Una página de pedidos que cumplen los filtros")
public record PaginaPedidosDTO(
		@Schema(description = "Número de página, empieza en 0", example = "0") int pagina,
		@Schema(description = "Pedidos por página", example = "10") int tamanio,
		@Schema(description = "Pedidos que cumplen los filtros, en todas las páginas", example = "25") long totalPedidos,
		@Schema(example = "3") int totalPaginas,
		List<PedidoRespuestaDTO> pedidos) {

	public static PaginaPedidosDTO de(Page<Pedido> pagina) {
		return new PaginaPedidosDTO(pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(),
				pagina.getTotalPages(), pagina.getContent().stream().map(PedidoRespuestaDTO::de).toList());
	}
}
