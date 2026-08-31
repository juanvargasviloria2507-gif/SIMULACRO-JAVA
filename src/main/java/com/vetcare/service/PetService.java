package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.Pet;

import java.util.List;

public interface PetService {

    Pet registrar(Pet pet) throws InactiveOwnerException, OwnerNotFoundException, PersistenceException;

    Pet buscarPorId(Integer id) throws PetNotFoundException, PersistenceException;

    List<Pet> listarPorPropietario(Integer ownerId) throws PersistenceException;

    List<Pet> listarHistorialMedico(Integer petId) throws PersistenceException; // delega a MedicalRecordService

    Pet actualizar(Pet pet) throws PetNotFoundException, PersistenceException;

    void desactivar(Integer id) throws PetNotFoundException, PersistenceException;
}
