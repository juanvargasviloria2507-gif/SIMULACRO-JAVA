package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.Appointment;
import com.vetcare.model.EstadoCita;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {

    // Debe validar: mascota activa, propietario activo, veterinario activo,
    // fecha no en el pasado, y ausencia de conflicto de horario (AppointmentConflictException)
    Appointment programar(Appointment appointment)
            throws InactiveOwnerException, VeterinarianNotAvailableException, AppointmentConflictException, PersistenceException;

    List<Appointment> listarPorMascota(Integer petId) throws PersistenceException;

    List<Appointment> listarPorVeterinario(Integer veterinarianId) throws PersistenceException;

    List<Appointment> listarPorFecha(LocalDate fecha) throws PersistenceException;

    void cancelar(Integer appointmentId) throws InvalidAppointmentStateException, PersistenceException;

    // Ej: PROGRAMADA -> CONFIRMADA -> EN_ATENCION -> FINALIZADA
    void cambiarEstado(Integer appointmentId, EstadoCita nuevoEstado) throws InvalidAppointmentStateException, PersistenceException;
}
