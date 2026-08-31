package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Veterinarian;

import java.util.List;
import java.util.Optional;

public interface VeterinarianDao {

    Veterinarian guardar(Veterinarian veterinarian) throws PersistenceException;

    Optional<Veterinarian> buscarPorId(Integer id) throws PersistenceException;

    List<Veterinarian> listarTodos() throws PersistenceException;

    List<Veterinarian> buscarPorEspecialidad(String especialidad) throws PersistenceException;

    Veterinarian actualizar(Veterinarian veterinarian) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;

    boolean existeDocumento(String numeroDocumento) throws PersistenceException;

    boolean existeTarjetaProfesional(String tarjetaProfesional) throws PersistenceException;
}
