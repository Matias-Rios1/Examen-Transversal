-- aca tambien creamos un drop
DROP DATABASE IF EXISTS verde_urbano;

-- Primero tenemos que crear la base de datos que usaremos
CREATE DATABASE IF NOT EXISTS verde_urbano CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SET default_storage_engine = InnoDB;
-- Una vez creada la base de datos tenemos que seleccionarla
USE verde_urbano;

-- Tras crear la base de datos y seleccionarla empezamos a crear las tablas
-- Segun el enunciado, hay que crear una tabla para el orden de jardineria
-- Una tabla para solicitante y otra para el tipo
CREATE TABLE tipo_orden (
    id_tipo             INT            NOT NULL,
    descripcion         VARCHAR(100)   NOT NULL,

    CONSTRAINT pk_tipo_orden PRIMARY KEY (id_tipo),

    CONSTRAINT un_tipo_orden_descripcion UNIQUE (descripcion)
);

CREATE TABLE solicitante (
    codigo_solicitante  VARCHAR(10)    NOT NULL,
    nombre              VARCHAR(100)   NOT NULL,
    correo              VARCHAR(100)   NOT NULL,

    CONSTRAINT pk_solicitante PRIMARY KEY (codigo_solicitante)
);

CREATE TABLE orden_jardineria (
    codigo              VARCHAR(8)     NOT NULL,
    id_tipo             INT            NOT NULL,
    descripcion         VARCHAR(100)   NOT NULL,
    cant_visitas        INT            NOT NULL,
    estado              VARCHAR(12)    NOT NULL,
    codigo_solicitante  VARCHAR(10)    NOT NULL,
    plantas             INT,
    altura              VARCHAR(10),
    sistema             VARCHAR(12),
    sector              VARCHAR(10),

    CONSTRAINT pk_orden_jardineria PRIMARY KEY (codigo),

    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_orden(id_tipo),
    CONSTRAINT fk_orden_solicitante FOREIGN KEY (codigo_solicitante) REFERENCES solicitante(codigo_solicitante),

    CONSTRAINT ck_orden_visitas_min CHECK (cant_visitas >= 1),
    CONSTRAINT ck_orden_visitas_max CHECK (cant_visitas <= 100),
    CONSTRAINT ck_orden_plantas_min CHECK (plantas >= 1),
    CONSTRAINT ck_orden_plantas_max CHECK (plantas <= 500)
);

INSERT INTO tipo_orden (id_tipo, descripcion)
 VALUES (1, 'poda');
INSERT INTO tipo_orden (id_tipo, descripcion)
 VALUES (2, 'riego');

INSERT INTO solicitante (codigo_solicitante, nombre, correo)
 VALUES ('ENT-0001', 'ana perez', 'ana.perez@verdeurbano.cl');
INSERT INTO solicitante (codigo_solicitante, nombre, correo)
 VALUES ('ENT-0002', 'carlos soto', 'carlos.soto@verdeurbano.cl');

INSERT INTO orden_jardineria (codigo, id_tipo, descripcion, cant_visitas, estado, codigo_solicitante, plantas, altura)
 VALUES ('JAR-0001', 1, 'poda de setos del frente', 2, 'pendiente', 'ENT-0001', 10, 'alta');
INSERT INTO orden_jardineria (codigo, id_tipo, descripcion, cant_visitas, estado, codigo_solicitante, sistema, sector)
 VALUES ('JAR-0002', 2, 'riego del jardin trasero', 3, 'pendiente', 'ENT-0002', 'aspersion', 'exterior');
