package com.vetcare;

import com.vetcare.controller.*;
import com.vetcare.dao.*;
import com.vetcare.dao.impl.*;
import com.vetcare.model.Rol;
import com.vetcare.model.User;
import com.vetcare.service.*;
import com.vetcare.service.impl.*;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        /*
         * =========================================================
         * 1. CREACIÓN DE DAO
         * =========================================================
         */

        UserDao userDao = new UserDaoImpl();
        OwnerDao ownerDao = new OwnerDaoImpl();
        PetDao petDao = new PetDaoImpl();
        VeterinarianDao veterinarianDao = new VeterinarianDaoImpl();
        MedicineDao medicineDao = new MedicineDaoImpl();
        AppointmentDao appointmentDao = new AppointmentDaoImpl();
        MedicalRecordDao medicalRecordDao = new MedicalRecordDaoImpl();


        /*
         * =========================================================
         * 2. CREACIÓN DE SERVICES
         * =========================================================
         */

        AuthService authService =
                new AuthServiceImpl(userDao);

        OwnerService ownerService =
                new OwnerServiceImpl(ownerDao);

        PetService petService =
                new PetServiceImpl(petDao, ownerService);

        VeterinarianService veterinarianService =
                new VeterinarianServiceImpl(veterinarianDao);

        MedicineService medicineService =
                new MedicineServiceImpl(medicineDao);

        AppointmentService appointmentService =
                new AppointmentServiceImpl(
                        appointmentDao,
                        veterinarianService,
                        ownerService
                );

        MedicalRecordService medicalRecordService =
                new MedicalRecordServiceImpl(
                        medicalRecordDao,
                        appointmentDao,
                        medicineDao,
                        medicineService
                );

        UserService userService =
                new UserServiceImpl(userDao);


        /*
         * =========================================================
         * 3. CREACIÓN DE CONTROLLERS
         * =========================================================
         */

        LoginController loginController =
                new LoginController(authService);

        OwnerController ownerController =
                new OwnerController(ownerService);

        PetController petController =
                new PetController(
                        petService,
                        ownerService
                );

        VeterinarianController veterinarianController =
                new VeterinarianController(
                        veterinarianService
                );

        MedicineController medicineController =
                new MedicineController(
                        medicineService
                );

        AppointmentController appointmentController =
                new AppointmentController(
                        appointmentService
                );

        MedicalRecordController medicalRecordController =
                new MedicalRecordController(
                        medicalRecordService
                );

        UserController userController =
                new UserController(
                        userService
                );


        /*
         * =========================================================
         * 4. LOGIN
         * =========================================================
         */

        User usuarioAutenticado = loginController.iniciarSesion();

        if (usuarioAutenticado == null) {
            JOptionPane.showMessageDialog(
                    null,
                    "Aplicación finalizada.",
                    "VetCare",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }


        /*
         * =========================================================
         * 5. MENÚ PRINCIPAL
         * =========================================================
         */

        boolean salir = false;

        while (!salir) {

            Rol rol = usuarioAutenticado.getRol();

            String[] opciones;

            /*
             * -----------------------------------------------------
             * ADMIN
             * -----------------------------------------------------
             */

            if (rol == Rol.ADMIN) {

                opciones = new String[]{
                        "Propietarios",
                        "Mascotas",
                        "Veterinarios",
                        "Medicamentos",
                        "Citas",
                        "Historias clínicas",
                        "Usuarios",
                        "Cerrar sesión"
                };

            /*
             * -----------------------------------------------------
             * RECEPCIONISTA
             * -----------------------------------------------------
             */

            } else if (rol == Rol.RECEPCIONISTA) {

                opciones = new String[]{
                        "Propietarios",
                        "Mascotas",
                        "Citas",
                        "Cerrar sesión"
                };

            /*
             * -----------------------------------------------------
             * VETERINARIO
             * -----------------------------------------------------
             */

            } else if (rol == Rol.VETERINARIO) {

                opciones = new String[]{
                        "Citas",
                        "Historias clínicas",
                        "Cerrar sesión"
                };

            } else {

                JOptionPane.showMessageDialog(
                        null,
                        "El usuario no tiene un rol válido.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }


            /*
             * =====================================================
             * MOSTRAR MENÚ
             * =====================================================
             */

            int seleccion = JOptionPane.showOptionDialog(
                    null,
                    "Usuario: "
                            + usuarioAutenticado.getNombreUsuario()
                            + "\nRol: "
                            + rol
                            + "\n\nSeleccione una opción:",
                    "Menú principal - VetCare",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );


            /*
             * =====================================================
             * SI CIERRA LA VENTANA
             * =====================================================
             */

            if (seleccion == JOptionPane.CLOSED_OPTION) {
                salir = true;
                continue;
            }


            /*
             * =====================================================
             * MENÚ SEGÚN ROL
             * =====================================================
             */

            if (rol == Rol.ADMIN) {

                switch (seleccion) {

                    case 0:
                        ownerController.mostrarMenu();
                        break;

                    case 1:
                        petController.mostrarMenu();
                        break;

                    case 2:
                        veterinarianController.mostrarMenu();
                        break;

                    case 3:
                        medicineController.mostrarMenu();
                        break;

                    case 4:
                        appointmentController.mostrarMenu();
                        break;

                    case 5:
                        medicalRecordController.mostrarMenu();
                        break;

                    case 6:
                        userController.mostrarMenu();
                        break;

                    case 7:
                        salir = true;
                        break;
                }

            } else if (rol == Rol.RECEPCIONISTA) {

                switch (seleccion) {

                    case 0:
                        ownerController.mostrarMenu();
                        break;

                    case 1:
                        petController.mostrarMenu();
                        break;

                    case 2:
                        appointmentController.mostrarMenu();
                        break;

                    case 3:
                        salir = true;
                        break;
                }

            } else if (rol == Rol.VETERINARIO) {

                switch (seleccion) {

                    case 0:
                        appointmentController.mostrarMenu();
                        break;

                    case 1:
                        medicalRecordController.mostrarMenu();
                        break;

                    case 2:
                        salir = true;
                        break;
                }
            }
        }


        /*
         * =========================================================
         * 6. FINALIZAR APLICACIÓN
         * =========================================================
         */

        JOptionPane.showMessageDialog(
                null,
                "Sesión cerrada correctamente.\n"
                        + "Hasta luego, "
                        + usuarioAutenticado.getNombreUsuario()
                        + ".",
                "VetCare",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}

