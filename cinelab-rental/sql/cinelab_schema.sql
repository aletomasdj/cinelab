-- ============================================================
-- CineLab Rental - Script MySQL 8.0.16+ (DSY1102 EFT)
-- Modelo en 3FN: CLIENTE_PRODUCTORA 1:N EQUIPO_AUDIOVISUAL
-- Especializacion (tabla por subclase): CAMARA_CINE, MICROFONO_PROFESIONAL, PANEL_ILUMINACION
-- ============================================================

DROP DATABASE IF EXISTS cinelab_rental;
CREATE DATABASE cinelab_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinelab_rental;

-- ------------------------------------------------------------
-- CLIENTE_PRODUCTORA (C4)
-- ------------------------------------------------------------
CREATE TABLE cliente_productora (
    id_cliente          INT AUTO_INCREMENT PRIMARY KEY,
    rut_cliente         VARCHAR(12)  NOT NULL,
    nombre_razon_social VARCHAR(100) NOT NULL,
    telefono_contacto   CHAR(9)      NOT NULL,
    CONSTRAINT uq_cliente_rut UNIQUE (rut_cliente),
    CONSTRAINT ck_cliente_rut CHECK (rut_cliente REGEXP '^[0-9]{7,8}-[0-9Kk]$'),
    CONSTRAINT ck_cliente_telefono CHECK (telefono_contacto REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- EQUIPO_AUDIOVISUAL (C1, C5, C6) - atributos comunes
-- ------------------------------------------------------------
CREATE TABLE equipo_audiovisual (
    codigo_equipo     VARCHAR(10) PRIMARY KEY,
    tipo_equipo       ENUM('CAMARA','MICROFONO','PANEL') NOT NULL,
    marca             VARCHAR(50) NOT NULL,
    modelo            VARCHAR(50) NOT NULL,
    dias_arriendo     INT         NOT NULL,
    valor_base_diario INT         NOT NULL,
    estado            ENUM('Disponible','Reservado','En Arriendo','En Revision','Devuelto')
                      NOT NULL DEFAULT 'Disponible',
    id_cliente        INT         NOT NULL,
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente_productora (id_cliente)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_equipo_dias  CHECK (dias_arriendo BETWEEN 1 AND 30),
    CONSTRAINT ck_equipo_valor CHECK (valor_base_diario BETWEEN 5000 AND 250000),
    CONSTRAINT ck_equipo_codigo CHECK (
        (tipo_equipo = 'CAMARA'    AND codigo_equipo REGEXP '^EQ-CAM-[0-9]{3}$') OR
        (tipo_equipo = 'MICROFONO' AND codigo_equipo REGEXP '^EQ-MIC-[0-9]{3}$') OR
        (tipo_equipo = 'PANEL'     AND codigo_equipo REGEXP '^EQ-ILU-[0-9]{3}$')
    )
) ENGINE=InnoDB;

CREATE INDEX idx_equipo_cliente ON equipo_audiovisual (id_cliente);
CREATE INDEX idx_equipo_tipo_estado ON equipo_audiovisual (tipo_equipo, estado);

-- ------------------------------------------------------------
-- Subclases (1:1 con equipo_audiovisual, PK = FK)
-- ------------------------------------------------------------
CREATE TABLE camara_cine (
    codigo_equipo        VARCHAR(10) PRIMARY KEY,
    resolucion_grabacion ENUM('1080p','4K','6K','8K') NOT NULL,
    incluye_lente_kit    BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_camara_equipo FOREIGN KEY (codigo_equipo)
        REFERENCES equipo_audiovisual (codigo_equipo)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE microfono_profesional (
    codigo_equipo VARCHAR(10) PRIMARY KEY,
    patron_polar  ENUM('Cardioide','Omnidireccional','Shotgun') NOT NULL,
    tipo_conexion ENUM('XLR','USB-C','Inalambrico') NOT NULL,
    CONSTRAINT fk_mic_equipo FOREIGN KEY (codigo_equipo)
        REFERENCES equipo_audiovisual (codigo_equipo)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE panel_iluminacion (
    codigo_equipo     VARCHAR(10) PRIMARY KEY,
    potencia_watts    INT NOT NULL,
    temperatura_color ENUM('Bicolor','Luz Dia','RGB') NOT NULL,
    CONSTRAINT fk_panel_equipo FOREIGN KEY (codigo_equipo)
        REFERENCES equipo_audiovisual (codigo_equipo)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT ck_panel_potencia CHECK (potencia_watts BETWEEN 20 AND 600)
) ENGINE=InnoDB;

-- ============================================================
-- DATOS FICTICIOS DE PRUEBA (C8)
-- RUT con digito verificador valido. Max. 4 equipos por cliente.
-- ============================================================
INSERT INTO cliente_productora (rut_cliente, nombre_razon_social, telefono_contacto) VALUES
('76123456-0', 'Andes Films SpA',            '221234567'),
('9876543-3',  'Pacifico Producciones Ltda', '987654321'),
('77654321-7', 'Estudio Cordillera SpA',     '956781234'),
('20123456-5', 'Valentina Rojas Audiovisual','934567890');

INSERT INTO equipo_audiovisual
    (codigo_equipo, tipo_equipo, marca, modelo, dias_arriendo, valor_base_diario, estado, id_cliente) VALUES
('EQ-CAM-104', 'CAMARA',    'ARRI',       'Alexa Mini LF',      5, 180000, 'En Arriendo', 1),
('EQ-CAM-105', 'CAMARA',    'Blackmagic', 'Pocket 6K Pro',      3,  60000, 'Reservado',   1),
('EQ-MIC-027', 'MICROFONO', 'Sennheiser', 'MKH 416',            4,  12000, 'Disponible',  2),
('EQ-MIC-028', 'MICROFONO', 'Rode',       'Wireless Pro',       2,   9000, 'En Revision', 2),
('EQ-ILU-011', 'PANEL',     'Aputure',    'Amaran 200x',        6,  15000, 'En Arriendo', 3),
('EQ-ILU-012', 'PANEL',     'Godox',      'SL60W',              1,   7000, 'Devuelto',    3),
('EQ-CAM-106', 'CAMARA',    'Sony',       'FX3',                7,  75000, 'Disponible',  4),
('EQ-MIC-029', 'MICROFONO', 'Shure',      'SM7B',               3,   8000, 'Reservado',   4);

INSERT INTO camara_cine (codigo_equipo, resolucion_grabacion, incluye_lente_kit) VALUES
('EQ-CAM-104', '4K', TRUE),
('EQ-CAM-105', '6K', FALSE),
('EQ-CAM-106', '4K', FALSE);

INSERT INTO microfono_profesional (codigo_equipo, patron_polar, tipo_conexion) VALUES
('EQ-MIC-027', 'Shotgun',         'XLR'),
('EQ-MIC-028', 'Omnidireccional', 'Inalambrico'),
('EQ-MIC-029', 'Cardioide',       'USB-C');

INSERT INTO panel_iluminacion (codigo_equipo, potencia_watts, temperatura_color) VALUES
('EQ-ILU-011', 200, 'Bicolor'),
('EQ-ILU-012',  60, 'RGB');
