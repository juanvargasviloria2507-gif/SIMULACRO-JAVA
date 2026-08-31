package com.vetcare.service;

import com.vetcare.exception.*;
import com.vetcare.model.Medicine;

import java.util.List;

public interface MedicineService {

    Medicine registrar(Medicine medicine) throws PersistenceException;

    Medicine buscarPorId(Integer id) throws MedicineNotFoundException, PersistenceException;

    List<Medicine> listarTodos() throws PersistenceException;

    List<Medicine> listarConBajoInventario() throws PersistenceException;

    Medicine actualizar(Medicine medicine) throws MedicineNotFoundException, PersistenceException;

    void desactivar(Integer id) throws MedicineNotFoundException, PersistenceException;

    // Valida existencia, estado activo y stock suficiente antes de usar el medicamento en una atención
    void validarDisponibilidad(Integer medicineId, Integer cantidadRequerida)
            throws MedicineNotFoundException, InsufficientStockException, PersistenceException;
}
