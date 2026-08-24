-- Script de referencia para MySQL.
-- No es obligatorio ejecutarlo a mano: con spring.jpa.hibernate.ddl-auto=update
-- (ver application.properties) Hibernate crea/actualiza estas tablas solo al
-- levantar la aplicacion, y un CommandLineRunner (ver DataSeeder.java) siembra
-- los usuarios demo automaticamente la primera vez que arranca.
--
-- Usa este script solo si quieres crear la base a mano, inspeccionarla o
-- resetearla por completo antes de volver a levantar la app.

CREATE DATABASE IF NOT EXISTS alasmalas_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE alasmalas_db;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    nombre_operativo VARCHAR(60)
);

CREATE TABLE IF NOT EXISTS contratos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL UNIQUE,
    objetivo VARCHAR(150),
    motivo TEXT,
    compromiso VARCHAR(20) DEFAULT 'TOTAL',
    multa DOUBLE NOT NULL DEFAULT 50000,
    plazo_meses INT NOT NULL DEFAULT 12,
    tolerancia VARCHAR(20) DEFAULT 'MEDIO',
    implacable BOOLEAN NOT NULL DEFAULT FALSE,
    pausado BOOLEAN NOT NULL DEFAULT FALSE,
    liquidez DOUBLE NOT NULL DEFAULT 1000000,
    boveda DOUBLE NOT NULL DEFAULT 0,
    fecha_firma DATETIME NULL,
    fecha_liberacion DATETIME NULL,
    CONSTRAINT fk_contrato_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE IF NOT EXISTS misiones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contrato_id BIGINT NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    opcional BOOLEAN NOT NULL DEFAULT FALSE,
    validada BOOLEAN NOT NULL DEFAULT FALSE,
    penalizada BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_mision_contrato FOREIGN KEY (contrato_id) REFERENCES contratos(id)
);

CREATE TABLE IF NOT EXISTS log_eventos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contrato_id BIGINT NOT NULL,
    fecha DATETIME NOT NULL,
    texto TEXT NOT NULL,
    monto DOUBLE NULL,
    tipo VARCHAR(20) NOT NULL,
    CONSTRAINT fk_log_contrato FOREIGN KEY (contrato_id) REFERENCES contratos(id)
);

CREATE TABLE IF NOT EXISTS frases_castigo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    contrato_id BIGINT NOT NULL,
    texto VARCHAR(300) NOT NULL,
    CONSTRAINT fk_frase_contrato FOREIGN KEY (contrato_id) REFERENCES contratos(id)
);

-- Usuarios demo, equivalentes a usuario/1234 y admin/admin1234 del prototipo.
-- OJO: password en texto plano solo sirve para pruebas locales; en un entorno
-- real se debe guardar con hash (por ejemplo BCryptPasswordEncoder de Spring Security).
INSERT INTO usuarios (username, password, rol, nombre_operativo)
VALUES ('usuario', '1234', 'USUARIO', 'OPERATIVO')
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO usuarios (username, password, rol, nombre_operativo)
VALUES ('admin', 'admin1234', 'ADMIN', 'ADMINISTRADOR')
ON DUPLICATE KEY UPDATE username = username;
