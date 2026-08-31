package com.vetcare.dao.impl;

import com.vetcare.config.DatabaseConnection;
import com.vetcare.dao.PetDao;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Estado;
import com.vetcare.model.Owner;
import com.vetcare.model.Pet;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import java.util.List;
import java.util.Optional;

public class PetDaoImpl implements PetDao {
    
    @Override
    public Pet guardar(Pet pet) throws PersistenceException {
        String sql = "INSERT INTO pets (nombre, especie, raza, sexo, fecha_nacimiento, peso, owner_id, estado, fecha_registro) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, pet.getNombre());
            ps.setString(2, pet.getEspecie());
            ps.setString(3, pet.getRaza());
            ps.setString(4, pet.getSexo());
            if (pet.getFechaNacimiento() != null){
                ps.setDate(5, Date.valueOf(pet.getFechaNacimiento()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }
            ps.setDouble(6, pet.getPeso());
            ps.setInt(7, pet.getPropietario().getId());
            ps.setString(8, pet.getEstado().name());
            ps.setDate(9, Date.valueOf(pet.getFechaRegistro()));
            
            ps.executeUpdate();
            
            try (ResultSet rs = ps.getGeneratedKeys()){
                if (rs.next()){
                    pet.setId(rs.getInt(1));
                }
            }
            
            return pet;
            

        } catch (SQLException e) {
            throw new PersistenceException("Error al guardar la mascota", e);
        }
    }

    // TODO: sigue el mismo patrón de OwnerDaoImpl (try-with-resources + PreparedStatement)
    // Recuerda: la tabla pets tiene una FK a owners (owner_id). Al mapear el ResultSet
    // necesitas reconstruir el Owner (puedes hacer un JOIN, o buscar el Owner por separado con OwnerDao)

   

    @Override
    public Optional<Pet> buscarPorId(Integer id) throws PersistenceException {
        String sql = "SELECT * FROM pets WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFilaAPet(rs));
                } else {
                    return Optional.empty();
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar la mascota por id", e);
        }
    }

    @Override
    public List<Pet> listarPorPropietario(Integer ownerId) throws PersistenceException {
        String sql = "SELECT * FROM pets WHERE owner_id = ?";
        List<Pet> pets = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pets.add(mapearFilaAPet(rs));
                }
            }

            return pets;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar las mascotas del propietario", e);
        }
    }
    
    @Override
    public List<Pet> buscarPorNombre(String nombre) throws PersistenceException {
        String sql = "SELECT * FROM pets WHERE nombre LIKE ?";
        List<Pet> pets = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pets.add(mapearFilaAPet(rs));
                }
            }

            return pets;

        } catch (SQLException e) {
            throw new PersistenceException("Error al buscar mascotas por nombre", e);
        }
    }

    @Override
    public List<Pet> listarTodos() throws PersistenceException {
        String sql = "SELECT * FROM pets";
        List<Pet> pets = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pets.add(mapearFilaAPet(rs));
            }

            return pets;

        } catch (SQLException e) {
            throw new PersistenceException("Error al listar las mascotas", e);
        }
    }

    @Override
    public Pet actualizar(Pet pet) throws PersistenceException {
        String sql = "UPDATE pets SET nombre = ?, especie = ?, raza = ?, sexo = ?, fecha_nacimiento = ?, " +
                     "peso = ?, owner_id = ?, estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pet.getNombre());
            ps.setString(2, pet.getEspecie());
            ps.setString(3, pet.getRaza());
            ps.setString(4, pet.getSexo());

            if (pet.getFechaNacimiento() != null) {
                ps.setDate(5, Date.valueOf(pet.getFechaNacimiento()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setDouble(6, pet.getPeso());
            ps.setInt(7, pet.getPropietario().getId());
            ps.setString(8, pet.getEstado().name());
            ps.setInt(9, pet.getId());

            ps.executeUpdate();

            return pet;

        } catch (SQLException e) {
            throw new PersistenceException("Error al actualizar la mascota", e);
        }
    }

   @Override
    public void desactivar(Integer id) throws PersistenceException {
        String sql = "UPDATE pets SET estado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, Estado.INACTIVO.name());
            ps.setInt(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenceException("Error al desactivar la mascota", e);
        }
    }
    
    private Pet mapearFilaAPet(ResultSet rs) throws SQLException, PersistenceException {
        Pet pet = new Pet();
        pet.setId(rs.getInt("id"));
        pet.setNombre(rs.getString("nombre"));
        pet.setEspecie(rs.getString("especie"));
        pet.setRaza(rs.getString("raza"));
        pet.setSexo(rs.getString("sexo"));

        Date fechaNacimiento = rs.getDate("fecha_nacimiento");
        if (fechaNacimiento != null) {
            pet.setFechaNacimiento(fechaNacimiento.toLocalDate());
        }

        pet.setPeso(rs.getDouble("peso"));

        OwnerDaoImpl ownerDao = new OwnerDaoImpl();
        Owner propietario = ownerDao.buscarPorId(rs.getInt("owner_id")).orElse(null);
        pet.setPropietario(propietario);

        pet.setEstado(Estado.valueOf(rs.getString("estado")));
        pet.setFechaRegistro(rs.getDate("fecha_registro").toLocalDate());

    return pet;
    }
}
