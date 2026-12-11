# AutoDrive — Sistema de Gestión de Automotora

Aplicación de escritorio desarrollada en **Java 17+**, **JavaFX** y **MySQL** bajo arquitectura en capas (**Model – DAO – Repository – Controller – View**) para la gestión integral de clientes y vehículos nuevos y usados.

## Integrantes del Equipo
* **Rodrigo Muñoz** (`rodmunozn`)
* **Ian Vargas** (`iavargasn-wq`)

## Estructura del Proyecto
* `docs/script_autodrive.sql`: Script DDL y DML en Tercera Forma Normal (3FN) con datos de prueba para `autodrive_db`.
* `bbdd/`: Clase `ConexionBD` con conexión JDBC centralizada a MySQL.
* `model/`: Jerarquía POO (`Vehiculo`, `VehiculoNuevo`, `VehiculoUsado`, `Cliente`) e interfaz `Inspeccionable`.
* `exception/`: Excepciones personalizadas (`ValidacionException`, `ReglaNegocioException`, `PersistenciaException`).
* `dao/` y `repository/`: Persistencia SQL parametrizada (`PreparedStatement`) y reglas de negocio (límite máximo de 3 vehículos por cliente).
* `controller/` y `resources/`: Vistas FXML, hoja de estilos CSS diferenciada por estado y controladores JavaFX con búsqueda dinámica.

## Requisitos y Ejecución
1. **Base de datos:** Ejecutar `docs/script_autodrive.sql` en MySQL Workbench o XAMPP/MariaDB para crear la base `autodrive_db`.
2. **Credenciales:** Verificar usuario y contraseña en `src/main/java/com/example/autodriveautomotora/bbdd/ConexionBD.java` (`root` / sin contraseña por defecto).
3. **Arranque:** Abrir el proyecto Maven en IntelliJ IDEA, cargar las dependencias de `pom.xml` y ejecutar el método `main` de `com.example.autodriveautomotora.Launcher`.