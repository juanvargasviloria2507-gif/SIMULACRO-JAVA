/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.vetcare.model;

/**
 *
 * @author guill
 */
public abstract class Persona {
    protected String nombreCompleto;
    protected String telefono;
    protected String correo;
    protected Estado estado;
    
    public Persona() {
    }
    public Persona(String nombreCompleto, String telefono, String correo, Estado estado) {
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
        this.estado = estado;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public Estado getEstado() {
        return estado;
    }
    
    

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }
    
    
    
    
}
