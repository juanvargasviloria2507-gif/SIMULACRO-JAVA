package com.vetcare.service.impl;

import com.vetcare.dao.MedicineDao;
import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Medicine;
import com.vetcare.service.MedicineService;

import java.time.LocalDate;
import java.util.List;

public class MedicineServiceImpl implements MedicineService {

    private final MedicineDao medicineDao;

    public MedicineServiceImpl(MedicineDao medicineDao) {
        this.medicineDao = medicineDao;
    }

    @Override
    public Medicine registrar(Medicine medicine) throws PersistenceException {
        if (medicineDao.existeCodigo(medicine.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un medicamento registrado con el código " + medicine.getCodigo());
        }

        if (medicine.getNombre() == null || medicine.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del medicamento es obligatorio");
        }
        if (medicine.getPrecioUnitario() == null || medicine.getPrecioUnitario() <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser mayor a cero");
        }
        if (medicine.getCantidadDisponible() == null || medicine.getCantidadDisponible() < 0) {
            throw new IllegalArgumentException("La cantidad disponible no puede ser negativa");
        }

        if (medicine.getEstado() == null) {
            medicine.setEstado(Estado.ACTIVO);
        }
        if (medicine.getFechaRegistro() == null) {
            medicine.setFechaRegistro(LocalDate.now());
        }

        return medicineDao.guardar(medicine);
    }

    @Override
    public Medicine buscarPorId(Integer id) throws MedicineNotFoundException, PersistenceException {
        return medicineDao.buscarPorId(id)
                .orElseThrow(() -> new MedicineNotFoundException("No se encontró el medicamento con id " + id));
    }

    @Override
    public List<Medicine> listarTodos() throws PersistenceException {
        return medicineDao.listarTodos();
    }

    @Override
    public List<Medicine> listarConBajoInventario() throws PersistenceException {
        return medicineDao.listarConBajoInventario();
    }

    @Override
    public Medicine actualizar(Medicine medicine) throws MedicineNotFoundException, PersistenceException {
        buscarPorId(medicine.getId());
        return medicineDao.actualizar(medicine);
    }

    @Override
    public void desactivar(Integer id) throws MedicineNotFoundException, PersistenceException {
        buscarPorId(id);
        medicineDao.desactivar(id);
    }

    @Override
    public void validarDisponibilidad(Integer medicineId, Integer cantidadRequerida)
            throws MedicineNotFoundException, InsufficientStockException, PersistenceException {

        Medicine medicine = buscarPorId(medicineId);

        if (medicine.getEstado() != Estado.ACTIVO) {
            throw new MedicineNotFoundException("El medicamento " + medicine.getNombre() + " está inactivo");
        }

        if (medicine.getCantidadDisponible() < cantidadRequerida) {
            throw new InsufficientStockException(
                "Stock insuficiente de " + medicine.getNombre() + ": disponible " +
                medicine.getCantidadDisponible() + ", requerido " + cantidadRequerida);
        }
    }
}