package com.vetcare.controller;

import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Veterinarian;
import com.vetcare.service.VeterinarianService;

import javax.swing.*;
import java.util.List;

public class VeterinarianController {

    private final VeterinarianService veterinarianService;

    public VeterinarianController(VeterinarianService veterinarianService) {
        this.veterinarianService = veterinarianService;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            String[] opciones = {
                "Registrar veterinario",
                "Listar veterinarios",
                "Buscar por especialidad",
                "Actualizar veterinario",
                "Desactivar veterinario",
                "Volver"
            };

            int seleccion = JOptionPane.showOptionDialog(
                    null, "Gestión de Veterinarios", "VetCare",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opciones, opciones[0]);

            switch (seleccion) {
                case 0 -> registrarDesdeUI();
                case 1 -> listarDesdeUI();
                case 2 -> buscarPorEspecialidadDesdeUI();
                case 3 -> actualizarDesdeUI();
                case 4 -> desactivarDesdeUI();
                default -> salir = true;
            }
        }
    }

    private void registrarDesdeUI() {
        try {
            String numeroDocumento = JOptionPane.showInputDialog("Número de documento:");
            String nombreCompleto = JOptionPane.showInputDialog("Nombre completo:");
            String tarjetaProfesional = JOptionPane.showInputDialog("Tarjeta profesional:");
            String especialidad = JOptionPane.showInputDialog("Especialidad:");
            String telefono = JOptionPane.showInputDialog("Teléfono:");
            String correo = JOptionPane.showInputDialog("Correo:");

            Veterinarian veterinarian = new Veterinarian(null, numeroDocumento, tarjetaProfesional, especialidad,
                    nombreCompleto, telefono, correo, Estado.ACTIVO);

            veterinarianService.registrar(veterinarian);
            JOptionPane.showMessageDialog(null, "Veterinario registrado correctamente.");

        } catch (DuplicateVeterinarianLicenseException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al guardar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarDesdeUI() {
        try {
            List<Veterinarian> veterinarians = veterinarianService.listarTodos();

            if (veterinarians.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay veterinarios registrados.");
                return;
            }

            StringBuilder sb = new StringBuilder("Veterinarios registrados:\n\n");
            for (Veterinarian v : veterinarians) {
                sb.append(v.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());

        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al consultar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buscarPorEspecialidadDesdeUI() {
        try {
            String especialidad = JOptionPane.showInputDialog("Especialidad a buscar:");
            List<Veterinarian> veterinarians = veterinarianService.buscarPorEspecialidad(especialidad);

            if (veterinarians.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay veterinarios con esa especialidad.");
                return;
            }

            StringBuilder sb = new StringBuilder("Veterinarios encontrados:\n\n");
            for (Veterinarian v : veterinarians) {
                sb.append(v.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());

        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al buscar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id del veterinario a actualizar:");
            Integer id = Integer.parseInt(idTexto);

            Veterinarian veterinarian = veterinarianService.buscarPorId(id);
            if (veterinarian == null) {
                JOptionPane.showMessageDialog(null, "No se encontró el veterinario.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String nombreCompleto = JOptionPane.showInputDialog("Nombre completo:", veterinarian.getNombreCompleto());
            String especialidad = JOptionPane.showInputDialog("Especialidad:", veterinarian.getEspecialidad());
            String telefono = JOptionPane.showInputDialog("Teléfono:", veterinarian.getTelefono());
            String correo = JOptionPane.showInputDialog("Correo:", veterinarian.getCorreo());

            veterinarian.setNombreCompleto(nombreCompleto);
            veterinarian.setEspecialidad(especialidad);
            veterinarian.setTelefono(telefono);
            veterinarian.setCorreo(correo);

            veterinarianService.actualizar(veterinarian);
            JOptionPane.showMessageDialog(null, "Veterinario actualizado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al actualizar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desactivarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id del veterinario a desactivar:");
            Integer id = Integer.parseInt(idTexto);

            veterinarianService.desactivar(id);
            JOptionPane.showMessageDialog(null, "Veterinario desactivado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al desactivar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}