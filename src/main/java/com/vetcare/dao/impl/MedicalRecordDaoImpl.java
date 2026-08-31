package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.MedicalRecordDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicalRecordDaoImpl implements MedicalRecordDao {

    @Override
    public MedicalRecord guardar(Connection connection, MedicalRecord medicalRecord) throws PersistenceException {
        String sql = "INSERT INTO medical_records (appointment_id, pet_id, veterinarian_id, sintomas, diagnostico, " +
                     "tratamiento, observaciones, fecha_atencion, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, medicalRecord.getCita().getId());
            ps.setInt(2, medicalRecord.getMascota().getId());
            ps.setInt(3, medicalRecord.getVeterinario().getId());
            ps.setString(4, medicalRecord.getSintomas());
            ps.setString(5, medicalRecord.getDiagnostico());
            ps.setString(6, medicalRecord.getTratamiento());
            ps.setString(7, medicalRecord.getObservaciones());

            if (medicalRecord.getFechaAtencion() != null) {
                ps.setTimestamp(8, Timestamp.valueOf(medicalRecord.getFechaAtencion()));
            } else {
                ps.setNull(8, java.sql.Types.TIMESTAMP);
            }

            ps.setString(9, medicalRecord.getEstado().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    medicalRecord.setId(rs.getInt(1));
                }
            }
            return medicalRecord;

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar la atención médica", e);
        }
    }

    @Override
    public Optional<MedicalRecord> buscarPorId(Integer id) throws PersistenceException {
        String sql = "SELECT * FROM medical_records WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAMedicalRecord(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar la atención médica por id", e);
        }
    }

    @Override
    public Optional<MedicalRecord> buscarPorCitaId(Integer appointmentId) throws PersistenceException {
        String sql = "SELECT * FROM medical_records WHERE appointment_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, appointmentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAMedicalRecord(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar la atención médica por cita", e);
        }
    }

    @Override
    public List<MedicalRecord> listarPorMascota(Integer petId) throws PersistenceException {
        String sql = "SELECT * FROM medical_records WHERE pet_id = ?";
        List<MedicalRecord> registros = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, petId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    registros.add(mapearFilaAMedicalRecord(rs));
                }
            }
            return registros;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar el historial médico de la mascota", e);
        }
    }

    @Override
    public void actualizar(Connection connection, MedicalRecord medicalRecord) throws PersistenceException {
        String sql = "UPDATE medical_records SET sintomas = ?, diagnostico = ?, tratamiento = ?, " +
                     "observaciones = ?, fecha_atencion = ?, estado = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, medicalRecord.getSintomas());
            ps.setString(2, medicalRecord.getDiagnostico());
            ps.setString(3, medicalRecord.getTratamiento());
            ps.setString(4, medicalRecord.getObservaciones());

            if (medicalRecord.getFechaAtencion() != null) {
                ps.setTimestamp(5, Timestamp.valueOf(medicalRecord.getFechaAtencion()));
            } else {
                ps.setNull(5, java.sql.Types.TIMESTAMP);
            }

            ps.setString(6, medicalRecord.getEstado().name());
            ps.setInt(7, medicalRecord.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar la atención médica", e);
        }
    }

    @Override
    public void agregarMedicamentoUtilizado(Connection connection, MedicalRecordMedicine item) throws PersistenceException {
        String sql = "INSERT INTO medical_record_medicines (medical_record_id, medicine_id, cantidad_utilizada) VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, item.getMedicalRecordId());
            ps.setInt(2, item.getMedicamento().getId());
            ps.setInt(3, item.getCantidadUtilizada());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al registrar el medicamento utilizado", e);
        }
    }

    private MedicalRecord mapearFilaAMedicalRecord(ResultSet rs) throws SQLException, PersistenceException {
        MedicalRecord medicalRecord = new MedicalRecord();
        medicalRecord.setId(rs.getInt("id"));

        AppointmentDaoImpl appointmentDao = new AppointmentDaoImpl();
        Appointment cita = appointmentDao.buscarPorId(rs.getInt("appointment_id")).orElse(null);
        medicalRecord.setCita(cita);

        PetDaoImpl petDao = new PetDaoImpl();
        Pet mascota = petDao.buscarPorId(rs.getInt("pet_id")).orElse(null);
        medicalRecord.setMascota(mascota);

        VeterinarianDaoImpl veterinarianDao = new VeterinarianDaoImpl();
        Veterinarian veterinario = veterinarianDao.buscarPorId(rs.getInt("veterinarian_id")).orElse(null);
        medicalRecord.setVeterinario(veterinario);

        medicalRecord.setSintomas(rs.getString("sintomas"));
        medicalRecord.setDiagnostico(rs.getString("diagnostico"));
        medicalRecord.setTratamiento(rs.getString("tratamiento"));
        medicalRecord.setObservaciones(rs.getString("observaciones"));

        Timestamp fechaAtencion = rs.getTimestamp("fecha_atencion");
        if (fechaAtencion != null) {
            medicalRecord.setFechaAtencion(fechaAtencion.toLocalDateTime());
        }

        medicalRecord.setEstado(EstadoCita.valueOf(rs.getString("estado")));

        return medicalRecord;
    }
}