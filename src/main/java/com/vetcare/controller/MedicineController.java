package com.vetcare.controller;

import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Medicine;
import com.vetcare.service.MedicineService;

import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            String[] opciones = {
                "Registrar medicamento",
                "Listar medicamentos",
                "Listar con bajo inventario",
                "Actualizar medicamento",
                "Desactivar medicamento",
                "Volver"
            };

            int seleccion = JOptionPane.showOptionDialog(
                    null, "Gestión de Medicamentos", "VetCare",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opciones, opciones[0]);

            switch (seleccion) {
                case 0 -> registrarDesdeUI();
                case 1 -> listarDesdeUI();
                case 2 -> listarBajoInventarioDesdeUI();
                case 3 -> actualizarDesdeUI();
                case 4 -> desactivarDesdeUI();
                default -> salir = true;
            }
        }
    }

    private void registrarDesdeUI() {
        try {
            String codigo = JOptionPane.showInputDialog("Código:");
            String nombre = JOptionPane.showInputDialog("Nombre:");
            String presentacion = JOptionPane.showInputDialog("Presentación:");
            String laboratorio = JOptionPane.showInputDialog("Laboratorio:");
            Integer cantidadDisponible = Integer.parseInt(JOptionPane.showInputDialog("Cantidad disponible:"));
            Integer cantidadMinima = Integer.parseInt(JOptionPane.showInputDialog("Cantidad mínima:"));
            Double precioUnitario = Double.parseDouble(JOptionPane.showInputDialog("Precio unitario:"));

            Medicine medicine = new Medicine(null, codigo, nombre, presentacion, laboratorio,
                    cantidadDisponible, cantidadMinima, precioUnitario, Estado.ACTIVO, LocalDate.now());

            medicineService.registrar(medicine);
            JOptionPane.showMessageDialog(null, "Medicamento registrado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Cantidad o precio ingresado no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al guardar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarDesdeUI() {
        try {
            List<Medicine> medicines = medicineService.listarTodos();

            if (medicines.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay medicamentos registrados.");
                return;
            }

            StringBuilder sb = new StringBuilder("Medicamentos registrados:\n\n");
            for (Medicine m : medicines) {
                sb.append(m.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());

        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al consultar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarBajoInventarioDesdeUI() {
        try {
            List<Medicine> medicines = medicineService.listarConBajoInventario();

            if (medicines.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay medicamentos con bajo inventario.");
                return;
            }

            StringBuilder sb = new StringBuilder("Medicamentos con bajo inventario:\n\n");
            for (Medicine m : medicines) {
                sb.append(m.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());

        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al consultar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id del medicamento a actualizar:");
            Integer id = Integer.parseInt(idTexto);

            Medicine medicine = medicineService.buscarPorId(id);

            String nombre = JOptionPane.showInputDialog("Nombre:", medicine.getNombre());
            Integer cantidadDisponible = Integer.parseInt(
                    JOptionPane.showInputDialog("Cantidad disponible:", medicine.getCantidadDisponible()));
            Double precioUnitario = Double.parseDouble(
                    JOptionPane.showInputDialog("Precio unitario:", medicine.getPrecioUnitario()));

            medicine.setNombre(nombre);
            medicine.setCantidadDisponible(cantidadDisponible);
            medicine.setPrecioUnitario(precioUnitario);

            medicineService.actualizar(medicine);
            JOptionPane.showMessageDialog(null, "Medicamento actualizado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id, la cantidad o el precio ingresado no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (MedicineNotFoundException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al actualizar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desactivarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id del medicamento a desactivar:");
            Integer id = Integer.parseInt(idTexto);

            medicineService.desactivar(id);
            JOptionPane.showMessageDialog(null, "Medicamento desactivado correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (MedicineNotFoundException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al desactivar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}