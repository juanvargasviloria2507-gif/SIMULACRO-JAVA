package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.UserDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Estado;
import com.vetcare.model.Rol;
import com.vetcare.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    @Override
    public User guardar(User user) throws PersistenceException {
        String sql = "INSERT INTO users (nombre_usuario, contrasena, rol, estado) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getNombreUsuario());
            ps.setString(2, user.getContrasena());
            ps.setString(3, user.getRol().name());
            ps.setString(4, user.getEstado().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
            return user;

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar el usuario", e);
        }
    }

    @Override
    public Optional<User> buscarPorNombreUsuario(String nombreUsuario) throws PersistenceException {
        String sql = "SELECT * FROM users WHERE nombre_usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAUser(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar el usuario por nombre de usuario", e);
        }
    }

    @Override
    public List<User> listarTodos() throws PersistenceException {
        String sql = "SELECT * FROM users";
        List<User> users = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapearFilaAUser(rs));
            }
            return users;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar los usuarios", e);
        }
    }

    @Override
    public User actualizar(User user) throws PersistenceException {
        String sql = "UPDATE users SET nombre_usuario = ?, contrasena = ?, rol = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getNombreUsuario());
            ps.setString(2, user.getContrasena());
            ps.setString(3, user.getRol().name());
            ps.setString(4, user.getEstado().name());
            ps.setInt(5, user.getId());

            ps.executeUpdate();
            return user;

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar el usuario", e);
        }
    }

    @Override
    public void desactivar(Integer id) throws PersistenceException {
        String sql = "UPDATE users SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Estado.INACTIVO.name());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al desactivar el usuario", e);
        }
    }

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) throws PersistenceException {
        String sql = "SELECT COUNT(*) FROM users WHERE nombre_usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al verificar el nombre de usuario", e);
        }
    }

    private User mapearFilaAUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setNombreUsuario(rs.getString("nombre_usuario"));
        user.setContrasena(rs.getString("contrasena"));
        user.setRol(Rol.valueOf(rs.getString("rol")));
        user.setEstado(Estado.valueOf(rs.getString("estado")));
        return user;
    }
}