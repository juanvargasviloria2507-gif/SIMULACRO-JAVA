package com.vetcare.controller;

import com.vetcare.exception.*;
import com.vetcare.model.Estado;
import com.vetcare.model.Owner;
import com.vetcare.model.Pet;
import com.vetcare.service.OwnerService;
import com.vetcare.service.PetService;

import javax.swing.*;
import java.time.LocalDate;
import java.util.List;

public class PetController {

    private final PetService petService;
    private final OwnerService ownerService;

    public PetController(PetService petService, OwnerService ownerService) {
        this.petService = petService;
        this.ownerService = ownerService;
    }

    public void mostrarMenu() {
        boolean salir = false;

        while (!salir) {
            String[] opciones = {
                "Registrar mascota",
                "Listar mascotas por propietario",
                "Actualizar mascota",
                "Desactivar mascota",
                "Volver"
            };

            int seleccion = JOptionPane.showOptionDialog(
                    null, "Gestión de Mascotas", "VetCare",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, opciones, opciones[0]);

            switch (seleccion) {
                case 0 -> registrarDesdeUI();
                case 1 -> listarPorPropietarioDesdeUI();
                case 2 -> actualizarDesdeUI();
                case 3 -> desactivarDesdeUI();
                default -> salir = true;
            }
        }
    }

    private void registrarDesdeUI() {
        try {
            String idPropietarioTexto = JOptionPane.showInputDialog("Id del propietario:");
            Integer idPropietario = Integer.parseInt(idPropietarioTexto);
            Owner propietario = ownerService.buscarPorId(idPropietario);

            String nombre = JOptionPane.showInputDialog("Nombre de la mascota:");
            String especie = JOptionPane.showInputDialog("Especie:");
            String raza = JOptionPane.showInputDialog("Raza:");
            String sexo = JOptionPane.showInputDialog("Sexo (Macho/Hembra):");
            String pesoTexto = JOptionPane.showInputDialog("Peso (kg):");
            Double peso = Double.parseDouble(pesoTexto);

            Pet pet = new Pet();
            pet.setNombre(nombre);
            pet.setEspecie(especie);
            pet.setRaza(raza);
            pet.setSexo(sexo);
            pet.setPeso(peso);
            pet.setPropietario(propietario);
            pet.setEstado(Estado.ACTIVO);
            pet.setFechaRegistro(LocalDate.now());

            petService.registrar(pet);
            JOptionPane.showMessageDialog(null, "Mascota registrada correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id o el peso ingresado no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (OwnerNotFoundException | InactiveOwnerException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al guardar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listarPorPropietarioDesdeUI() {
        try {
            String idPropietarioTexto = JOptionPane.showInputDialog("Id del propietario:");
            Integer idPropietario = Integer.parseInt(idPropietarioTexto);

            List<Pet> pets = petService.listarPorPropietario(idPropietario);

            if (pets.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Este propietario no tiene mascotas registradas.");
                return;
            }

            StringBuilder sb = new StringBuilder("Mascotas del propietario:\n\n");
            for (Pet pet : pets) {
                sb.append(pet.toString()).append("\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString());

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al consultar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id de la mascota a actualizar:");
            Integer id = Integer.parseInt(idTexto);

            Pet pet = petService.buscarPorId(id);

            String nombre = JOptionPane.showInputDialog("Nombre:", pet.getNombre());
            String raza = JOptionPane.showInputDialog("Raza:", pet.getRaza());
            String pesoTexto = JOptionPane.showInputDialog("Peso (kg):", pet.getPeso());

            pet.setNombre(nombre);
            pet.setRaza(raza);
            pet.setPeso(Double.parseDouble(pesoTexto));

            petService.actualizar(pet);
            JOptionPane.showMessageDialog(null, "Mascota actualizada correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id o el peso ingresado no es válido.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PetNotFoundException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al actualizar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void desactivarDesdeUI() {
        try {
            String idTexto = JOptionPane.showInputDialog("Id de la mascota a desactivar:");
            Integer id = Integer.parseInt(idTexto);

            petService.desactivar(id);
            JOptionPane.showMessageDialog(null, "Mascota desactivada correctamente.");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El id debe ser un número.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PetNotFoundException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (PersistenceException e) {
            JOptionPane.showMessageDialog(null, "Ocurrió un error al desactivar. Intenta nuevamente.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}