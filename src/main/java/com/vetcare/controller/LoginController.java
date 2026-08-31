package com.vetcare.controller;

import com.vetcare.exception.PersistenceException;
import com.vetcare.exception.UnauthorizedActionException;
import com.vetcare.model.User;
import com.vetcare.service.AuthService;

import javax.swing.*;

public class LoginController {


private final AuthService authService;

public LoginController(AuthService authService) {
    this.authService = authService;
}

public User iniciarSesion() {

    while (true) {

        String nombreUsuario = JOptionPane.showInputDialog(
                null,
                "Ingrese su nombre de usuario:",
                "Inicio de sesión - VetCare",
                JOptionPane.QUESTION_MESSAGE
        );

        if (nombreUsuario == null) {
            return null;
        }

        String contrasena = JOptionPane.showInputDialog(
                null,
                "Ingrese su contraseña:",
                "Inicio de sesión - VetCare",
                JOptionPane.QUESTION_MESSAGE
        );

        if (contrasena == null) {
            return null;
        }

        try {

            User usuarioAutenticado = authService.autenticar(
                    nombreUsuario,
                    contrasena
            );

            JOptionPane.showMessageDialog(
                    null,
                    "Bienvenido " + usuarioAutenticado.getNombreUsuario()
                            + "\nRol: " + usuarioAutenticado.getRol(),
                    "Inicio de sesión exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return usuarioAutenticado;

        } catch (UnauthorizedActionException e) {

            int opcion = JOptionPane.showConfirmDialog(
                    null,
                    e.getMessage() + "\n\n¿Desea intentar nuevamente?",
                    "Error de autenticación",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.ERROR_MESSAGE
            );

            if (opcion != JOptionPane.YES_OPTION) {
                return null;
            }

        } catch (PersistenceException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "Ocurrió un error al iniciar sesión. Intenta nuevamente.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}


}
