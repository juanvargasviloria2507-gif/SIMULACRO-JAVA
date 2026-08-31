package com.vetcare.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecord {

    private Integer id;
    private Appointment cita;
    private Pet mascota;
    private Veterinarian veterinario;
    private String sintomas;
    private String diagnostico;
    private String tratamiento;
    private String observaciones;
    private LocalDateTime fechaAtencion;
    private EstadoCita estado; // reutilizamos estado o crea un EstadoAtencion propio si lo prefieres
    private List<MedicalRecordMedicine> medicamentosUtilizados = new ArrayList<>();
    
    public MedicalRecord() {
    }
    public MedicalRecord(Integer id, Appointment cita, Pet mascota, Veterinarian veterinario, String sintomas, String diagnostico, String tratamiento, String observaciones, LocalDateTime fechaAtencion, EstadoCita estado) {
        this.id = id;
        this.cita = cita;
        this.mascota = mascota;
        this.veterinario = veterinario;
        this.sintomas = sintomas;
        this.diagnostico = diagnostico;
        this.tratamiento = tratamiento;
        this.observaciones = observaciones;
        this.fechaAtencion = fechaAtencion;
        this.estado = estado;
    }

    

    // TODO: agrega el constructor con todos los parámetros si lo necesitas

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Appointment getCita() { return cita; }
    public void setCita(Appointment cita) { this.cita = cita; }

    public Pet getMascota() { return mascota; }
    public void setMascota(Pet mascota) { this.mascota = mascota; }

    public Veterinarian getVeterinario() { return veterinario; }
    public void setVeterinario(Veterinarian veterinario) { this.veterinario = veterinario; }

    public String getSintomas() { return sintomas; }
    public void setSintomas(String sintomas) { this.sintomas = sintomas; }

    public String getDiagnostico() { return diagnostico; }
    public void setDiagnostico(String diagnostico) { this.diagnostico = diagnostico; }

    public String getTratamiento() { return tratamiento; }
    public void setTratamiento(String tratamiento) { this.tratamiento = tratamiento; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaAtencion() { return fechaAtencion; }
    public void setFechaAtencion(LocalDateTime fechaAtencion) { this.fechaAtencion = fechaAtencion; }

    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }

    public List<MedicalRecordMedicine> getMedicamentosUtilizados() { return medicamentosUtilizados; }
    public void setMedicamentosUtilizados(List<MedicalRecordMedicine> medicamentosUtilizados) { this.medicamentosUtilizados = medicamentosUtilizados; }
}
