package com.vetcare.service.impl;

import com.vetcare.dao.UserDao;
import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.User;
import com.vetcare.service.AuthService;

public class AuthServiceImpl implements AuthService {

    private final UserDao userDao;

    public AuthServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User autenticar(String nombreUsuario, String contrasena) throws UnauthorizedActionException, PersistenceException {
        User user = userDao.buscarPorNombreUsuario(nombreUsuario)
                .orElseThrow(() -> new UnauthorizedActionException("Usuario o contraseña incorrectos"));

        if (user.getEstado() != Estado.ACTIVO) {
            throw new UnauthorizedActionException("El usuario está inactivo, contacta al administrador");
        }

        if (!user.getContrasena().equals(contrasena)) {
            throw new UnauthorizedActionException("Usuario o contraseña incorrectos");
        }

        return user;
    }
}