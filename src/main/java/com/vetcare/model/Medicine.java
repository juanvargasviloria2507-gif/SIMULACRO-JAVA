package com.vetcare.model;

import java.time.LocalDate;

public class Medicine {

    private Integer id;
    private String codigo;
    private String nombre;
    private String presentacion;
    private String laboratorio;
    private Integer cantidadDisponible;
    private Integer cantidadMinima;
    private Double precioUnitario;
    private Estado estado;
    private LocalDate fechaRegistro;

    public Medicine() {
    }

    public Medicine(Integer id, String codigo, String nombre, String presentacion, String laboratorio,
                     Integer cantidadDisponible, Integer cantidadMinima, Double precioUnitario,
                     Estado estado, LocalDate fechaRegistro) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.presentacion = presentacion;
        this.laboratorio = laboratorio;
        this.cantidadDisponible = cantidadDisponible;
        this.cantidadMinima = cantidadMinima;
        this.precioUnitario = precioUnitario;
        this.estado = estado;
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPresentacion() { return presentacion; }
    public void setPresentacion(String presentacion) { this.presentacion = presentacion; }

    public String getLaboratorio() { return laboratorio; }
    public void setLaboratorio(String laboratorio) { this.laboratorio = laboratorio; }

    public Integer getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(Integer cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public Integer getCantidadMinima() { return cantidadMinima; }
    public void setCantidadMinima(Integer cantidadMinima) { this.cantidadMinima = cantidadMinima; }

    public Double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Double precioUnitario) { this.precioUnitario = precioUnitario; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    @Override
    public String toString() {
        return nombre + " (" + codigo + ") - Stock: " + cantidadDisponible + " - " + estado;
    }
}
