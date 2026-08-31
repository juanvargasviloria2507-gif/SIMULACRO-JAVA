package com.vetcare.service.impl;

import com.vetcare.dao.OwnerDao;
import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Owner;
import com.vetcare.service.OwnerService;

import java.time.LocalDate;
import java.util.List;

public class OwnerServiceImpl implements OwnerService {

    private final OwnerDao ownerDao;

    public OwnerServiceImpl(OwnerDao ownerDao) {
        this.ownerDao = ownerDao;
    }

    @Override
    public Owner registrar(Owner owner) throws DuplicateOwnerDocumentException, PersistenceException {
        if (ownerDao.buscarPorNumeroIdentificacion(owner.getNumeroIdentificacion()).isPresent()) {
            throw new DuplicateOwnerDocumentException(
                "Ya existe un propietario registrado con la identificación " + owner.getNumeroIdentificacion());
        }

        if (owner.getCorreo() != null && !owner.getCorreo().isBlank() && ownerDao.existeCorreo(owner.getCorreo())) {
            throw new DuplicateOwnerDocumentException(
                "Ya existe un propietario registrado con el correo " + owner.getCorreo());
        }

        if (owner.getNombreCompleto() == null || owner.getNombreCompleto().isBlank()) {
            throw new IllegalArgumentException("El nombre del propietario es obligatorio");
        }
        if (owner.getTelefono() == null || owner.getTelefono().isBlank()) {
            throw new IllegalArgumentException("El teléfono del propietario es obligatorio");
        }

        if (owner.getEstado() == null) {
            owner.setEstado(Estado.ACTIVO);
        }
        if (owner.getFechaRegistro() == null) {
            owner.setFechaRegistro(LocalDate.now());
        }

        return ownerDao.guardar(owner);
    }

    @Override
    public Owner buscarPorId(Integer id) throws OwnerNotFoundException, PersistenceException {
        return ownerDao.buscarPorId(id)
                .orElseThrow(() -> new OwnerNotFoundException("No se encontró el propietario con id " + id));
    }

    @Override
    public List<Owner> listarTodos() throws PersistenceException {
        return ownerDao.listarTodos();
    }

    @Override
    public Owner actualizar(Owner owner) throws OwnerNotFoundException, PersistenceException {
        buscarPorId(owner.getId());
        return ownerDao.actualizar(owner);
    }

    @Override
    public void desactivar(Integer id) throws OwnerNotFoundException, PersistenceException {
        buscarPorId(id);
        ownerDao.desactivar(id);
    }

    @Override
    public void validarPropietarioActivo(Integer ownerId) throws OwnerNotFoundException, InactiveOwnerException, PersistenceException {
        Owner owner = buscarPorId(ownerId);
        if (owner.getEstado() != Estado.ACTIVO) {
            throw new InactiveOwnerException(
                "El propietario " + owner.getNombreCompleto() + " está inactivo y no puede realizar esta operación");
        }
    }
}