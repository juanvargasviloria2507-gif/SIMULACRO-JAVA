package com.vetcare.dao;

import com.vetcare.exception.PersistenceException;
import com.vetcare.model.Medicine;

import java.util.List;
import java.util.Optional;

public interface MedicineDao {

    Medicine guardar(Medicine medicine) throws PersistenceException;

    Optional<Medicine> buscarPorId(Integer id) throws PersistenceException;

    List<Medicine> listarTodos() throws PersistenceException;

    List<Medicine> listarConBajoInventario() throws PersistenceException;

    Medicine actualizar(Medicine medicine) throws PersistenceException;

    void desactivar(Integer id) throws PersistenceException;

    boolean existeCodigo(String codigo) throws PersistenceException;

    // Importante: este método normalmente se usa DENTRO de la transacción de finalizar atención,
    // recibiendo la misma Connection para que participe del commit/rollback.
    void descontarExistencias(java.sql.Connection connection, Integer medicineId, Integer cantidad) throws PersistenceException;
}
