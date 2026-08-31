package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.VeterinarianDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Estado;
import com.vetcare.model.Veterinarian;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VeterinarianDaoImpl implements VeterinarianDao {

    @Override
    public Veterinarian guardar(Veterinarian veterinarian) throws PersistenceException {
        String sql = "INSERT INTO veterinarians (numero_documento, nombre, tarjeta_profesional, especialidad, telefono, correo, estado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, veterinarian.getNumeroDocumento());
            ps.setString(2, veterinarian.getNombreCompleto());
            ps.setString(3, veterinarian.getTarjetaProfesional());
            ps.setString(4, veterinarian.getEspecialidad());
            ps.setString(5, veterinarian.getTelefono());
            ps.setString(6, veterinarian.getCorreo());
            ps.setString(7, veterinarian.getEstado().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    veterinarian.setId(rs.getInt(1));
                }
            }
            return veterinarian;

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar el veterinario", e);
        }
    }

    @Override
    public Optional<Veterinarian> buscarPorId(Integer id) throws PersistenceException {
        String sql = "SELECT * FROM veterinarians WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAVeterinarian(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar el veterinario por id", e);
        }
    }

    @Override
    public List<Veterinarian> listarTodos() throws PersistenceException {
        String sql = "SELECT * FROM veterinarians";
        List<Veterinarian> veterinarians = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                veterinarians.add(mapearFilaAVeterinarian(rs));
            }
            return veterinarians;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar los veterinarios", e);
        }
    }

    @Override
    public List<Veterinarian> buscarPorEspecialidad(String especialidad) throws PersistenceException {
        String sql = "SELECT * FROM veterinarians WHERE especialidad = ?";
        List<Veterinarian> veterinarians = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, especialidad);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    veterinarians.add(mapearFilaAVeterinarian(rs));
                }
            }
            return veterinarians;

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar veterinarios por especialidad", e);
        }
    }

    @Override
    public Veterinarian actualizar(Veterinarian veterinarian) throws PersistenceException {
        String sql = "UPDATE veterinarians SET numero_documento = ?, nombre = ?, tarjeta_profesional = ?, " +
                     "especialidad = ?, telefono = ?, correo = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, veterinarian.getNumeroDocumento());
            ps.setString(2, veterinarian.getNombreCompleto());
            ps.setString(3, veterinarian.getTarjetaProfesional());
            ps.setString(4, veterinarian.getEspecialidad());
            ps.setString(5, veterinarian.getTelefono());
            ps.setString(6, veterinarian.getCorreo());
            ps.setString(7, veterinarian.getEstado().name());
            ps.setInt(8, veterinarian.getId());

            ps.executeUpdate();
            return veterinarian;

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar el veterinario", e);
        }
    }

    @Override
    public void desactivar(Integer id) throws PersistenceException {
        String sql = "UPDATE veterinarians SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Estado.INACTIVO.name());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al desactivar el veterinario", e);
        }
    }

    @Override
    public boolean existeDocumento(String numeroDocumento) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM veterinarians WHERE numero_documento = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, numeroDocumento);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al verificar el documento del veterinario", e);
        }
    }

    @Override
    public boolean existeTarjetaProfesional(String tarjetaProfesional) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM veterinarians WHERE tarjeta_profesional = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tarjetaProfesional);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al verificar la tarjeta profesional del veterinario", e);
        }
    }

    private Veterinarian mapearFilaAVeterinarian(ResultSet rs) throws SQLException {
        Veterinarian veterinarian = new Veterinarian();
        veterinarian.setId(rs.getInt("id"));
        veterinarian.setNumeroDocumento(rs.getString("numero_documento"));
        veterinarian.setNombreCompleto(rs.getString("nombre"));
        veterinarian.setTarjetaProfesional(rs.getString("tarjeta_profesional"));
        veterinarian.setEspecialidad(rs.getString("especialidad"));
        veterinarian.setTelefono(rs.getString("telefono"));
        veterinarian.setCorreo(rs.getString("correo"));
        veterinarian.setEstado(Estado.valueOf(rs.getString("estado")));
        return veterinarian;
    }
}