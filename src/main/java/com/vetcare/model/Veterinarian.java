package com.vetcare.model;

public class Veterinarian extends Persona{

    private Integer id;
    private String numeroDocumento;
    private String tarjetaProfesional;
    private String especialidad;

    public Veterinarian() {
    }

    public Veterinarian(Integer id, String numeroDocumento, String tarjetaProfesional, String especialidad, String nombreCompleto, String telefono, String correo, Estado estado) {
        super(nombreCompleto, telefono, correo, estado);
        this.id = id;
        this.numeroDocumento = numeroDocumento;
        this.tarjetaProfesional = tarjetaProfesional;
        this.especialidad = especialidad;
    }

    public Integer getId() {
        return id;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public String getTarjetaProfesional() {
        return tarjetaProfesional;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public void setTarjetaProfesional(String tarjetaProfesional) {
        this.tarjetaProfesional = tarjetaProfesional;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    @Override
    public String toString() {
        return "Dr(a). " + nombreCompleto + " - " + especialidad + " - " + estado;
    }
}
