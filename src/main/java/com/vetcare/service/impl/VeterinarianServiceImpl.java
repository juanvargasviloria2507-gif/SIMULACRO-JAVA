package com.vetcare.service.impl;

import com.vetcare.dao.VeterinarianDao;
import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Veterinarian;
import com.vetcare.service.VeterinarianService;

import java.util.List;

public class VeterinarianServiceImpl implements VeterinarianService {

    private final VeterinarianDao veterinarianDao;

    public VeterinarianServiceImpl(VeterinarianDao veterinarianDao) {
        this.veterinarianDao = veterinarianDao;
    }

    @Override
    public Veterinarian registrar(Veterinarian veterinarian) throws DuplicateVeterinarianLicenseException, PersistenceException {
        if (veterinarianDao.existeDocumento(veterinarian.getNumeroDocumento())) {
            throw new DuplicateVeterinarianLicenseException(
                "Ya existe un veterinario registrado con el documento " + veterinarian.getNumeroDocumento());
        }

        if (veterinarianDao.existeTarjetaProfesional(veterinarian.getTarjetaProfesional())) {
            throw new DuplicateVeterinarianLicenseException(
                "Ya existe un veterinario registrado con la tarjeta profesional " + veterinarian.getTarjetaProfesional());
        }

        if (veterinarian.getNombreCompleto() == null || veterinarian.getNombreCompleto().isBlank()) {
            throw new IllegalArgumentException("El nombre del veterinario es obligatorio");
        }

        if (veterinarian.getEstado() == null) {
            veterinarian.setEstado(Estado.ACTIVO);
        }

        return veterinarianDao.guardar(veterinarian);
    }

    @Override
    public Veterinarian buscarPorId(Integer id) throws PersistenceException {
        return veterinarianDao.buscarPorId(id).orElse(null);
    }

    @Override
    public List<Veterinarian> listarTodos() throws PersistenceException {
        return veterinarianDao.listarTodos();
    }

    @Override
    public List<Veterinarian> buscarPorEspecialidad(String especialidad) throws PersistenceException {
        return veterinarianDao.buscarPorEspecialidad(especialidad);
    }

    @Override
    public Veterinarian actualizar(Veterinarian veterinarian) throws PersistenceException {
        return veterinarianDao.actualizar(veterinarian);
    }

    @Override
    public void desactivar(Integer id) throws PersistenceException {
        veterinarianDao.desactivar(id);
    }

    @Override
    public void validarVeterinarioActivo(Integer veterinarianId) throws VeterinarianNotAvailableException, PersistenceException {
        Veterinarian veterinarian = veterinarianDao.buscarPorId(veterinarianId)
                .orElseThrow(() -> new VeterinarianNotAvailableException(
                    "No se encontró el veterinario con id " + veterinarianId));

        if (veterinarian.getEstado() != Estado.ACTIVO) {
            throw new VeterinarianNotAvailableException(
                "El veterinario " + veterinarian.getNombreCompleto() + " no está disponible actualmente");
        }
    }
}