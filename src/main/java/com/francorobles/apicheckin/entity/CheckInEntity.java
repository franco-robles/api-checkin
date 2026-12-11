package com.francorobles.apicheckin.entity;

import com.francorobles.apicheckin.dto.CheckinEntityDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "checkin")
public class CheckInEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private String reserva;
    private String nombre;
    private String apellido;
    private String dni;
    private LocalDate fechaDeNacimiento;
    private String email;
    private String telefono;
    private String nacionalidad;
    private String provincia;//o ciudad
    private String direccion;
    private String codigo_postal;
    private String patente;
    private boolean cargado;
    @Column(updatable = false)
    private LocalDateTime fechaCreacion;
    //private String terminos;


    public CheckInEntity(CheckinEntityDTO checkinDTO){
        this.reserva = checkinDTO.getReserva();
        this.nombre = checkinDTO.getNombre();
        this.apellido = checkinDTO.getApellido();
        this.fechaDeNacimiento = checkinDTO.getFechaDeNacimiento();
        this.dni = checkinDTO.getDni();
        this.email = checkinDTO.getEmail();
        this.telefono = checkinDTO.getTelefono();
        this.direccion = checkinDTO.getDireccion();
        this.nacionalidad = checkinDTO.getNacionalidad();
        this.provincia = checkinDTO.getProvincia();
        this.codigo_postal = checkinDTO.getCodigo_postal();
        this.patente = checkinDTO.getPatente();
        this.cargado = false;

    }
    @PrePersist
    protected void alCrear() {
        this.fechaCreacion = LocalDateTime.now();
    }
}
