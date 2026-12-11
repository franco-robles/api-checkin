package com.francorobles.apicheckin.dto;

import com.francorobles.apicheckin.entity.CheckInEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Schema(description = "Datos enviados para registrar o actualizar un check-in")
public class CheckinEntityDTO {

    @Schema(description = "Número o código de reserva", example = "RES-1042")
    private String reserva;

    @Size(max = 100)
    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del huésped", example = "Valentina", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nombre;

    @Size(max = 100)
    @NotBlank(message = "El apellido es obligatorio")
    @Schema(description = "Apellido del huésped", example = "Sosa", requiredMode = Schema.RequiredMode.REQUIRED)
    private String apellido;

    @Size(max = 100)
    @NotBlank(message = "El DNI es obligatorio")
    @Schema(description = "DNI, pasaporte o documento de identidad", example = "40112233", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dni;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha de nacimiento debe ser anterior a hoy")
    @Schema(description = "Fecha de nacimiento del huésped (YYYY-MM-DD)", example = "1995-08-20", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate fechaDeNacimiento;

    @Size(max = 100)
    @Email(message = "El formato del correo no es válido")
    @Schema(description = "Correo electrónico", example = "valen.sosa@gmail.com")
    private String email;

    @Size(max = 100)
    @NotBlank(message = "El teléfono es obligatorio")
    @Schema(description = "Teléfono de contacto", example = "1144559988", requiredMode = Schema.RequiredMode.REQUIRED)
    private String telefono;

    @Size(max = 100)
    @NotBlank(message = "La dirección es obligatoria")
    @Schema(description = "Domicilio", example = "Av. Corrientes 1234", requiredMode = Schema.RequiredMode.REQUIRED)
    private String direccion;

    // Esto va a ser necesario para las estadísticas del hotel
    @Size(max = 100)
    @NotBlank(message = "La nacionalidad es obligatoria")
    @Schema(description = "País de nacionalidad", example = "Argentina", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nacionalidad;

    @Size(max = 100)
    @Schema(description = "Provincia o ciudad de residencia", example = "Buenos Aires")
    private String provincia;

    @Size(max = 100)
    @Schema(description = "Código postal", example = "1043")
    private String codigo_postal;

    @Size(max = 50)
    @Schema(description = "Patente del vehículo (opcional)", example = "AD 774 LP")
    private String patente;

    @Schema(description = "Indica si el check-in ya fue cargado en el sistema del hotel", example = "false")
    private boolean cargado;

    public CheckinEntityDTO(CheckInEntity checkin) {
        this.reserva = checkin.getReserva();
        this.nombre = checkin.getNombre();
        this.apellido = checkin.getApellido();
        this.dni = checkin.getDni();
        this.email = checkin.getEmail();
        this.telefono = checkin.getTelefono();
        this.direccion = checkin.getDireccion();
        this.nacionalidad = checkin.getNacionalidad();
        this.provincia = checkin.getProvincia();
        this.codigo_postal = checkin.getCodigo_postal();
        this.patente = checkin.getPatente();
        this.fechaDeNacimiento = checkin.getFechaDeNacimiento();
        this.cargado = false;
    }
}