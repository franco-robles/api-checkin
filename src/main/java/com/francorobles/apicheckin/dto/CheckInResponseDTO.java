package com.francorobles.apicheckin.dto;

import com.francorobles.apicheckin.entity.CheckInEntity;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Datos completos de un check-in almacenado en el sistema")
public record CheckInResponseDTO(
        @Schema(description = "Identificador único del check-in", example = "1")
        Long id,

        @Schema(description = "Número o código de reserva", example = "RES-1042")
        String reserva,

        @Schema(description = "Nombre del huésped", example = "Valentina")
        String nombre,

        @Schema(description = "Apellido del huésped", example = "Sosa")
        String apellido,

        @Schema(description = "Fecha de nacimiento del huésped (YYYY-MM-DD)", example = "1995-08-20", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDate fechaDeNacimiento,

        @Schema(description = "DNI, pasaporte o documento de identidad", example = "40112233")
        String dni,

        @Schema(description = "Teléfono de contacto", example = "1144559988")
        String telefono,

        @Schema(description = "Correo electrónico", example = "valen.sosa@gmail.com")
        String email,

        @Schema(description = "Domicilio", example = "Av. Corrientes 1234")
        String direccion,

        @Schema(description = "País de nacionalidad", example = "Argentina")
        String nacionalidad,

        @Schema(description = "Provincia o ciudad de residencia", example = "Buenos Aires")
        String provincia,

        @Schema(description = "Código postal", example = "1043")
        String codigo_postal,

        @Schema(description = "Patente del vehículo", example = "AD 774 LP")
        String patente,

        @Schema(description = "Indica si recepción ya cargó los datos del huésped", example = "false")
        boolean cargado,

        @Schema(description = "Fecha y hora en que se registró el check-in", example = "2026-12-04T10:30:00")
        LocalDateTime fechaCreacion
) {
    public static CheckInResponseDTO fromEntity(CheckInEntity entity) {
        return new CheckInResponseDTO(
                entity.getId(),
                entity.getReserva(),
                entity.getNombre(),
                entity.getApellido(),
                entity.getFechaDeNacimiento(),
                entity.getDni(),
                entity.getTelefono(),
                entity.getEmail(),
                entity.getDireccion(),
                entity.getNacionalidad(),
                entity.getProvincia(),
                entity.getCodigo_postal(),
                entity.getPatente(),
                entity.isCargado(),
                entity.getFechaCreacion()
        );
    }
}