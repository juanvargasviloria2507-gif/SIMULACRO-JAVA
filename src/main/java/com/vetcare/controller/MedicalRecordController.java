package com.vetcare.controller;

import com.vetcare.exception.InsufficientStockException;
import com.vetcare.exception.InvalidAppointmentStateException;
import com.vetcare.exception.MedicineNotFoundException;
import com.vetcare.exception.MedicalRecordAlreadyExistsException;
import com.vetcare.exception.PersistenceException;
import com.vetcare.model.MedicalRecord;
import com.vetcare.model.MedicalRecordMedicine;
import com.vetcare.model.Medicine;
import com.vetcare.service.MedicalRecordService;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordController {


private final MedicalRecordService medicalRecordService;

public MedicalRecordController(MedicalRecordService medicalRecordService) {
    this.medicalRecordService = medicalRecordService;
}

public void mostrarMenu() {

    boolean salir = false;

    while (!salir) {

        String[] opciones = {
                "Iniciar atención",
                "Registrar diagnóstico",
                "Finalizar atención",
                "Consultar historial médico",
                "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Gestión de Atención Médica",
                "VetCare",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        switch (seleccion) {
            case 0 -> iniciarAtencionDesdeUI();
            case 1 -> registrarDiagnosticoDesdeUI();
            case 2 -> finalizarAtencionDesdeUI();
            case 3 -> consultarHistorialDesdeUI();
            default -> salir = true;
        }
    }
}

private void iniciarAtencionDesdeUI() {

    try {

        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la cita CONFIRMADA:"
        );

        if (idTexto == null) {
            return;
        }

        Integer appointmentId = Integer.parseInt(idTexto);

        MedicalRecord medicalRecord =
                medicalRecordService.iniciarAtencion(appointmentId);

        JOptionPane.showMessageDialog(
                null,
                "Atención iniciada correctamente.\n"
                        + "ID de atención: " + medicalRecord.getId()
                        + "\nMascota: "
                        + medicalRecord.getMascota().getNombre()
                        + "\nVeterinario: "
                        + medicalRecord.getVeterinario().getNombreCompleto(),
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID de la cita debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (InvalidAppointmentStateException |
             MedicalRecordAlreadyExistsException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "No se puede iniciar la atención",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Error de persistencia",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void registrarDiagnosticoDesdeUI() {

    try {

        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la atención:"
        );

        if (idTexto == null) {
            return;
        }

        Integer medicalRecordId = Integer.parseInt(idTexto);

        String diagnostico = JOptionPane.showInputDialog(
                null,
                "Ingrese el diagnóstico:"
        );

        if (diagnostico == null) {
            return;
        }

        String tratamiento = JOptionPane.showInputDialog(
                null,
                "Ingrese el tratamiento:"
        );

        if (tratamiento == null) {
            return;
        }

        String observaciones = JOptionPane.showInputDialog(
                null,
                "Ingrese las observaciones:"
        );

        if (observaciones == null) {
            return;
        }

        medicalRecordService.registrarDiagnostico(
                medicalRecordId,
                diagnostico,
                tratamiento,
                observaciones
        );

        JOptionPane.showMessageDialog(
                null,
                "Diagnóstico registrado correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID de la atención debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void finalizarAtencionDesdeUI() {

    try {

        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la atención:"
        );

        if (idTexto == null) {
            return;
        }

        Integer medicalRecordId = Integer.parseInt(idTexto);

        List<MedicalRecordMedicine> medicamentos =
                solicitarMedicamentos();

        if (medicamentos == null) {
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                null,
                "¿Desea finalizar la atención médica?",
                "Confirmar finalización",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        medicalRecordService.finalizarAtencion(
                medicalRecordId,
                medicamentos
        );

        JOptionPane.showMessageDialog(
                null,
                "Atención médica finalizada correctamente.\n"
                        + "La cita quedó en estado FINALIZADA.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID de la atención debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (InsufficientStockException |
             MedicineNotFoundException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Error con medicamento",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Error al finalizar la atención",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private List<MedicalRecordMedicine> solicitarMedicamentos() {

    List<MedicalRecordMedicine> medicamentos = new ArrayList<>();

    int agregarMedicamento = JOptionPane.showConfirmDialog(
            null,
            "¿Desea registrar medicamentos utilizados?",
            "Medicamentos",
            JOptionPane.YES_NO_OPTION
    );

    if (agregarMedicamento != JOptionPane.YES_OPTION) {
        return medicamentos;
    }

    boolean continuar = true;

    while (continuar) {

        try {

            String idTexto = JOptionPane.showInputDialog(
                    null,
                    "Ingrese el ID del medicamento:"
            );

            if (idTexto == null) {
                return null;
            }

            Integer medicineId = Integer.parseInt(idTexto);

            String cantidadTexto = JOptionPane.showInputDialog(
                    null,
                    "Ingrese la cantidad utilizada:"
            );

            if (cantidadTexto == null) {
                return null;
            }

            Integer cantidad = Integer.parseInt(cantidadTexto);

            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(
                        null,
                        "La cantidad debe ser mayor que cero.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                continue;
            }

            Medicine medicine = new Medicine();
            medicine.setId(medicineId);

            MedicalRecordMedicine item =
                    new MedicalRecordMedicine();

            item.setMedicamento(medicine);
            item.setCantidadUtilizada(cantidad);

            medicamentos.add(item);

            int otra = JOptionPane.showConfirmDialog(
                    null,
                    "¿Desea agregar otro medicamento?",
                    "Medicamentos",
                    JOptionPane.YES_NO_OPTION
            );

            continuar = otra == JOptionPane.YES_OPTION;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    null,
                    "El ID y la cantidad deben ser números válidos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    return medicamentos;
}

private void consultarHistorialDesdeUI() {

    try {

        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la mascota:"
        );

        if (idTexto == null) {
            return;
        }

        Integer petId = Integer.parseInt(idTexto);

        List<MedicalRecord> historial =
                medicalRecordService.consultarHistorialMedico(petId);

        if (historial.isEmpty()) {

            JOptionPane.showMessageDialog(
                    null,
                    "La mascota no tiene historial médico registrado.",
                    "Historial médico",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        StringBuilder mensaje =
                new StringBuilder("HISTORIAL MÉDICO\n\n");

        for (MedicalRecord record : historial) {

            mensaje.append("ID atención: ")
                    .append(record.getId())
                    .append("\n");

            mensaje.append("Fecha: ")
                    .append(record.getFechaAtencion())
                    .append("\n");

            mensaje.append("Veterinario: ");

            if (record.getVeterinario() != null) {
                mensaje.append(
                        record.getVeterinario().getNombreCompleto()
                );
            } else {
                mensaje.append("No disponible");
            }

            mensaje.append("\n");

            mensaje.append("Síntomas: ")
                    .append(record.getSintomas() != null
                            ? record.getSintomas()
                            : "No registrados")
                    .append("\n");

            mensaje.append("Diagnóstico: ")
                    .append(record.getDiagnostico() != null
                            ? record.getDiagnostico()
                            : "No registrado")
                    .append("\n");

            mensaje.append("Tratamiento: ")
                    .append(record.getTratamiento() != null
                            ? record.getTratamiento()
                            : "No registrado")
                    .append("\n");

            mensaje.append("Observaciones: ")
                    .append(record.getObservaciones() != null
                            ? record.getObservaciones()
                            : "Sin observaciones")
                    .append("\n");

            mensaje.append("Estado: ")
                    .append(record.getEstado())
                    .append("\n");

            mensaje.append("-----------------------------\n");
        }

        JOptionPane.showMessageDialog(
                null,
                mensaje.toString(),
                "Historial médico",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID de la mascota debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Error al consultar historial",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

}
