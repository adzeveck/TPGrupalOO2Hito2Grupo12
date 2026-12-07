package com.unla.epicentrogourmet.dtos.api;

import java.util.ArrayList;
import java.util.List;

import com.unla.epicentrogourmet.dtos.ItemPedidoDTO;
import com.unla.epicentrogourmet.dtos.PedidoDTO;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Cuerpo del POST de pedidos. Solo lleva qué platos y cuántos: la fecha es la de hoy, la unidad sale
// del cajero autenticado y el precio se lee de la base
@Getter @Setter @NoArgsConstructor
@Schema(description = "Pedido a registrar en la unidad del cajero autenticado")
public class PedidoApiDTO {

	@Valid
	@NotEmpty(message = "Cargá al menos un plato con cantidad mayor a 0")
	@ArraySchema(schema = @Schema(implementation = ItemPedidoApiDTO.class),
			arraySchema = @Schema(description = "Platos pedidos. Si un plato se repite, se suman sus cantidades"))
	private List<ItemPedidoApiDTO> items = new ArrayList<>();

	// Lo pasa al DTO del formulario web, así la API usa exactamente la misma lógica de alta
	public PedidoDTO aPedidoDTO() {
		PedidoDTO dto = new PedidoDTO();
		for (ItemPedidoApiDTO item : items) {
			ItemPedidoDTO renglon = new ItemPedidoDTO(item.getPlatoId(), null, null);
			renglon.setCantidad(item.getCantidad());
			dto.getItems().add(renglon);
		}
		return dto;
	}
}
