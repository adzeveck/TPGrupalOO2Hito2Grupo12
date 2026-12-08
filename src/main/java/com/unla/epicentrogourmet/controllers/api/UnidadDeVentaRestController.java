package com.unla.epicentrogourmet.controllers.api;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.RegistroUnidadDTO;
import com.unla.epicentrogourmet.dtos.api.UnidadRespuestaDTO;
import com.unla.epicentrogourmet.entities.UnidadDeVenta;
import com.unla.epicentrogourmet.enums.TipoUnidad;
import com.unla.epicentrogourmet.services.IUnidadDeVentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// API de unidades de venta para el administrador del predio. Reutiliza el service del registro (PR #2):
// el controller solo traduce JSON <-> DTO; las validaciones y el guardado siguen en un solo lugar
@RestController
@RequestMapping("/api/v1/admin/unidades")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Unidades de venta", description = "Alta y consulta de las unidades de venta de los festivales (administrador)")
public class UnidadDeVentaRestController {

    private final IUnidadDeVentaService unidadDeVentaService;

    // Ejemplos del body para Swagger (festival 3 = Verano, el único que no terminó).
    // Son text blocks de Java 17: constantes, así que se pueden usar dentro de una anotación
    private static final String EJEMPLO_PUESTO = """
            {
              "tipoUnidad": "PUESTO_DESARMABLE",
              "festivalId": 3,
              "nombreComercial": "Arepas Venezolanas",
              "codigo": "PD00000010",
              "superficie": 8,
              "cantCarpas": 2,
              "tiempoMontaje": 30,
              "username": "responsable10@epicentro.com",
              "password": "12345678",
              "confirmarPassword": "12345678"
            }""";

    private static final String EJEMPLO_FOOD_TRUCK = """
            {
              "tipoUnidad": "FOOD_TRUCK",
              "festivalId": 3,
              "nombreComercial": "Pizza Móvil",
              "codigo": "FT00000010",
              "superficie": 12.5,
              "patente": "AG444DD",
              "requiereElectricidad": true,
              "username": "responsable11@epicentro.com",
              "password": "12345678",
              "confirmarPassword": "12345678"
            }""";

    public UnidadDeVentaRestController(IUnidadDeVentaService unidadDeVentaService) {
        this.unidadDeVentaService = unidadDeVentaService;
    }

    @PostMapping
    @Operation(summary = "Registrar una unidad de venta con su responsable",
            description = "Crea la unidad (Food Truck o Puesto Desarmable) y el usuario de su responsable, "
                    + "en un festival que no haya terminado. El código lleva el prefijo del tipo (FT o PD) "
                    + "seguido de 8 dígitos, y ni el código ni el email se pueden repetir. "
                    + "Devuelve la unidad creada con el canon que paga en su festival.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Unidad registrada"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o regla de negocio no cumplida",
                    content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
            @ApiResponse(responseCode = "403", description = "El usuario no es administrador", content = @Content)
    })
    public ResponseEntity<UnidadRespuestaDTO> registrar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos de la unidad y de su responsable. Elegí un ejemplo en el desplegable",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = RegistroUnidadDTO.class),
                            examples = {
                                    @ExampleObject(name = "Puesto desarmable", value = EJEMPLO_PUESTO),
                                    @ExampleObject(name = "Food truck", value = EJEMPLO_FOOD_TRUCK)
                            }))
            @Valid @RequestBody RegistroUnidadDTO registro) {
        UnidadDeVenta creada = unidadDeVentaService.registrar(registro);
        return ResponseEntity.status(HttpStatus.CREATED).body(UnidadRespuestaDTO.de(creada));
    }

    @GetMapping
    @Operation(summary = "Buscar unidades de venta",
            description = "Lista las unidades con el canon que paga cada una en su festival, ordenadas por la fecha "
                    + "del festival y por nombre. Los filtros son opcionales y se pueden combinar; sin filtros, trae todas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Unidades que cumplen los filtros (lista vacía si no hay ninguna)"),
            @ApiResponse(responseCode = "400", description = "Filtro inválido",
                    content = @Content(schema = @Schema(implementation = ApiExceptionHandler.ApiError.class))),
            @ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
            @ApiResponse(responseCode = "403", description = "El usuario no es administrador", content = @Content)
    })
    public ResponseEntity<List<UnidadRespuestaDTO>> buscar(
            @Parameter(description = "Id del festival (1 Primavera, 2 Invierno, 3 Verano)")
            @RequestParam(required = false) Integer festivalId,
            @Parameter(description = "Tipo de unidad")
            @RequestParam(required = false) TipoUnidad tipo,
            @Parameter(description = "Superficie mínima en m² (incluida)")
            @RequestParam(required = false) BigDecimal superficieMin,
            @Parameter(description = "Parte del nombre comercial, sin importar mayúsculas")
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(unidadDeVentaService.buscar(festivalId, tipo, superficieMin, nombre));
    }
}