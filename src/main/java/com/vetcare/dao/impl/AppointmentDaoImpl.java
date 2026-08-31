package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.AppointmentDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Appointment;
import com.vetcare.model.EstadoCita;
import com.vetcare.model.Pet;
import com.vetcare.model.Veterinarian;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentDaoImpl implements AppointmentDao {

    @Override
    public Appointment guardar(Appointment appointment) throws PersistenceException {
        String sql = "INSERT INTO appointments (pet_id, veterinarian_id, fecha, hora, motivo, estado, fecha_creacion) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, appointment.getMascota().getId());
            ps.setInt(2, appointment.getVeterinario().getId());
            ps.setDate(3, Date.valueOf(appointment.getFecha()));
            ps.setTime(4, Time.valueOf(appointment.getHora()));
            ps.setString(5, appointment.getMotivo());
            ps.setString(6, appointment.getEstado().name());
            ps.setTimestamp(7, Timestamp.valueOf(appointment.getFechaCreacion()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    appointment.setId(rs.getInt(1));
                }
            }
            return appointment;

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar la cita", e);
        }
    }

    @Override
    public Optional<Appointment> buscarPorId(Integer id) throws PersistenceException {
        String sql = "SELECT * FROM appointments WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAAppointment(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar la cita por id", e);
        }
    }

    @Override
    public List<Appointment> listarPorMascota(Integer petId) throws PersistenceException {
        String sql = "SELECT * FROM appointments WHERE pet_id = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, petId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapearFilaAAppointment(rs));
                }
            }
            return appointments;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar las citas de la mascota", e);
        }
    }

    @Override
    public List<Appointment> listarPorVeterinario(Integer veterinarianId) throws PersistenceException {
        String sql = "SELECT * FROM appointments WHERE veterinarian_id = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, veterinarianId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapearFilaAAppointment(rs));
                }
            }
            return appointments;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar las citas del veterinario", e);
        }
    }

    @Override
    public List<Appointment> listarPorFecha(LocalDate fecha) throws PersistenceException {
        String sql = "SELECT * FROM appointments WHERE fecha = ?";
        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fecha));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    appointments.add(mapearFilaAAppointment(rs));
                }
            }
            return appointments;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar las citas por fecha", e);
        }
    }

    @Override
    public Appointment actualizar(Appointment appointment) throws PersistenceException {
        String sql = "UPDATE appointments SET pet_id = ?, veterinarian_id = ?, fecha = ?, hora = ?, " +
                     "motivo = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, appointment.getMascota().getId());
            ps.setInt(2, appointment.getVeterinario().getId());
            ps.setDate(3, Date.valueOf(appointment.getFecha()));
            ps.setTime(4, Time.valueOf(appointment.getHora()));
            ps.setString(5, appointment.getMotivo());
            ps.setString(6, appointment.getEstado().name());
            ps.setInt(7, appointment.getId());

            ps.executeUpdate();
            return appointment;

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar la cita", e);
        }
    }

    @Override
    public void cambiarEstado(Integer id, EstadoCita nuevoEstado) throws PersistenceException {
        String sql = "UPDATE appointments SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al cambiar el estado de la cita", e);
        }
    }
    
    @Override
    public void cambiarEstado(Connection connection, Integer id, EstadoCita nuevoEstado) throws PersistenceException {
        String sql = "UPDATE appointments SET estado = ? WHERE id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenceException("Error al cambiar el estado de la cita", e);
        }
    }

    @Override
    public boolean existeConflictoHorario(Integer veterinarianId, Integer petId, LocalDate fecha, LocalTime hora) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM appointments " +
                     "WHERE (veterinarian_id = ? OR pet_id = ?) AND fecha = ? AND hora = ? AND estado != 'CANCELADA'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, veterinarianId);
            ps.setInt(2, petId);
            ps.setDate(3, Date.valueOf(fecha));
            ps.setTime(4, Time.valueOf(hora));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al verificar conflicto de horario", e);
        }
    }

    private Appointment mapearFilaAAppointment(ResultSet rs) throws SQLException, PersistenceException {
        Appointment appointment = new Appointment();
        appointment.setId(rs.getInt("id"));

        PetDaoImpl petDao = new PetDaoImpl();
        Pet mascota = petDao.buscarPorId(rs.getInt("pet_id")).orElse(null);
        appointment.setMascota(mascota);

        VeterinarianDaoImpl veterinarianDao = new VeterinarianDaoImpl();
        Veterinarian veterinario = veterinarianDao.buscarPorId(rs.getInt("veterinarian_id")).orElse(null);
        appointment.setVeterinario(veterinario);

        appointment.setFecha(rs.getDate("fecha").toLocalDate());
        appointment.setHora(rs.getTime("hora").toLocalTime());
        appointment.setMotivo(rs.getString("motivo"));
        appointment.setEstado(EstadoCita.valueOf(rs.getString("estado")));
        appointment.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());

        return appointment;
    }
}