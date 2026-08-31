package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    User guardar(User user) throws PersistenceException;

    Optional<User> buscarPorNombreUsuario(String nombreUsuario) throws PersistenceException;

    List<User> listarTodos() throws PersistenceException;

    User actualizar(User user) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;

    boolean existeNombreUsuario(String nombreUsuario) throws PersistenceException;
}
