CREATE DATABASE IF NOT EXISTS ironpeak_gym CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ironpeak_gym;

CREATE TABLE socio (
                       rut VARCHAR(15) NOT NULL,
                       nombre_completo VARCHAR(100) NOT NULL,
                       telefono VARCHAR(15) NOT NULL,
                       correo VARCHAR(100) NOT NULL,
                       PRIMARY KEY (rut)
);

CREATE TABLE membresia (
                           codigo VARCHAR(10) NOT NULL,
                           rut_socio VARCHAR(15) NOT NULL,
                           tipo_membresia ENUM('MENSUAL', 'TRIMESTRAL', 'ANUAL') NOT NULL,
                           sede ENUM('Centro', 'Norte', 'Sur') NOT NULL,
                           fecha_inicio DATE NOT NULL,
                           estado ENUM('PENDIENTE_PAGO', 'ACTIVA', 'VENCIDA') NOT NULL,
                           dias_por_semana INT NULL,
                           clases_grupales BOOLEAN NULL,
                           evaluaciones_fisicas INT NULL,
                           tipo_entrenador VARCHAR(20) NULL,
                           congelaciones_permitidas INT NULL,
                           turno VARCHAR(15) NULL,
                           PRIMARY KEY (codigo),
                           CONSTRAINT fk_membresia_socio FOREIGN KEY (rut_socio)
                               REFERENCES socio(rut) ON UPDATE CASCADE ON DELETE RESTRICT
);
