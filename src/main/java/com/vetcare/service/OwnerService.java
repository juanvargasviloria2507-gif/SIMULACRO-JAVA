package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.Owner;

import java.util.List;

public interface OwnerService {

    Owner registrar(Owner owner) throws DuplicateOwnerDocumentException, PersistenceException;

    Owner buscarPorId(Integer id) throws OwnerNotFoundException, PersistenceException;

    List<Owner> listarTodos() throws PersistenceException;

    Owner actualizar(Owner owner) throws OwnerNotFoundException, PersistenceException;

    void desactivar(Integer id) throws OwnerNotFoundException, PersistenceException;

    // Lanza InactiveOwnerException si el propietario no está activo (regla de negocio para registrar mascotas/citas)
    void validarPropietarioActivo(Integer ownerId) throws OwnerNotFoundException, InactiveOwnerException, PersistenceException;
}
