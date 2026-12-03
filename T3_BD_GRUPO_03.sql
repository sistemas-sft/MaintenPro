-- =====================================================================
-- MaintenPro - Script de instalación para evaluación (Grupo 03, 2026-2)
-- Requiere MySQL 8.0 o compatible.
-- No elimina tablas ni modifica registros existentes: puede ejecutarse
-- varias veces. Si ya existe una tabla con otra estructura, no la altera.
--
-- Importación (desde la carpeta que contiene este archivo):
--   cmd /c "mysql --default-character-set=utf8mb4 -u root -p < T3_BD_GRUPO_03.sql"
-- =====================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS gestion_mantenimiento
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gestion_mantenimiento;

-- Usuarios del sistema. La contraseña se guarda solo como hash BCrypt.
CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password VARCHAR(255) NOT NULL,
  rol VARCHAR(30) NOT NULL DEFAULT 'USER',
  PRIMARY KEY (id),
  CONSTRAINT uk_usuarios_email UNIQUE (email),
  CONSTRAINT ck_usuarios_rol CHECK (rol IN ('USER', 'ADMIN'))
) ENGINE=InnoDB;

-- Mantenimientos. El modelo actual no define una relación con usuarios.
CREATE TABLE IF NOT EXISTS mantenimientos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  equipo VARCHAR(255) NOT NULL,
  tipo_mantenimiento VARCHAR(255) NOT NULL,
  descripcion VARCHAR(1000) NOT NULL,
  fecha DATE NOT NULL,
  responsable VARCHAR(255) NOT NULL,
  estado VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT ck_mantenimientos_tipo
    CHECK (tipo_mantenimiento IN ('Preventivo', 'Correctivo', 'Predictivo')),
  CONSTRAINT ck_mantenimientos_estado
    CHECK (estado IN ('Pendiente', 'En proceso', 'Completado'))
) ENGINE=InnoDB;

-- Datos ficticios de ejemplo (códigos DEMO), suficientes para probar la paginación.

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-001', 'Preventivo', 'Inspección general de demostración', '2026-11-02', 'Equipo MaintenPro', 'Pendiente' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-001');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-002', 'Correctivo', 'Revisión de componente de demostración', '2026-11-04', 'Equipo MaintenPro', 'En proceso' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-002');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-003', 'Predictivo', 'Lectura de vibración de demostración', '2026-11-06', 'Equipo MaintenPro', 'Completado' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-003');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-004', 'Preventivo', 'Lubricación programada de rodamientos', '2026-11-09', 'Equipo MaintenPro', 'Completado' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-004');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-005', 'Correctivo', 'Reemplazo de correa de transmisión', '2026-11-11', 'Equipo MaintenPro', 'Pendiente' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-005');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-006', 'Predictivo', 'Análisis termográfico de tablero eléctrico', '2026-11-13', 'Equipo MaintenPro', 'En proceso' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-006');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-007', 'Preventivo', 'Cambio de filtros de aire', '2026-11-16', 'Equipo MaintenPro', 'Pendiente' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-007');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-008', 'Correctivo', 'Reparación de fuga en válvula', '2026-11-18', 'Equipo MaintenPro', 'Completado' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-008');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-009', 'Predictivo', 'Muestreo de aceite hidráulico', '2026-11-20', 'Equipo MaintenPro', 'Pendiente' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-009');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-010', 'Preventivo', 'Calibración de sensores de presión', '2026-11-23', 'Equipo MaintenPro', 'En proceso' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-010');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-011', 'Correctivo', 'Sustitución de contactor dañado', '2026-11-25', 'Equipo MaintenPro', 'Completado' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-011');

INSERT INTO mantenimientos (equipo, tipo_mantenimiento, descripcion, fecha, responsable, estado)
SELECT 'DEMO-MP-012', 'Preventivo', 'Limpieza de intercambiador de calor', '2026-11-27', 'Equipo MaintenPro', 'Pendiente' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM mantenimientos WHERE equipo = 'DEMO-MP-012');

-- Usuario de demostración (prueba4@maintenpro.com)
-- Este archivo no contiene contraseñas ni hashes. Con el backend en ejecución,
-- cree la cuenta con:  .\scripts\crear-usuario-demo.ps1
-- El backend cifra la contraseña con BCrypt y asigna el rol USER.
--
-- Solo para probar el rol ADMIN (opcional):
--   UPDATE usuarios SET rol = 'ADMIN' WHERE email = '<correo de prueba>';
