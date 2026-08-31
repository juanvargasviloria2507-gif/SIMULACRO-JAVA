package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.MedicalRecord;
import com.vetcare.model.MedicalRecordMedicine;

import java.util.List;

public interface MedicalRecordService {

    // Solo puede iniciarse desde una cita CONFIRMADA (InvalidAppointmentStateException si no lo está)
    // y una cita solo puede generar una atención (MedicalRecordAlreadyExistsException)
    MedicalRecord iniciarAtencion(Integer appointmentId)
            throws InvalidAppointmentStateException, MedicalRecordAlreadyExistsException, PersistenceException;

    void registrarDiagnostico(Integer medicalRecordId, String diagnostico, String tratamiento, String observaciones)
            throws PersistenceException;

    // Operación TRANSACCIONAL (ver punto 12 del enunciado):
    // 1) desactivar auto-commit
    // 2) actualizar la atención (diagnóstico obligatorio)
    // 3) registrar cada medicamento utilizado + descontar inventario (InsufficientStockException si falta stock)
    // 4) cambiar la cita asociada a FINALIZADA
    // 5) commit si todo va bien; rollback si algo falla; restaurar auto-commit siempre (finally)
    void finalizarAtencion(Integer medicalRecordId, List<MedicalRecordMedicine> medicamentosUtilizados)
            throws InsufficientStockException, MedicineNotFoundException, PersistenceException;

    List<MedicalRecord> consultarHistorialMedico(Integer petId) throws PersistenceException;
}
