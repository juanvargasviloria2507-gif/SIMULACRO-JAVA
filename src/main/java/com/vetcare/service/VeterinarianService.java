package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.Veterinarian;

import java.util.List;

public interface VeterinarianService {

    Veterinarian registrar(Veterinarian veterinarian) throws DuplicateVeterinarianLicenseException, PersistenceException;

    Veterinarian buscarPorId(Integer id) throws PersistenceException;

    List<Veterinarian> listarTodos() throws PersistenceException;

    List<Veterinarian> buscarPorEspecialidad(String especialidad) throws PersistenceException;

    Veterinarian actualizar(Veterinarian veterinarian) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;

    void validarVeterinarioActivo(Integer veterinarianId) throws VeterinarianNotAvailableException, PersistenceException;
}
