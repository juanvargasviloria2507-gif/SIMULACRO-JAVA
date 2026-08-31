package com.vetcare.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Appointment {

    private Integer id;
    private Pet mascota;
    private Veterinarian veterinario;
    private LocalDate fecha;
    private LocalTime hora;
    private String motivo;
    private EstadoCita estado;
    private LocalDateTime fechaCreacion;

    public Appointment() {
    }

    public Appointment(Integer id, Pet mascota, Veterinarian veterinario, LocalDate fecha, LocalTime hora,
                        String motivo, EstadoCita estado, LocalDateTime fechaCreacion) {
        this.id = id;
        this.mascota = mascota;
        this.veterinario = veterinario;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Pet getMascota() { return mascota; }
    public void setMascota(Pet mascota) { this.mascota = mascota; }

    public Veterinarian getVeterinario() { return veterinario; }
    public void setVeterinario(Veterinarian veterinario) { this.veterinario = veterinario; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    @Override
    public String toString() {
        return fecha + " " + hora + " - " + mascota.getNombre() + " con " + veterinario.getNombreCompleto() + " [" + estado + "]";
    }
}
