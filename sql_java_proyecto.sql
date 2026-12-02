-- Creación de usuario
CREATE DATABASE IF NOT EXISTS fotolumen
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'examen_java'@'localhost'
  IDENTIFIED BY 'duoc2026';

GRANT SELECT, INSERT, UPDATE, DELETE
      ON fotolumen.*
          TO 'examen_java'@'localhost';

SHOW GRANTS FOR 'examen_java'@'localhost';


CREATE DATABASE IF NOT EXISTS fotolumen;
USE fotolumen;

-- Tabla de Clientes. igual que Cliente.java
CREATE TABLE cliente (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

-- Tabla de Reservas o Solicitudes. igual que ReservaFoto, Retrato y Producto
CREATE TABLE reserva_foto (
    codigo VARCHAR(20) PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL, -- 'Retrato' o 'Producto'
    descripcion VARCHAR(255) NOT NULL,
    cant_sesiones INT NOT NULL,
    estado VARCHAR(20) NOT NULL, -- 'Pendiente', 'En proceso', 'Finalizada'
    cliente_codigo VARCHAR(20) NOT NULL,
    -- Datos propios de Retrato
    locacion VARCHAR(50),
    cant_personas INT,
    -- Datos propios de Producto
    cant_productos INT,
    requiere_edicion BOOLEAN,
    FOREIGN KEY (cliente_codigo) REFERENCES cliente(codigo)
);

-- Datos de prueba inicial
INSERT INTO cliente (codigo, nombre, correo) VALUES
('ENT-0001', 'Camila Soto', 'camila.soto@email.cl'),
('ENT-0002', 'Miles Morales', 'Miles.morales@email.cl');

INSERT INTO reserva_foto (codigo, tipo, descripcion, cant_sesiones, estado, cliente_codigo, locacion, cant_personas, cant_productos, requiere_edicion) VALUES
('FOT-0001', 'Retrato', 'Sesión familiar en parque', 2, 'Pendiente', 'ENT-0001', 'Exterior', 4, NULL, NULL),
('FOT-0002', 'Producto', 'Catálogo zapatillas deportivas', 1, 'En proceso', 'ENT-0002', NULL, NULL, 15, TRUE);