package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Appointment;
import com.vetcare.model.EstadoCita;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentDao {

    Appointment guardar(Appointment appointment) throws PersistenceException;

    Optional<Appointment> buscarPorId(Integer id) throws PersistenceException;

    List<Appointment> listarPorMascota(Integer petId) throws PersistenceException;

    List<Appointment> listarPorVeterinario(Integer veterinarianId) throws PersistenceException;

    List<Appointment> listarPorFecha(LocalDate fecha) throws PersistenceException;

    Appointment actualizar(Appointment appointment) throws PersistenceException;

    void cambiarEstado(Integer id, EstadoCita nuevoEstado) throws PersistenceException;
    
    void cambiarEstado(java.sql.Connection connection, Integer id, EstadoCita nuevoEstado) throws PersistenceException;
    // Útil para validar el conflicto de horario antes de guardar
    boolean existeConflictoHorario(Integer veterinarianId, Integer petId, LocalDate fecha, java.time.LocalTime hora) throws PersistenceException;
}
