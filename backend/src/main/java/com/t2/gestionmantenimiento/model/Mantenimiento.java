
package com.t2.gestionmantenimiento.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Entity
@Table(name = "mantenimientos")
public class Mantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El equipo es obligatorio")
    @Size(min = 2, max = 100, message = "El equipo debe tener entre 2 y 100 caracteres")
    private String equipo;

    @NotBlank(message = "El tipo de mantenimiento es obligatorio")
    @Pattern(
        regexp = "^(Preventivo|Correctivo|Predictivo)$",
        message = "El tipo debe ser Preventivo, Correctivo o Predictivo"
    )
    private String tipoMantenimiento;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(min = 5, max = 1000, message = "La descripción debe tener entre 5 y 1000 caracteres")
    private String descripcion;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotBlank(message = "El responsable es obligatorio")
    @Size(min = 3, max = 100, message = "El responsable debe tener entre 3 y 100 caracteres")
    private String responsable;

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
        regexp = "^(Pendiente|En proceso|Completado)$",
        message = "El estado debe ser Pendiente, En proceso o Completado"
    )
    private String estado;

    public Mantenimiento() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEquipo() {
        return equipo;
    }

    public void setEquipo(String equipo) {
        this.equipo = equipo;
    }

    public String getTipoMantenimiento() {
        return tipoMantenimiento;
    }

    public void setTipoMantenimiento(String tipoMantenimiento) {
        this.tipoMantenimiento = tipoMantenimiento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
