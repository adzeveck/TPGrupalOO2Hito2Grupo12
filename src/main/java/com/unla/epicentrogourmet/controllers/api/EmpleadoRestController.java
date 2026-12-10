package com.unla.epicentrogourmet.controllers.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.epicentrogourmet.dtos.api.EmpleadoApiDTO;
import com.unla.epicentrogourmet.dtos.api.EmpleadoRespuestaDTO;
import com.unla.epicentrogourmet.exceptions.ValidacionException;
import com.unla.epicentrogourmet.services.IEmpleadoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/responsable/empleados")
@PreAuthorize("hasRole('RESPONSABLE')")
@Tag(
        name = "Empleados del responsable",
        description = "Alta y consulta de empleados de la unidad del responsable autenticado"
)
public class EmpleadoRestController {

    private final IEmpleadoService empleadoService;

    public EmpleadoRestController(IEmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @GetMapping
    @Operation(
            summary = "Listar empleados activos",
            description = "Devuelve los empleados activos de la unidad del responsable autenticado. "
                    + "Los filtros son opcionales y se pueden combinar."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de empleados"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Error de validación o regla de negocio"
            ),
            @ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
            @ApiResponse(responseCode = "403", description = "El usuario no es responsable", content = @Content)
    })
    public List<EmpleadoRespuestaDTO> listar(
            @Parameter(hidden = true) Authentication authentication,

            @Parameter(description = "Filtra por nombre")
            @RequestParam(required = false) String nombre,

            @Parameter(description = "Filtra por apellido")
            @RequestParam(required = false) String apellido,

            @Parameter(description = "Filtra por DNI")
            @RequestParam(required = false) String dni,

            @Parameter(description = "Filtra por correo electrónico")
            @RequestParam(required = false) String email,

            @Parameter(description = "Tipo de empleado: COCINERO o CAJERO")
            @RequestParam(required = false) String tipo) {

        return empleadoService
                .listarActivos(
                        authentication.getName(),
                        nombre,
                        apellido,
                        dni,
                        email,
                        tipo)
                .stream()
                .map(EmpleadoRespuestaDTO::de)
                .toList();
    }

    @PostMapping
    @Operation(
            summary = "Crear empleado",
            description = "Crea un empleado en la unidad del responsable autenticado y envía "
                    + "sus credenciales por correo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Empleado creado"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o regla de negocio no cumplida"
            ),
            @ApiResponse(responseCode = "401", description = "Falta autenticarse", content = @Content),
            @ApiResponse(responseCode = "403", description = "El usuario no es responsable", content = @Content),
            @ApiResponse(
                    responseCode = "502",
                    description = "No se pudieron enviar las credenciales por correo",
                    content = @Content(schema = @Schema(implementation = MensajeResponse.class))
            )
    })
    public ResponseEntity<MensajeResponse> crear(
            @Parameter(hidden = true) Authentication authentication,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del empleado. Completá categoria para un cocinero "
                            + "o turno para un cajero.",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EmpleadoApiDTO.class),
                            examples = @ExampleObject(
                                    name = "Alta de cocinero",
                                    value = """
                            {
                              "nombre": "Ana",
                              "apellido": "García",
                              "dni": "30123456",
                              "fechaNacimiento": "1995-04-12",
                              "email": "ana@ejemplo.com",
                              "tipoEmpleado": "COCINERO",
                              "categoria": "COCINERO",
                              "especialidad": "Pastas"
                            }
                            """
                            )
                    )
            )
            @Valid @RequestBody EmpleadoApiDTO empleado) {

        empleadoService.crear(
                authentication.getName(),
                empleado.aEmpleadoFormDTO());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new MensajeResponse(
                        "Empleado creado. Se enviaron sus credenciales por correo."));
    }

    @ExceptionHandler(ValidacionException.class)
    public ResponseEntity<MensajeResponse> manejarValidacion(ValidacionException e) {
        return ResponseEntity
                .badRequest()
                .body(new MensajeResponse(e.getMessage()));
    }

    @ExceptionHandler(MailException.class)
    public ResponseEntity<MensajeResponse> manejarErrorDeCorreo(MailException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new MensajeResponse(
                        "No se pudo enviar el correo con las credenciales."));
    }

    public record MensajeResponse(String mensaje) {
    }
}