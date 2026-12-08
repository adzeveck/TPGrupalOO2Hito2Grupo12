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
import com.unla.epicentrogourmet.dtos.api.CierreLiquidacionApiDTO;
import com.unla.epicentrogourmet.dtos.api.CierreLiquidacionRespuestaDTO;
import com.unla.epicentrogourmet.dtos.api.PaginaLiquidacionesDTO;
import com.unla.epicentrogourmet.exceptions.ValidacionException;
import com.unla.epicentrogourmet.services.ICierreLiquidacionService;
import com.unla.epicentrogourmet.services.ILiquidacionCerradaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// API de liquidaciones del responsable. Reutiliza CierreLiquidacionService y LiquidacionCerradaService: las
// mismas reglas que la pantalla web (solo el personal activo de su unidad, tramo pendiente de cada empleado)
@RestController
@RequestMapping("/api/v1/responsable/liquidaciones")
@PreAuthorize("hasRole('RESPONSABLE')")
@Tag(name = "Liquidaciones del responsable", description = "Cierre y búsqueda de liquidaciones de la unidad del responsable autenticado")
public class LiquidacionRestController {

    private static final int TAMANIO_MAXIMO = 100;

    private final ICierreLiquidacionService cierreLiquidacionService;
    private final ILiquidacionCerradaService liquidacionCerradaService;

    public LiquidacionRestController(ICierreLiquidacionService cierreLiquidacionService,
                                     ILiquidacionCerradaService liquidacionCerradaService) {
        this.cierreLiquidacionService = cierreLiquidacionService;
        this.liquidacionCerradaService = liquidacionCerradaService;
    }

    @PostMapping("/cierres")
    @Operation(summary = "Cerrar la liquidación de un período",
            description = "Calcula y guarda la liquidación de cada empleado activo de la unidad del responsable "
                    + "autenticado, por el tramo que tenga pendiente. Solo un responsable con unidad asignada puede cerrar.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Liquidaciones cerradas"),
            @ApiResponse(responseCode = "400", description = "Período inválido o sin días por liquidar",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
            @ApiResponse(responseCode = "403", description = "El usuario no es responsable", content = @Content)
    })
    public ResponseEntity<CierreLiquidacionRespuestaDTO> cerrar(@Valid @RequestBody CierreLiquidacionApiDTO cierre,
                                                                Authentication authentication) {
        int guardadas = cierreLiquidacionService.cerrar(authentication.getName(), cierre.getPeriodo());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CierreLiquidacionRespuestaDTO(cierre.getPeriodo(), guardadas));
    }

    @GetMapping
    @Operation(summary = "Buscar liquidaciones cerradas",
            description = "Liquidaciones cerradas de la unidad del responsable autenticado, de la más nueva a la más vieja. "
                    + "Filtra por empleado, fecha de cierre desde, fecha de cierre hasta y puesto; todos son opcionales "
                    + "y se pueden combinar.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de liquidaciones"),
            @ApiResponse(responseCode = "400", description = "Filtros inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
            @ApiResponse(responseCode = "403", description = "El usuario no es responsable", content = @Content)
    })
    public PaginaLiquidacionesDTO buscar(
            @Parameter(description = "Id del empleado", example = "18")
            @RequestParam(required = false) Integer empleadoId,
            @Parameter(description = "Cerradas desde este día, inclusive (aaaa-mm-dd)", example = "2026-12-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Cerradas hasta este día, inclusive (aaaa-mm-dd)", example = "2026-12-20")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Puesto del empleado: busca por texto, sin distinguir mayúsculas", example = "cocinero")
            @RequestParam(required = false) String puesto,
            @Parameter(description = "Número de página, empieza en 0")
            @RequestParam(defaultValue = "0") int pagina,
            @Parameter(description = "Liquidaciones por página, de 1 a 100")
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
        return PaginaLiquidacionesDTO.de(liquidacionCerradaService.buscarDeLaUnidad(
                authentication.getName(), empleadoId, desde, hasta, puesto, pageable));
    }

    // Un filtro con formato inválido (por ejemplo desde=ayer) vuelve como 400 con el mismo formato de error
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> filtroInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest()
                .body(new ApiError(e.getName(), "El valor de " + e.getName() + " no tiene un formato válido"));
    }
}