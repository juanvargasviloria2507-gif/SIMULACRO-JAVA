# VetCare

Sistema de gestión para clínicas veterinarias desarrollado en Java, orientado a la administración de pacientes, usuarios, citas, medicamentos e historias clínicas.

## Visión general

VetCare es una aplicación de escritorio diseñada para facilitar la operación diaria de una clínica veterinaria, integrando procesos clave de atención, administración y control de inventario en una sola solución. La aplicación permite gestionar propietarios, mascotas, veterinarios, citas médicas, tratamientos y usuarios con diferentes niveles de acceso según su rol.

La solución sigue una arquitectura por capas, facilitando la separación entre lógica de negocio, acceso a datos y presentación gráfica.

## Tecnologías

- Java 17
- Maven
- JDBC
- MySQL
- Swing
- Patrón de arquitectura por capas

## Roles del sistema

El sistema contempla tres perfiles principales:

- ADMIN
- RECEPCIONISTA
- VETERINARIO

Cada perfil tiene acceso a un conjunto específico de funciones dentro del menú principal de la aplicación.

## Funcionalidades principales

### Gestión de clientes y mascotas
- Registro de propietarios
- Control de información personal y estado del cliente
- Asociación de mascotas con sus propietarios
- Gestión del estado de cada mascota

### Gestión de veterinarios
- Registro de veterinarios
- Validación de documentos y tarjeta profesional
- Administración de especialidad, contacto y disponibilidad
- Control de estado activo/inactivo

### Administración de medicamentos
- Registro de medicamentos
- Control de stock disponible y cantidad mínima
- Validación de inventario para procesos de atención
- Manejo de precios y estados del producto

### Gestión de citas
- Programación de citas por mascota y veterinario
- Validación de disponibilidad horaria
- Evaluación de conflictos de agenda
- Cambios de estado de la cita y cancelaciones

### Historias clínicas
- Inicio y seguimiento de atención médica
- Registro de síntomas, diagnóstico y tratamiento
- Asociación con medicamentos utilizados
- Cierre de atención con validación transaccional

### Seguridad y autenticación
- Inicio de sesión por usuario
- Validación de credenciales
- Menú dinámico según el rol autenticado

## Arquitectura del proyecto

```text
vetcare/
├── database/
│   └── script_creacion_bd.sql
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── vetcare/
│                   ├── config/
│                   ├── controller/
│                   ├── dao/
│                   ├── exception/
│                   ├── model/
│                   ├── service/
│                   └── Main.java
├── pom.xml
├── README.md
└── target/
```

### Capas principales

- `model`: entidades del dominio y enums
- `dao`: acceso a datos y consultas SQL
- `service`: lógica de negocio y validaciones
- `controller`: coordinación de la interacción con la interfaz
- `config`: configuración de la base de datos
- `exception`: excepciones personalizadas para validación de negocio

## Modelo de datos

La base de datos contiene las entidades principales:

- `owners`
- `pets`
- `veterinarians`
- `appointments`
- `medicines`
- `medical_records`
- `medical_record_medicines`
- `users`

El script de creación de la base de datos se encuentra en:

- `database/script_creacion_bd.sql`

## Requisitos previos

Antes de ejecutar la aplicación, asegúrate de tener instalado:

- Java 17 o superior
- Maven
- MySQL Server
- Un IDE compatible con proyectos Maven, como NetBeans, IntelliJ IDEA o Eclipse

## Configuración

### 1. Crear la base de datos

Ejecuta el script SQL incluido en la carpeta `database`:

```bash
mysql -u root -p < database/script_creacion_bd.sql
```

### 2. Ajustar conexión a la base de datos

La configuración de conexión se encuentra en:

- `src/main/java/com/vetcare/config/DatabaseConnection.java`

Ejemplo de configuración por defecto:

```java
private static final String URL = "jdbc:mysql://localhost:3306/vetcare_db";
private static final String USER = "root";
private static final String PASSWORD = "tu_password";
```

> Si se desea utilizar PostgreSQL, es necesario cambiar el driver en `pom.xml` y ajustar la URL, usuario y contraseña.

### 3. Crear usuario administrador inicial

Para poder iniciar sesión, debe existir al menos un usuario con rol `ADMIN` en la tabla `users`.

```sql
INSERT INTO users (nombre_usuario, contrasena, rol, estado)
VALUES ('admin', 'admin123', 'ADMIN', 'ACTIVO');
```

## Ejecución

### Usando Maven

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass=com.vetcare.Main
```

### Desde el IDE

Importa la carpeta del proyecto como proyecto Maven y ejecuta la clase `com.vetcare.Main`.

## Estado del proyecto

El proyecto cuenta con la base estructural del sistema implementada, incluyendo entidades, capas de acceso a datos, validaciones, servicios, excepciones y flujo principal de la aplicación. Algunas funcionalidades específicas pueden requerir finalización adicional según los requisitos del caso de uso o del curso.

## Licencia

Este proyecto no define una licencia específica en el repositorio en este momento y se utiliza principalmente como material académico y de desarrollo.

## Autor y propósito

VetCare está pensado como una solución práctica para la gestión operativa de una clínica veterinaria, con enfoque en organización, trazabilidad y control del flujo médico-administrativo dentro del negocio.
