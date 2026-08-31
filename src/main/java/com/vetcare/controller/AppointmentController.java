package com.vetcare.controller;

import com.vetcare.exception.AppointmentConflictException;
import com.vetcare.exception.InactiveOwnerException;
import com.vetcare.exception.InvalidAppointmentStateException;
import com.vetcare.exception.PersistenceException;
import com.vetcare.exception.VeterinarianNotAvailableException;
import com.vetcare.model.Appointment;
import com.vetcare.model.EstadoCita;
import com.vetcare.model.Pet;
import com.vetcare.model.Veterinarian;
import com.vetcare.service.AppointmentService;

import javax.swing.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

public class AppointmentController {


private final AppointmentService appointmentService;

public AppointmentController(AppointmentService appointmentService) {
    this.appointmentService = appointmentService;
}

public void mostrarMenu() {
    boolean salir = false;

    while (!salir) {

        String[] opciones = {
                "Programar cita",
                "Consultar citas por mascota",
                "Consultar citas por veterinario",
                "Consultar citas por fecha",
                "Cancelar cita",
                "Cambiar estado de cita",
                "Volver"
        };

        int seleccion = JOptionPane.showOptionDialog(
                null,
                "Gestión de Citas",
                "VetCare",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        switch (seleccion) {
            case 0 -> programarDesdeUI();
            case 1 -> listarPorMascotaDesdeUI();
            case 2 -> listarPorVeterinarioDesdeUI();
            case 3 -> listarPorFechaDesdeUI();
            case 4 -> cancelarDesdeUI();
            case 5 -> cambiarEstadoDesdeUI();
            default -> salir = true;
        }
    }
}

private void programarDesdeUI() {

    try {
        String petIdTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la mascota:"
        );

        if (petIdTexto == null) {
            return;
        }

        Integer petId = Integer.parseInt(petIdTexto);

        String veterinarioIdTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID del veterinario:"
        );

        if (veterinarioIdTexto == null) {
            return;
        }

        Integer veterinarioId = Integer.parseInt(veterinarioIdTexto);

        String fechaTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese la fecha de la cita:\nFormato: AAAA-MM-DD"
        );

        if (fechaTexto == null) {
            return;
        }

        LocalDate fecha = LocalDate.parse(fechaTexto);

