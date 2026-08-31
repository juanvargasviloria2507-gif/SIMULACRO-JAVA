package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.User;

import java.util.List;

public interface UserService {

    User registrar(User user) throws PersistenceException;

    List<User> listarTodos() throws PersistenceException;

    User actualizar(User user) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;
}
