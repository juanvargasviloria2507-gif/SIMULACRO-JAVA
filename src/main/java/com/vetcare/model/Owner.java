package com.vetcare.model;

import java.time.LocalDate;

public class Owner extends Persona {

    private Integer id;
    private String tipoIdentificacion;
    private String numeroIdentificacion;
    private String direccion;
    private LocalDate fechaRegistro;

    public Owner() {
    }


    public Owner(Integer id, String tipoIdentificacion, String numeroIdentificacion, String direccion, LocalDate fechaRegistro, String nombreCompleto, String telefono, String correo, Estado estado) {
        super(nombreCompleto, telefono, correo, estado);
        this.id = id;
        this.tipoIdentificacion = tipoIdentificacion;
        this.numeroIdentificacion = numeroIdentificacion;
        this.direccion = direccion;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getId() {
        return id;
    }

    public String getTipoIdentificacion() {
        return tipoIdentificacion;
    }

    public String getNumeroIdentificacion() {
        return numeroIdentificacion;
    }

    public String getDireccion() {
        return direccion;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setTipoIdentificacion(String tipoIdentificacion) {
        this.tipoIdentificacion = tipoIdentificacion;
    }

    public void setNumeroIdentificacion(String numeroIdentificacion) {
        this.numeroIdentificacion = numeroIdentificacion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    

    @Override
    public String toString() {
        // TODO: ajusta el formato de salida para que se vea legible en los listados de JOptionPane
        return nombreCompleto + " (" + numeroIdentificacion + ") - " + estado;
    }
}
