package com.unla.epicentrogourmet.dtos.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import com.unla.epicentrogourmet.entities.Pedido;

import io.swagger.v3.oas.annotations.media.Schema;

// Lo que devuelve la API por cada pedido. No se expone la entidad: tiene relaciones LAZY y circulares
@Schema(description = "Un pedido registrado")
public record PedidoRespuestaDTO(
		@Schema(example = "541") Integer id,
		@Schema(example = "2026-12-07") LocalDate fecha,
		@Schema(example = "Mariscos del Mar") String unidad,
		@Schema(description = "Total cobrado, con los precios del momento de la venta", example = "19000.00") BigDecimal total,
		List<Renglon> platos) {

	@Schema(description = "Un plato del pedido")
	public record Renglon(
			@Schema(example = "26") Integer platoId,
			@Schema(example = "Rabas") String plato,
			@Schema(example = "2") int cantidad) {
	}

	public static PedidoRespuestaDTO de(Pedido pedido) {
		List<Renglon> platos = pedido.getDetalles().stream()
				.map(d -> new Renglon(d.getPlato().getId(), d.getPlato().getNombre(), d.getCantidad()))
				.sorted(Comparator.comparing(Renglon::plato))
				.toList();
		return new PedidoRespuestaDTO(pedido.getId(), pedido.getFecha(),
				pedido.getUnidad().getNombreComercial(), pedido.getTotal(), platos);
	}
}
