package com.vetcare.service.impl;

import com.vetcare.dao.PetDao;
import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Pet;
import com.vetcare.service.OwnerService;
import com.vetcare.service.PetService;

import java.time.LocalDate;
import java.util.List;

public class PetServiceImpl implements PetService {

    private final PetDao petDao;
    private final OwnerService ownerService;

    public PetServiceImpl(PetDao petDao, OwnerService ownerService) {
        this.petDao = petDao;
        this.ownerService = ownerService;
    }

    @Override
    public Pet registrar(Pet pet) throws InactiveOwnerException, OwnerNotFoundException, PersistenceException {
        ownerService.validarPropietarioActivo(pet.getPropietario().getId());

        if (pet.getNombre() == null || pet.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre de la mascota es obligatorio");
        }
        if (pet.getFechaNacimiento() != null && pet.getFechaNacimiento().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura");
        }
        if (pet.getPeso() != null && pet.getPeso() <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor a cero");
        }

        if (pet.getEstado() == null) {
            pet.setEstado(Estado.ACTIVO);
        }
        if (pet.getFechaRegistro() == null) {
            pet.setFechaRegistro(LocalDate.now());
        }

        return petDao.guardar(pet);
    }

    @Override
    public Pet buscarPorId(Integer id) throws PetNotFoundException, PersistenceException {
        return petDao.buscarPorId(id)
                .orElseThrow(() -> new PetNotFoundException("No se encontró la mascota con id " + id));
    }

    @Override
    public List<Pet> listarPorPropietario(Integer ownerId) throws PersistenceException {
        return petDao.listarPorPropietario(ownerId);
    }

    @Override
    public List<Pet> listarHistorialMedico(Integer petId) throws PersistenceException {
        // NOTA: delega a MedicalRecordService.consultarHistorialMedico(petId).
        // Cuando construyamos MedicalRecordServiceImpl, inyéctalo aquí en el constructor
        // y reemplaza esta línea por la llamada real.
        throw new UnsupportedOperationException("Pendiente: conectar con MedicalRecordService cuando esté listo");
    }

    @Override
    public Pet actualizar(Pet pet) throws PetNotFoundException, PersistenceException {
        buscarPorId(pet.getId());
        return petDao.actualizar(pet);
    }

    @Override
    public void desactivar(Integer id) throws PetNotFoundException, PersistenceException {
        buscarPorId(id);
        petDao.desactivar(id);
    }
}