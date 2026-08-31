package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Owner;

import java.util.List;
import java.util.Optional;

public interface OwnerDao {

    Owner guardar(Owner owner) throws PersistenceException;

    Optional<Owner> buscarPorId(Integer id) throws PersistenceException;

    Optional<Owner> buscarPorNumeroIdentificacion(String numeroIdentificacion) throws PersistenceException;

    List<Owner> listarTodos() throws PersistenceException;

    Owner actualizar(Owner owner) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;

    boolean existeCorreo(String correo) throws PersistenceException;
}
