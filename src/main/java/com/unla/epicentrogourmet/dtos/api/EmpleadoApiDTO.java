package com.unla.epicentrogourmet.dtos.api;

import java.time.LocalDate;

import com.unla.epicentrogourmet.dtos.EmpleadoFormDTO;
import com.unla.epicentrogourmet.enums.CategoriaCocina;
import com.unla.epicentrogourmet.enums.Turno;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Schema(description = "Datos para dar de alta un empleado en la unidad del responsable autenticado")
public class EmpleadoApiDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre admite hasta 50 caracteres")
    @Schema(description = "Nombre del empleado", example = "Ana")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 50, message = "El apellido admite hasta 50 caracteres")
    @Schema(description = "Apellido del empleado", example = "García")
    private String apellido;

    @NotBlank(message = "El DNI es obligatorio")
    @Pattern(regexp = "\\d{7,10}", message = "El DNI debe tener entre 7 y 10 dígitos")
    @Schema(description = "DNI de 7 a 10 dígitos", example = "30123456")
    private String dni;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    @Schema(description = "Fecha de nacimiento, formato aaaa-mm-dd", example = "1995-04-12")
    private LocalDate fechaNacimiento;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Ingresá un correo válido")
    @Size(max = 100, message = "El correo admite hasta 100 caracteres")
    @Schema(description = "Correo que también será el usuario de acceso", example = "ana@example.com")
    private String email;

    @NotBlank(message = "Elegí el tipo de empleado")
    @Schema(description = "Tipo de empleado", allowableValues = {"COCINERO", "CAJERO"}, example = "COCINERO")
    private String tipoEmpleado;

    @Schema(description = "Categoría requerida para un cocinero", example = "COCINERO")
    private CategoriaCocina categoria;

    @Size(max = 100, message = "La especialidad admite hasta 100 caracteres")
    @Schema(description = "Especialidad del cocinero", example = "Pastas")
    private String especialidad;

    @Schema(description = "Turno requerido para un cajero", example = "MANIANA")
    private Turno turno;

    @AssertTrue(message = "Elegí una categoría para el cocinero")
    @Schema(hidden = true)
    public boolean isCategoriaValida() {
        return !"COCINERO".equals(tipoEmpleado) || categoria != null;
    }

    @AssertTrue(message = "Elegí un turno para el cajero")
    @Schema(hidden = true)
    public boolean isTurnoValido() {
        return !"CAJERO".equals(tipoEmpleado) || turno != null;
    }

    @AssertTrue(message = "El tipo de empleado debe ser cocinero o cajero")
    @Schema(hidden = true)
    public boolean isTipoEmpleadoValido() {
        return "COCINERO".equals(tipoEmpleado) || "CAJERO".equals(tipoEmpleado);
    }

    @AssertTrue(message = "El empleado tiene que ser mayor de edad")
    @Schema(hidden = true)
    public boolean isMayorDeEdad() {
        return fechaNacimiento == null
                || !fechaNacimiento.plusYears(18).isAfter(LocalDate.now());
    }

    public EmpleadoFormDTO aEmpleadoFormDTO() {
        EmpleadoFormDTO dto = new EmpleadoFormDTO();
        dto.setNombre(nombre);
        dto.setApellido(apellido);
        dto.setDni(dni);
        dto.setFechaNacimiento(fechaNacimiento);
        dto.setEmail(email);
        dto.setTipoEmpleado(tipoEmpleado);
        dto.setCategoria(categoria);
        dto.setEspecialidad(especialidad);
        dto.setTurno(turno);
        return dto;
    }
}