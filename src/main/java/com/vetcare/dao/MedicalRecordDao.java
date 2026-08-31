package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.MedicalRecord;
import com.vetcare.model.MedicalRecordMedicine;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface MedicalRecordDao {

    // Recibe la Connection para participar de la transacción de finalización de atención
    MedicalRecord guardar(Connection connection, MedicalRecord medicalRecord) throws PersistenceException;

    Optional<MedicalRecord> buscarPorId(Integer id) throws PersistenceException;

    Optional<MedicalRecord> buscarPorCitaId(Integer appointmentId) throws PersistenceException;

    List<MedicalRecord> listarPorMascota(Integer petId) throws PersistenceException;

    void actualizar(Connection connection, MedicalRecord medicalRecord) throws PersistenceException;

    void agregarMedicamentoUtilizado(Connection connection, MedicalRecordMedicine item) throws PersistenceException;
}
