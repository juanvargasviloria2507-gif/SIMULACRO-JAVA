package com.vetcare.service.impl;

import com.vetcare.dao.UserDao;
import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.User;
import com.vetcare.service.UserService;

import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User registrar(User user) throws PersistenceException {
        if (userDao.existeNombreUsuario(user.getNombreUsuario())) {
            throw new IllegalArgumentException("Ya existe un usuario con el nombre " + user.getNombreUsuario());
        }

        if (user.getNombreUsuario() == null || user.getNombreUsuario().isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        }
        if (user.getContrasena() == null || user.getContrasena().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }

        if (user.getEstado() == null) {
            user.setEstado(Estado.ACTIVO);
        }

        return userDao.guardar(user);
    }

    @Override
    public List<User> listarTodos() throws PersistenceException {
        return userDao.listarTodos();
    }

    @Override
    public User actualizar(User user) throws PersistenceException {
        return userDao.actualizar(user);
    }

    @Override
    public void desactivar(Integer id) throws PersistenceException {
        userDao.desactivar(id);
    }
}