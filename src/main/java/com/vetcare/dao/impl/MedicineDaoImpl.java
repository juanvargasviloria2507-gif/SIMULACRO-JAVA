package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.MedicineDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Estado;
import com.vetcare.model.Medicine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicineDaoImpl implements MedicineDao {

    @Override
    public Medicine guardar(Medicine medicine) throws PersistenceException {
        String sql = "INSERT INTO medicines (codigo, nombre, presentacion, laboratorio, cantidad_disponible, " +
                     "cantidad_minima, precio_unitario, estado, fecha_registro) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, medicine.getCodigo());
            ps.setString(2, medicine.getNombre());
            ps.setString(3, medicine.getPresentacion());
            ps.setString(4, medicine.getLaboratorio());
            ps.setInt(5, medicine.getCantidadDisponible());
            ps.setInt(6, medicine.getCantidadMinima());
            ps.setDouble(7, medicine.getPrecioUnitario());
            ps.setString(8, medicine.getEstado().name());
            ps.setDate(9, Date.valueOf(medicine.getFechaRegistro()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    medicine.setId(rs.getInt(1));
                }
            }
            return medicine;

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar el medicamento", e);
        }
    }

    @Override
    public Optional<Medicine> buscarPorId(Integer id) throws PersistenceException {
        String sql = "SELECT * FROM medicines WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAMedicine(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar el medicamento por id", e);
        }
    }

    @Override
    public List<Medicine> listarTodos() throws PersistenceException {
        String sql = "SELECT * FROM medicines";
        List<Medicine> medicines = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                medicines.add(mapearFilaAMedicine(rs));
            }
            return medicines;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar los medicamentos", e);
        }
    }

    @Override
    public List<Medicine> listarConBajoInventario() throws PersistenceException {
        String sql = "SELECT * FROM medicines WHERE cantidad_disponible <= cantidad_minima";
        List<Medicine> medicines = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                medicines.add(mapearFilaAMedicine(rs));
            }
            return medicines;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar medicamentos con bajo inventario", e);
        }
    }

    @Override
    public Medicine actualizar(Medicine medicine) throws PersistenceException {
        String sql = "UPDATE medicines SET codigo = ?, nombre = ?, presentacion = ?, laboratorio = ?, " +
                     "cantidad_disponible = ?, cantidad_minima = ?, precio_unitario = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, medicine.getCodigo());
            ps.setString(2, medicine.getNombre());
            ps.setString(3, medicine.getPresentacion());
            ps.setString(4, medicine.getLaboratorio());
            ps.setInt(5, medicine.getCantidadDisponible());
            ps.setInt(6, medicine.getCantidadMinima());
            ps.setDouble(7, medicine.getPrecioUnitario());
            ps.setString(8, medicine.getEstado().name());
            ps.setInt(9, medicine.getId());

            ps.executeUpdate();
            return medicine;

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar el medicamento", e);
        }
    }

    @Override
    public void desactivar(Integer id) throws PersistenceException {
        String sql = "UPDATE medicines SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Estado.INACTIVO.name());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al desactivar el medicamento", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM medicines WHERE codigo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al verificar el código del medicamento", e);
        }
    }

    @Override
    public void descontarExistencias(Connection connection, Integer medicineId, Integer cantidad) throws PersistenceException {
        // IMPORTANTE: este método NO abre ni cierra su propia Connection.
        // Usa la 'connection' que le pasa MedicalRecordServiceImpl.finalizarAtencion(),
        // para que este UPDATE participe del mismo commit/rollback de esa transacción.
        String sql = "UPDATE medicines SET cantidad_disponible = cantidad_disponible - ? " +
                     "WHERE id = ? AND cantidad_disponible >= ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, medicineId);
            ps.setInt(3, cantidad);

            int filasAfectadas = ps.executeUpdate();

            if (filasAfectadas == 0) {
                throw new PersistenceException(
                    "No se pudo descontar el inventario: stock insuficiente o medicamento no encontrado", null);
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al descontar existencias del medicamento", e);
        }
    }

    private Medicine mapearFilaAMedicine(ResultSet rs) throws SQLException {
        Medicine medicine = new Medicine();
        medicine.setId(rs.getInt("id"));
        medicine.setCodigo(rs.getString("codigo"));
        medicine.setNombre(rs.getString("nombre"));
        medicine.setPresentacion(rs.getString("presentacion"));
        medicine.setLaboratorio(rs.getString("laboratorio"));
        medicine.setCantidadDisponible(rs.getInt("cantidad_disponible"));
        medicine.setCantidadMinima(rs.getInt("cantidad_minima"));
        medicine.setPrecioUnitario(rs.getDouble("precio_unitario"));
        medicine.setEstado(Estado.valueOf(rs.getString("estado")));
        medicine.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
        return medicine;
    }
}