package com.vetcare.model;

// Representa la tabla intermedia medical_record_medicines
public class MedicalRecordMedicine {

    private Integer id;
    private Integer medicalRecordId;
    private Medicine medicamento;
    private Integer cantidadUtilizada;

    public MedicalRecordMedicine() {
    }

    public MedicalRecordMedicine(Integer id, Integer medicalRecordId, Medicine medicamento, Integer cantidadUtilizada) {
        this.id = id;
        this.medicalRecordId = medicalRecordId;
        this.medicamento = medicamento;
        this.cantidadUtilizada = cantidadUtilizada;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getMedicalRecordId() { return medicalRecordId; }
    public void setMedicalRecordId(Integer medicalRecordId) { this.medicalRecordId = medicalRecordId; }

    public Medicine getMedicamento() { return medicamento; }
    public void setMedicamento(Medicine medicamento) { this.medicamento = medicamento; }

    public Integer getCantidadUtilizada() { return cantidadUtilizada; }
    public void setCantidadUtilizada(Integer cantidadUtilizada) { this.cantidadUtilizada = cantidadUtilizada; }
}
