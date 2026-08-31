package com.vetcare.service.impl;

import com.vetcare.dao.AppointmentDao;
import com.vetcare.exception.*;
import com.vetcare.model.Appointment;
import com.vetcare.model.EstadoCita;
import com.vetcare.service.AppointmentService;
import com.vetcare.service.OwnerService;
import com.vetcare.service.VeterinarianService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentDao appointmentDao;
    private final VeterinarianService veterinarianService;
    private final OwnerService ownerService;

    public AppointmentServiceImpl(AppointmentDao appointmentDao, VeterinarianService veterinarianService, OwnerService ownerService) {
        this.appointmentDao = appointmentDao;
        this.veterinarianService = veterinarianService;
        this.ownerService = ownerService;
    }

    @Override
    public Appointment programar(Appointment appointment)
            throws InactiveOwnerException, VeterinarianNotAvailableException, AppointmentConflictException, PersistenceException {

        veterinarianService.validarVeterinarioActivo(appointment.getVeterinario().getId());

        try {
            ownerService.validarPropietarioActivo(appointment.getMascota().getPropietario().getId());
        } catch (OwnerNotFoundException e) {
            throw new PersistenceException("El propietario de la mascota no existe", e);
        }

        if (appointment.getFecha().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede programar una cita en una fecha pasada");
        }

        boolean conflicto = appointmentDao.existeConflictoHorario(
                appointment.getVeterinario().getId(),
                appointment.getMascota().getId(),
                appointment.getFecha(),
                appointment.getHora());

        if (conflicto) {
            throw new AppointmentConflictException(
                "Ya existe una cita para ese veterinario o mascota en la fecha y hora seleccionada");
        }

        appointment.setEstado(EstadoCita.PROGRAMADA);
        appointment.setFechaCreacion(LocalDateTime.now());

        return appointmentDao.guardar(appointment);
    }

    @Override
    public List<Appointment> listarPorMascota(Integer petId) throws PersistenceException {
        return appointmentDao.listarPorMascota(petId);
    }

    @Override
    public List<Appointment> listarPorVeterinario(Integer veterinarianId) throws PersistenceException {
        return appointmentDao.listarPorVeterinario(veterinarianId);
    }

    @Override
    public List<Appointment> listarPorFecha(LocalDate fecha) throws PersistenceException {
        return appointmentDao.listarPorFecha(fecha);
    }

    @Override
    public void cancelar(Integer appointmentId) throws InvalidAppointmentStateException, PersistenceException {
        Appointment appointment = appointmentDao.buscarPorId(appointmentId)
                .orElseThrow(() -> new InvalidAppointmentStateException("No se encontró la cita con id " + appointmentId));

        if (appointment.getEstado() == EstadoCita.FINALIZADA) {
            throw new InvalidAppointmentStateException("No se puede cancelar una cita que ya fue finalizada");
        }

        appointmentDao.cambiarEstado(appointmentId, EstadoCita.CANCELADA);
    }

    @Override
    public void cambiarEstado(Integer appointmentId, EstadoCita nuevoEstado) throws InvalidAppointmentStateException, PersistenceException {
        Appointment appointment = appointmentDao.buscarPorId(appointmentId)
                .orElseThrow(() -> new InvalidAppointmentStateException("No se encontró la cita con id " + appointmentId));

        if (appointment.getEstado() == EstadoCita.FINALIZADA || appointment.getEstado() == EstadoCita.CANCELADA) {
            throw new InvalidAppointmentStateException(
                "No se puede cambiar el estado de una cita que ya está " + appointment.getEstado());
        }

        appointmentDao.cambiarEstado(appointmentId, nuevoEstado);
    }
}