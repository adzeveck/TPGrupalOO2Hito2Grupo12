package com.unla.epicentrogourmet.dtos.api;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Un plato del pedido. En la API la cantidad es obligatoria: un renglón en 0 no tiene sentido
@Getter @Setter @NoArgsConstructor
@Schema(description = "Un plato del pedido y cuántos se piden")
public class ItemPedidoApiDTO {

	@NotNull(message = "Indicá el plato")
	@Schema(description = "Id de un plato activo de la unidad", example = "26")
	private Integer platoId;

	// El tope evita un total que no entra en la columna decimal(12,2)
	@NotNull(message = "Indicá la cantidad")
	@Min(value = 1, message = "La cantidad tiene que ser mayor a 0")
	@Max(value = 999, message = "La cantidad no puede superar 999 unidades por plato")
	@Schema(description = "Unidades pedidas, de 1 a 999", example = "2")
	private Integer cantidad;
}
