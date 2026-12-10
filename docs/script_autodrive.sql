CREATE DATABASE IF NOT EXISTS autodrive_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE autodrive_db;

CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(12) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS vehiculo (
    patente VARCHAR(6) PRIMARY KEY,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    precio_base DECIMAL(12, 2) NOT NULL,
    estado ENUM('Ingresado', 'Reservado', 'Vendido') NOT NULL,
    tipo_vehiculo ENUM('Nuevo', 'Usado') NOT NULL,
    cliente_rut VARCHAR(12) NOT NULL,
    -- Atributos específicos VehiculoNuevo
    meses_garantia INT NULL,
    bono_marca DECIMAL(12, 2) NULL,
    pre_entrega_aprobada BOOLEAN NULL,
    -- Atributos específicos VehiculoUsado
    kilometraje INT NULL,
    revision_tecnica_al_dia BOOLEAN NULL,
    sin_siniestros_graves BOOLEAN NULL,
    CONSTRAINT fk_vehiculo_cliente FOREIGN KEY (cliente_rut)
        REFERENCES cliente(rut)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Datos ficticios iniciales de prueba
INSERT INTO cliente (rut, nombre, telefono, correo) VALUES
('12345678-9', 'Camila Soto Rojas', '+56987654321', 'camila.soto@ejemplo.cl'),
('98765432-1', 'Matías Herrera Díaz', '+56912345678', 'matias.herrera@ejemplo.cl');

INSERT INTO vehiculo (patente, marca, modelo, anio, precio_base, estado, tipo_vehiculo, cliente_rut,
                      meses_garantia, bono_marca, pre_entrega_aprobada, kilometraje, revision_tecnica_al_dia, sin_siniestros_graves)
VALUES
('BCDF12', 'Toyota', 'Corolla Cross', 2026, 21990000, 'Ingresado', 'Nuevo', '12345678-9', 36, 1000000, TRUE, NULL, NULL, NULL),
('GHJK34', 'Mazda', 'CX-5', 2022, 16500000, 'Reservado', 'Usado', '12345678-9', NULL, NULL, NULL, 48500, TRUE, TRUE),
('LMNP56', 'Hyundai', 'Tucson', 2020, 13800000, 'Vendido', 'Usado', '98765432-1', NULL, NULL, NULL, 82000, TRUE, TRUE);
