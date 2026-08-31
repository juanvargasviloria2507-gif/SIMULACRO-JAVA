-- Script inicial de base de datos para VetCare
-- Ajusta tipos de datos según MySQL o PostgreSQL (este script usa sintaxis MySQL)

CREATE DATABASE IF NOT EXISTS vetcare_db;
USE vetcare_db;

CREATE TABLE owners (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tipo_identificacion VARCHAR(20) NOT NULL,
    numero_identificacion VARCHAR(30) NOT NULL UNIQUE,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    correo VARCHAR(150) UNIQUE,
    direccion VARCHAR(200),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATE NOT NULL
);

CREATE TABLE pets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(50),
    sexo VARCHAR(10),
    fecha_nacimiento DATE,
    peso DOUBLE,
    owner_id INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATE NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES owners(id)
);

CREATE TABLE veterinarians (
    id INT AUTO_INCREMENT PRIMARY KEY,
    numero_documento VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    tarjeta_profesional VARCHAR(30) NOT NULL UNIQUE,
    especialidad VARCHAR(50),
    telefono VARCHAR(30),
    correo VARCHAR(150) UNIQUE,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
);

CREATE TABLE appointments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pet_id INT NOT NULL,
    veterinarian_id INT NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    motivo VARCHAR(200),
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADA',
    fecha_creacion DATETIME NOT NULL,
    FOREIGN KEY (pet_id) REFERENCES pets(id),
    FOREIGN KEY (veterinarian_id) REFERENCES veterinarians(id)
);

CREATE TABLE medicines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    presentacion VARCHAR(100) NOT NULL,
    laboratorio VARCHAR(100),
    cantidad_disponible INT NOT NULL DEFAULT 0,
    cantidad_minima INT NOT NULL DEFAULT 0,
    precio_unitario DOUBLE NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_registro DATE NOT NULL
);

CREATE TABLE medical_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id INT NOT NULL UNIQUE,
    pet_id INT NOT NULL,
    veterinarian_id INT NOT NULL,
    sintomas VARCHAR(500),
    diagnostico VARCHAR(500),
    tratamiento VARCHAR(500),
    observaciones VARCHAR(500),
    fecha_atencion DATETIME,
    estado VARCHAR(20) NOT NULL DEFAULT 'EN_ATENCION',
    FOREIGN KEY (appointment_id) REFERENCES appointments(id),
    FOREIGN KEY (pet_id) REFERENCES pets(id),
    FOREIGN KEY (veterinarian_id) REFERENCES veterinarians(id)
);

CREATE TABLE medical_record_medicines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    medical_record_id INT NOT NULL,
    medicine_id INT NOT NULL,
    cantidad_utilizada INT NOT NULL,
    FOREIGN KEY (medical_record_id) REFERENCES medical_records(id),
    FOREIGN KEY (medicine_id) REFERENCES medicines(id)
);

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
);

-- TODO: crea al menos un usuario ADMIN inicial para poder entrar al sistema, por ejemplo:
-- INSERT INTO users (nombre_usuario, contrasena, rol, estado) VALUES ('admin', 'admin123', 'ADMIN', 'ACTIVO');
