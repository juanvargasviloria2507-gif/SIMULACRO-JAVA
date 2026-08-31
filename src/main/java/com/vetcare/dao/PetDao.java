package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Pet;

import java.util.List;
import java.util.Optional;

public interface PetDao {

    Pet guardar(Pet pet) throws PersistenceException;

    Optional<Pet> buscarPorId(Integer id) throws PersistenceException;

    List<Pet> listarPorPropietario(Integer ownerId) throws PersistenceException;

    List<Pet> buscarPorNombre(String nombre) throws PersistenceException;

    List<Pet> listarTodos() throws PersistenceException;

    Pet actualizar(Pet pet) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;
}
