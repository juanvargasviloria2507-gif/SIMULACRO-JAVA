package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.OwnerDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Estado;
import com.vetcare.model.Owner;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OwnerDaoImpl implements OwnerDao {

    @Override
    public Owner guardar(Owner owner) throws PersistenceException {
        String sql = "INSERT INTO owners (tipo_identificacion, numero_identificacion, nombre_completo, telefono, correo, direccion, estado, fecha_registro) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, owner.getTipoIdentificacion());
            ps.setString(2, owner.getNumeroIdentificacion());
            ps.setString(3, owner.getNombreCompleto());
            ps.setString(4, owner.getTelefono());
            ps.setString(5, owner.getCorreo());
            ps.setString(6, owner.getDireccion());
            ps.setString(7, owner.getEstado().name());
            ps.setDate(8, Date.valueOf(owner.getFechaRegistro()));

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    owner.setId(rs.getInt(1));
                }
            }
            return owner;

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar el propietario", e);
        }
    }

    @Override
    public Optional<Owner> buscarPorId(Integer id) throws PersistenceException {
        String sql = "SELECT * FROM owners WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()){
                    return Optional.of(mapearFilaAOwner(rs));
                } else {
                    return Optional.empty();
                }
            }
            
            
            
        } catch (SQLException e){
             throw new PersistenceException("Error al buscar el propietario por id", e);
        }
        
    }

    @Override
    public Optional<Owner> buscarPorNumeroIdentificacion(String numeroIdentificacion) throws PersistenceException {
        String sql = "SELECT * FROM owners WHERE numero_identificacion = ? ";
        
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, numeroIdentificacion);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAOwner(rs));
                } else {
                    return Optional.empty();
                }
            }
            
        } catch (SQLException e){
            throw new PersistenceException("Error al buscar el propietario por numeroIdentificacion ", e);
        }
    }

    @Override
    public List<Owner> listarTodos() throws PersistenceException {
        String sql = "SELECT *FROM owners";
        
        List<Owner> owners = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                owners.add(mapearFilaAOwner(rs));
            }
            
            return owners;
        } catch (SQLException e) {
             throw new PersistenceException("Error al listar los propietarios", e);
        }
        
    }

   @Override
    public Owner actualizar(Owner owner) throws PersistenceException {
        String sql = "UPDATE owners SET tipo_identificacion = ?, numero_identificacion = ?, nombre_completo = ?, " +
                     "telefono = ?, correo = ?, direccion = ?, estado = ?, fecha_registro = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, owner.getTipoIdentificacion());
            ps.setString(2, owner.getNumeroIdentificacion());
            ps.setString(3, owner.getNombreCompleto());
            ps.setString(4, owner.getTelefono());
            ps.setString(5, owner.getCorreo());
            ps.setString(6, owner.getDireccion());
            ps.setString(7, owner.getEstado().name());
            ps.setDate(8, Date.valueOf(owner.getFechaRegistro()));
            ps.setInt(9, owner.getId());

            ps.executeUpdate();

            return owner;

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar el propietario", e);
        }
    }

    @Override
    public void desactivar(Integer id) throws PersistenceException {
        String sql = "UPDATE owners SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, Estado.INACTIVO.name());
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al desactivar el propietario", e);
        }
    }

    @Override
    public boolean existeCorreo(String correo) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM owners WHERE correo = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, correo);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int cantidad = rs.getInt(1);
                    return cantidad > 0;
                }
                
                return false;
            }
            
        } catch (SQLException e) {
            throw new PersistenceException("Error al listar los propietarios", e);
        }
    }

    // Método auxiliar sugerido para no repetir el mapeo ResultSet -> Owner en cada método
    private Owner mapearFilaAOwner(ResultSet rs) throws SQLException {
        Owner owner = new Owner();
        owner.setId(rs.getInt("id"));
        owner.setTipoIdentificacion(rs.getString("tipo_identificacion"));
        owner.setNumeroIdentificacion(rs.getString("numero_identificacion"));
        owner.setNombreCompleto(rs.getString("nombre_completo"));
        owner.setTelefono(rs.getString("telefono"));
        owner.setCorreo(rs.getString("correo"));
        owner.setDireccion(rs.getString("direccion"));
        owner.setEstado(Estado.valueOf(rs.getString("estado")));
        owner.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());
        return owner;
    }
}
