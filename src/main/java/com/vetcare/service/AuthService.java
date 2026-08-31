package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.User;

public interface AuthService {

    // Lanza UnauthorizedActionException si el usuario no existe, está inactivo, o la contraseña no coincide
    User autenticar(String nombreUsuario, String contrasena) throws UnauthorizedActionException, PersistenceException;
}
