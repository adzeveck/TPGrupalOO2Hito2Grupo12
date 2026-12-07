package com.unla.epicentrogourmet.controllers.api;

import java.time.LocalDate;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.unla.epicentrogourmet.controllers.api.ApiExceptionHandler.ApiError;
import com.unla.epicentrogourmet.dtos.api.PaginaPedidosDTO;
import com.unla.epicentrogourmet.dtos.api.PedidoApiDTO;
import com.unla.epicentrogourmet.dtos.api.PedidoRespuestaDTO;
import com.unla.epicentrogourmet.entities.Pedido;
import com.unla.epicentrogourmet.exceptions.ValidacionException;
import com.unla.epicentrogourmet.services.IPedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// API de pedidos del cajero. Reutiliza PedidoService: las mismas reglas que la pantalla web
// (festival activo, caja abierta, platos activos de su unidad, precio de la base)
@RestController
@RequestMapping("/api/v1/empleado/pedidos")
@PreAuthorize("hasRole('EMPLEADO')")
@Tag(name = "Pedidos del cajero", description = "Alta y búsqueda de pedidos de la unidad del cajero autenticado")
public class PedidoRestController {

	private static final int TAMANIO_MAXIMO = 100;

	private final IPedidoService pedidoService;

	public PedidoRestController(IPedidoService pedidoService) {
		this.pedidoService = pedidoService;
	}

	@PostMapping
	@Operation(summary = "Registrar un pedido",
			description = "Registra un pedido con la fecha de hoy en la unidad del cajero autenticado. "
					+ "El total se calcula con los precios guardados en la base. "
					+ "Solo un cajero puede cargar pedidos, con el festival de su unidad activo y la caja del día abierta.")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Pedido registrado"),
			@ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio no cumplida",
					content = @Content(schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
			@ApiResponse(responseCode = "403", description = "El usuario no es empleado", content = @Content)
	})
	public ResponseEntity<PedidoRespuestaDTO> registrar(@Valid @RequestBody PedidoApiDTO pedido,
			Authentication authentication) {
		Pedido creado = pedidoService.registrar(authentication.getName(), pedido.aPedidoDTO());
		return ResponseEntity.status(HttpStatus.CREATED).body(PedidoRespuestaDTO.de(creado));
	}

	@GetMapping
	@Operation(summary = "Buscar pedidos",
			description = "Pedidos de la unidad del cajero autenticado, del más nuevo al más viejo. "
					+ "Filtra por fecha desde, fecha hasta y plato; los tres son opcionales y se pueden combinar.")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Página de pedidos"),
			@ApiResponse(responseCode = "400", description = "Filtros inválidos",
					content = @Content(schema = @Schema(implementation = ApiError.class))),
			@ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
			@ApiResponse(responseCode = "403", description = "El usuario no es empleado", content = @Content)
	})
	public PaginaPedidosDTO buscar(
			@Parameter(description = "Fecha desde, inclusive (aaaa-mm-dd)", example = "2026-12-01")
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@Parameter(description = "Fecha hasta, inclusive (aaaa-mm-dd)", example = "2026-12-20")
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@Parameter(description = "Solo pedidos que incluyen este plato", example = "26")
			@RequestParam(required = false) Integer platoId,
			@Parameter(description = "Número de página, empieza en 0")
			@RequestParam(defaultValue = "0") int pagina,
			@Parameter(description = "Pedidos por página, de 1 a 100")
			@RequestParam(defaultValue = "10") int tamanio,
			Authentication authentication) {
		if (pagina < 0) {
			throw new ValidacionException("pagina", "La página no puede ser negativa");
		}
		if (tamanio < 1 || tamanio > TAMANIO_MAXIMO) {
			throw new ValidacionException("tamanio", "El tamaño de página tiene que estar entre 1 y " + TAMANIO_MAXIMO);
		}
		// El orden es fijo: un sort libre por parámetro puede pedir un campo que no existe
		PageRequest pageable = PageRequest.of(pagina, tamanio,
				Sort.by(Sort.Direction.DESC, "fecha").and(Sort.by(Sort.Direction.DESC, "id")));
		return PaginaPedidosDTO.de(
				pedidoService.buscarPedidos(authentication.getName(), desde, hasta, platoId, pageable));
	}

	// Un filtro con formato inválido (por ejemplo desde=ayer) vuelve como 400 con el mismo formato de error
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiError> filtroInvalido(MethodArgumentTypeMismatchException e) {
		return ResponseEntity.badRequest()
				.body(new ApiError(e.getName(), "El valor de " + e.getName() + " no tiene un formato válido"));
	}
}
