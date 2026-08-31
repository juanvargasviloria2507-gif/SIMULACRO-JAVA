package com.vetcare.service.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.AppointmentDao;
import com.vetcare.dao.MedicalRecordDao;
import com.vetcare.dao.MedicineDao;
import com.vetcare.exception.*;
import com.vetcare.model.Appointment;
import com.vetcare.model.EstadoCita;
import com.vetcare.model.MedicalRecord;
import com.vetcare.model.MedicalRecordMedicine;
import com.vetcare.service.MedicalRecordService;
import com.vetcare.service.MedicineService;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordDao medicalRecordDao;
    private final AppointmentDao appointmentDao;
    private final MedicineDao medicineDao;
    private final MedicineService medicineService;

    public MedicalRecordServiceImpl(MedicalRecordDao medicalRecordDao, AppointmentDao appointmentDao,
                                     MedicineDao medicineDao, MedicineService medicineService) {
        this.medicalRecordDao = medicalRecordDao;
        this.appointmentDao = appointmentDao;
        this.medicineDao = medicineDao;
        this.medicineService = medicineService;
    }

    @Override
    public MedicalRecord iniciarAtencion(Integer appointmentId)
            throws InvalidAppointmentStateException, MedicalRecordAlreadyExistsException, PersistenceException {

        Appointment appointment = appointmentDao.buscarPorId(appointmentId)
                .orElseThrow(() -> new InvalidAppointmentStateException("No se encontró la cita con id " + appointmentId));

        if (appointment.getEstado() != EstadoCita.CONFIRMADA) {
            throw new InvalidAppointmentStateException(
                "Solo se puede iniciar la atención de una cita CONFIRMADA. Estado actual: " + appointment.getEstado());
        }

        if (medicalRecordDao.buscarPorCitaId(appointmentId).isPresent()) {
            throw new MedicalRecordAlreadyExistsException("Ya existe una atención registrada para esta cita");
        }

        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setCita(appointment);
        medicalRecord.setMascota(appointment.getMascota());
        medicalRecord.setVeterinario(appointment.getVeterinario());
        medicalRecord.setFechaAtencion(LocalDateTime.now());
        medicalRecord.setEstado(EstadoCita.EN_ATENCION);

        try (Connection conn = DatabaseConnection.getConnection()) {
            medicalRecordDao.guardar(conn, medicalRecord);
        } catch (SQLException e) {
            throw new PersistenceException("Error al abrir conexión para iniciar la atención", e);
        }

        appointmentDao.cambiarEstado(appointmentId, EstadoCita.EN_ATENCION);

        return medicalRecord;
    }

    @Override
    public void registrarDiagnostico(Integer medicalRecordId, String diagnostico, String tratamiento, String observaciones)
            throws PersistenceException {

        MedicalRecord medicalRecord = medicalRecordDao.buscarPorId(medicalRecordId)
                .orElseThrow(() -> new PersistenceException("No se encontró la atención con id " + medicalRecordId, null));

        medicalRecord.setDiagnostico(diagnostico);
        medicalRecord.setTratamiento(tratamiento);
        medicalRecord.setObservaciones(observaciones);

        try (Connection conn = DatabaseConnection.getConnection()) {
            medicalRecordDao.actualizar(conn, medicalRecord);
        } catch (SQLException e) {
            throw new PersistenceException("Error al abrir conexión para registrar el diagnóstico", e);
        }
    }

    @Override
    public void finalizarAtencion(Integer medicalRecordId, List<MedicalRecordMedicine> medicamentosUtilizados)
            throws InsufficientStockException, MedicineNotFoundException, PersistenceException {

        Connection connection = null;
        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            MedicalRecord medicalRecord = medicalRecordDao.buscarPorId(medicalRecordId)
                    .orElseThrow(() -> new PersistenceException("No se encontró la atención con id " + medicalRecordId, null));

            if (medicalRecord.getDiagnostico() == null || medicalRecord.getDiagnostico().isBlank()) {
                throw new PersistenceException("No se puede finalizar la atención sin un diagnóstico registrado", null);
            }

            for (MedicalRecordMedicine item : medicamentosUtilizados) {
                Integer medicineId = item.getMedicamento().getId();
                Integer cantidad = item.getCantidadUtilizada();

                medicineService.validarDisponibilidad(medicineId, cantidad);
                medicineDao.descontarExistencias(connection, medicineId, cantidad);

                item.setMedicalRecordId(medicalRecordId);
                medicalRecordDao.agregarMedicamentoUtilizado(connection, item);
            }

            medicalRecord.setEstado(EstadoCita.FINALIZADA);
            medicalRecordDao.actualizar(connection, medicalRecord);

            appointmentDao.cambiarEstado(connection, medicalRecord.getCita().getId(), EstadoCita.FINALIZADA);

            connection.commit();

        } catch (Exception e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
                }
            }

            if (e instanceof InsufficientStockException) throw (InsufficientStockException) e;
            if (e instanceof MedicineNotFoundException) throw (MedicineNotFoundException) e;
            if (e instanceof PersistenceException) throw (PersistenceException) e;
            throw new PersistenceException("Error al finalizar la atención médica", e);

        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException closeEx) {
                    System.err.println("Error al cerrar la conexión: " + closeEx.getMessage());
                }
            }
        }
    }

    @Override
    public List<MedicalRecord> consultarHistorialMedico(Integer petId) throws PersistenceException {
        return medicalRecordDao.listarPorMascota(petId);
    }
}