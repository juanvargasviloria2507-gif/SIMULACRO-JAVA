package com.vetcare.controller;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Estado;
import com.vetcare.model.Rol;
import com.vetcare.model.User;
import com.vetcare.service.UserService;

import javax.swing.*;
import java.util.List;

// El Controller recibe las acciones del menú de JOptionPane y llama al Service.
// REGLA IMPORTANTE: aquí NO se escribe SQL ni se usa Connection directamente.
public class UserController {


private final UserService userService;

public UserController(UserService userService) {
    this.userService = userService;
}

public void mostrarMenu() {
    boolean salir = false;

    while (!salir) {
        String[] opciones = {
            "Registrar usuario",
            "Listar usuarios",
            "Actualizar usuario",
            "Desactivar usuario",
            "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Gestión de Usuarios",
                "VetCare",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]);

        switch (seleccion) {
            case 0 -> registrarDesdeUI();
            case 1 -> listarDesdeUI();
            case 2 -> actualizarDesdeUI();
            case 3 -> desactivarDesdeUI();
            default -> salir = true;
        }
    }
}

private void registrarDesdeUI() {
    try {
        String nombreUsuario = JOptionPane.showInputDialog(
                "Nombre de usuario:");

        if (nombreUsuario == null) {
            return;
        }

        String contrasena = JOptionPane.showInputDialog(
                "Contraseña:");

        if (contrasena == null) {
            return;
        }

        String[] roles = {
            "ADMIN",
            "RECEPCIONISTA",
            "VETERINARIO"
        };

        String rolSeleccionado = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el rol:",
                "Rol del usuario",
                JOptionPane.QUESTION_MESSAGE,
                null,
                roles,
                roles[0]);

        if (rolSeleccionado == null) {
            return;
        }

        User user = new User();

        user.setNombreUsuario(nombreUsuario);
        user.setContrasena(contrasena);
        user.setRol(Rol.valueOf(rolSeleccionado));
        user.setEstado(Estado.ACTIVO);

        userService.registrar(user);

        JOptionPane.showMessageDialog(
                null,
                "Usuario registrado correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE);

    } catch (IllegalArgumentException e) {
        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);

    } catch (PersistenceException e) {
        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al guardar el usuario. Intenta nuevamente.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

private void listarDesdeUI() {
    try {
        List<User> users = userService.listarTodos();

        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(
                    null,
                    "No hay usuarios registrados.");
            return;
        }

        StringBuilder sb = new StringBuilder(
                "Usuarios registrados:\n\n");

        for (User user : users) {
            sb.append("ID: ")
                    .append(user.getId())
                    .append("\nUsuario: ")
                    .append(user.getNombreUsuario())
                    .append("\nRol: ")
                    .append(user.getRol())
                    .append("\nEstado: ")
                    .append(user.getEstado())
                    .append("\n-------------------------\n");
        }

        JOptionPane.showMessageDialog(
                null,
                sb.toString(),
                "Lista de usuarios",
                JOptionPane.INFORMATION_MESSAGE);

    } catch (PersistenceException e) {
        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al consultar los usuarios. Intenta nuevamente.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

private void actualizarDesdeUI() {
    try {
        String idTexto = JOptionPane.showInputDialog(
                "Id del usuario a actualizar:");

        if (idTexto == null) {
            return;
        }

        Integer id = Integer.parseInt(idTexto);

        String nombreUsuario = JOptionPane.showInputDialog(
                "Nuevo nombre de usuario:");

        if (nombreUsuario == null) {
            return;
        }

        String contrasena = JOptionPane.showInputDialog(
                "Nueva contraseña:");

        if (contrasena == null) {
            return;
        }

        String[] roles = {
            "ADMIN",
            "RECEPCIONISTA",
            "VETERINARIO"
        };

        String rolSeleccionado = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el nuevo rol:",
                "Actualizar rol",
                JOptionPane.QUESTION_MESSAGE,
                null,
                roles,
                roles[0]);

        if (rolSeleccionado == null) {
            return;
        }

        String[] estados = {
            "ACTIVO",
            "INACTIVO"
        };

        String estadoSeleccionado = (String) JOptionPane.showInputDialog(
                null,
                "Seleccione el estado:",
                "Actualizar estado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                estados,
                estados[0]);

        if (estadoSeleccionado == null) {
            return;
        }

        User user = new User();

        user.setId(id);
        user.setNombreUsuario(nombreUsuario);
        user.setContrasena(contrasena);
        user.setRol(Rol.valueOf(rolSeleccionado));
        user.setEstado(Estado.valueOf(estadoSeleccionado));

        userService.actualizar(user);

        JOptionPane.showMessageDialog(
                null,
                "Usuario actualizado correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE);

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
                null,
                "El id debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE);

    } catch (PersistenceException e) {
        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al actualizar el usuario. Intenta nuevamente.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

private void desactivarDesdeUI() {
    try {
        String idTexto = JOptionPane.showInputDialog(
                "Id del usuario a desactivar:");

        if (idTexto == null) {
            return;
        }

        Integer id = Integer.parseInt(idTexto);

        userService.desactivar(id);

        JOptionPane.showMessageDialog(
                null,
                "Usuario desactivado correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE);

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
                null,
                "El id debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE);

    } catch (PersistenceException e) {
        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al desactivar el usuario. Intenta nuevamente.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}


}
