package com.vetcare.controller;

import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Owner;
import com.vetcare.service.OwnerService;

import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

// El Controller recibe las acciones del menú de JOptionPane y llama al Service.
// REGLA IMPORTANTE: aquí NO se escribe SQL ni se usa Connection directamente.
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            String[] opciones = {
                "Registrar propietario",
                "Listar propietarios",
                "Buscar por identificación",
                "Actualizar propietario",
                "Desactivar propietario",
                "Volver"
            };

            int seleccion = JOptionPane.showOptionDialog(
                    null,
                    "Gestión de Propietarios",
                    "VetCare",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opciones,
                    opciones[0]);

            switch (seleccion) {
                case 0 -> registrarDesdeUI();
                case 1 -> listarDesdeUI();
                case 2 -> buscarPorIdentificacionDesdeUI();
                case 3 -> actualizarDesdeUI();
                case 4 -> desactivarDesdeUI();
                default -> salir = true;
            }
        }
    }

    private void registrarDesdeUI() {
        try {
            String tipoIdentificacion = JOptionPane.showInputDialog("Tipo de identificación (CC, CE, etc.):");
            String numeroIdentificacion = JOptionPane.showInputDialog("Número de identificación:");
            String nombreCompleto = JOptionPane.showInputDialog("Nombre completo:");
            String telefono = JOptionPane.showInputDialog("Teléfono:");
            String correo = JOptionPane.showInputDialog("Correo electrónico:");
            String direccion = JOptionPane.showInputDialog("Dirección:");

            Owner owner = new Owner(null, tipoIdentificacion, numeroIdentificacion, direccion, LocalDate.now(),
                    nombreCompleto, telefono, correo, Estado.ACTIVO);

            ownerService.registrar(owner);
            JOptionPane.showMessageDialog(null, "Propietario registrado correctamente.");

        } catch (DuplicateOwnerDocumentException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al guardar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarDesdeUI() {
        try {
            List<Owner> owners = ownerService.listarTodos();

            if (owners.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay propietarios registrados.");
                return;
            }

            StringBuilder sb = new StringBuilder("Propietarios registrados:\n\n");
            for (Owner owner : owners) {
                sb.append(owner.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());

        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al consultar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorIdentificacionDesdeUI() {
        try {
            String numeroIdentificacion = JOptionPane.showInputDialog("Número de identificación a buscar:");

            var ownerOpt = ownerService.listarTodos().stream()
                    .filter(o -> o.getNumeroIdentificacion().equals(numeroIdentificacion))
                    .findFirst();

            if (ownerOpt.isPresent()) {
                JOptionPane.showMessageDialog(null, ownerOpt.get().toString());
            } else {
                JOptionPane.showMessageDialog(null, "No se encontró ningún propietario con esa identificación.");
            }

        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al buscar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id del propietario a actualizar:");
            Integer id = Integer.parseInt(idTexto);

            Owner owner = ownerService.buscarPorId(id);

            String nombreCompleto = JOptionPane.showInputDialog("Nombre completo:", owner.getNombreCompleto());
            String telefono = JOptionPane.showInputDialog("Teléfono:", owner.getTelefono());
            String correo = JOptionPane.showInputDialog("Correo:", owner.getCorreo());
            String direccion = JOptionPane.showInputDialog("Dirección:", owner.getDireccion());

            owner.setNombreCompleto(nombreCompleto);
            owner.setTelefono(telefono);
            owner.setCorreo(correo);
            owner.setDireccion(direccion);

            ownerService.actualizar(owner);
            JOptionPane.showMessageDialog(null, "Propietario actualizado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (OwnerNotFoundException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al actualizar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desactivarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id del propietario a desactivar:");
            Integer id = Integer.parseInt(idTexto);

            ownerService.desactivar(id);
            JOptionPane.showMessageDialog(null, "Propietario desactivado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (OwnerNotFoundException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al desactivar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}