        String horaTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese la hora de la cita:\nFormato: HH:mm"
        );

        if (horaTexto == null) {
            return;
        }

        LocalTime hora = LocalTime.parse(horaTexto);

        String motivo = JOptionPane.showInputDialog(
                null,
                "Ingrese el motivo de la cita:"
        );

        if (motivo == null) {
            return;
        }

        Pet mascota = new Pet();
        mascota.setId(petId);

        Veterinarian veterinario = new Veterinarian();
        veterinario.setId(veterinarioId);

        Appointment appointment = new Appointment();

        appointment.setMascota(mascota);
        appointment.setVeterinario(veterinario);
        appointment.setFecha(fecha);
        appointment.setHora(hora);
        appointment.setMotivo(motivo);

        appointmentService.programar(appointment);

        JOptionPane.showMessageDialog(
                null,
                "Cita programada correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "Los IDs deben ser números válidos.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (DateTimeParseException e) {

        JOptionPane.showMessageDialog(
                null,
                "La fecha o la hora no tienen un formato válido.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (InactiveOwnerException |
             VeterinarianNotAvailableException |
             AppointmentConflictException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "No se puede programar la cita",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (IllegalArgumentException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Datos inválidos",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al guardar la cita.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void listarPorMascotaDesdeUI() {

    try {
        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la mascota:"
        );

        if (idTexto == null) {
            return;
        }

        Integer petId = Integer.parseInt(idTexto);

        List<Appointment> appointments =
                appointmentService.listarPorMascota(petId);

        mostrarCitas(
                appointments,
                "Citas de la mascota"
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al consultar las citas.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void listarPorVeterinarioDesdeUI() {

    try {
        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID del veterinario:"
        );

        if (idTexto == null) {
            return;
        }

        Integer veterinarianId = Integer.parseInt(idTexto);

        List<Appointment> appointments =
                appointmentService.listarPorVeterinario(veterinarianId);

        mostrarCitas(
                appointments,
                "Citas del veterinario"
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al consultar las citas.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void listarPorFechaDesdeUI() {

    try {
        String fechaTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese la fecha:\nFormato: AAAA-MM-DD"
        );

        if (fechaTexto == null) {
            return;
        }

        LocalDate fecha = LocalDate.parse(fechaTexto);

        List<Appointment> appointments =
                appointmentService.listarPorFecha(fecha);

        mostrarCitas(
                appointments,
                "Citas del " + fecha
        );

    } catch (DateTimeParseException e) {

        JOptionPane.showMessageDialog(
                null,
                "La fecha no tiene un formato válido.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al consultar las citas.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void cancelarDesdeUI() {

    try {
        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la cita a cancelar:"
        );

        if (idTexto == null) {
            return;
        }

        Integer appointmentId = Integer.parseInt(idTexto);

        int confirmacion = JOptionPane.showConfirmDialog(
                null,
                "¿Está seguro de cancelar la cita con ID "
                        + appointmentId + "?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        appointmentService.cancelar(appointmentId);

        JOptionPane.showMessageDialog(
                null,
                "Cita cancelada correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (InvalidAppointmentStateException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Estado de cita inválido",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al cancelar la cita.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void cambiarEstadoDesdeUI() {

    try {
        String idTexto = JOptionPane.showInputDialog(
                null,
                "Ingrese el ID de la cita:"
        );

        if (idTexto == null) {
            return;
        }

        Integer appointmentId = Integer.parseInt(idTexto);

        EstadoCita[] estados = {
                EstadoCita.PROGRAMADA,
                EstadoCita.CONFIRMADA,
                EstadoCita.EN_ATENCION,
                EstadoCita.FINALIZADA,
                EstadoCita.CANCELADA
        };

        EstadoCita nuevoEstado = (EstadoCita) JOptionPane.showInputDialog(
                null,
                "Seleccione el nuevo estado:",
                "Cambiar estado",
                JOptionPane.QUESTION_MESSAGE,
                null,
                estados,
                estados[0]
        );

        if (nuevoEstado == null) {
            return;
        }

        appointmentService.cambiarEstado(
                appointmentId,
                nuevoEstado
        );

        JOptionPane.showMessageDialog(
                null,
                "Estado de la cita actualizado correctamente.",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
                null,
                "El ID debe ser un número.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (InvalidAppointmentStateException e) {

        JOptionPane.showMessageDialog(
                null,
                e.getMessage(),
                "Estado de cita inválido",
                JOptionPane.ERROR_MESSAGE
        );

    } catch (PersistenceException e) {

        JOptionPane.showMessageDialog(
                null,
                "Ocurrió un error al cambiar el estado.",
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

private void mostrarCitas(
        List<Appointment> appointments,
        String titulo) {

    if (appointments.isEmpty()) {

        JOptionPane.showMessageDialog(
                null,
                "No se encontraron citas.",
                titulo,
                JOptionPane.INFORMATION_MESSAGE
        );

        return;
    }

    StringBuilder mensaje = new StringBuilder();

    for (Appointment appointment : appointments) {

        mensaje.append("ID: ")
                .append(appointment.getId())
                .append("\n");

        mensaje.append("Fecha: ")
                .append(appointment.getFecha())
                .append("\n");

        mensaje.append("Hora: ")
                .append(appointment.getHora())
                .append("\n");

        mensaje.append("Mascota: ")
                .append(appointment.getMascota().getNombre())
                .append("\n");

        mensaje.append("Veterinario: ")
                .append(appointment.getVeterinario().getNombreCompleto())
                .append("\n");

        mensaje.append("Motivo: ")
                .append(appointment.getMotivo())
                .append("\n");

        mensaje.append("Estado: ")
                .append(appointment.getEstado())
                .append("\n");

        mensaje.append("-----------------------------\n");
    }

    JOptionPane.showMessageDialog(
            null,
            mensaje.toString(),
            titulo,
            JOptionPane.INFORMATION_MESSAGE
    );
}


}
