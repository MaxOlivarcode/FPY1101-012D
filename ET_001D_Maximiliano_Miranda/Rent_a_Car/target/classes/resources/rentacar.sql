DROP DATABASE IF EXISTS rentacar_ep3;
CREATE DATABASE rentacar_ep3 CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE rentacar_ep3;

-- Catálogo de tipos de vehículo (equivale a tipo_bicicleta)
CREATE TABLE tipo_vehiculo (
                               id_tipo      INT          NOT NULL,
                               descripcion  VARCHAR(30)  NOT NULL,
                               CONSTRAINT pk_tipo_vehiculo PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_vehiculo_descripcion UNIQUE (descripcion)
);

-- Tabla principal de arriendos (equivale a bicicleta)
CREATE TABLE vehiculo (
                          id                 INT           NOT NULL AUTO_INCREMENT,
                          id_tipo            INT           NOT NULL,
                          patente            VARCHAR(20)   NOT NULL,
                          anio_fabricacion   INT           NOT NULL,
                          electrico          BOOLEAN       NOT NULL,
                          todo_terreno       BOOLEAN       NOT NULL,
                          dias_arriendo      INT           NOT NULL,
                          seguro_adicional   BOOLEAN       NULL,      -- Solo Auto
                          capacidad_carga    DECIMAL(10,2) NULL,      -- Solo Camioneta
                          CONSTRAINT pk_vehiculo PRIMARY KEY (id),
                          CONSTRAINT fk_vehiculo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_vehiculo (id_tipo),
                          CONSTRAINT ck_vehiculo_anio CHECK (anio_fabricacion BETWEEN 2000 AND 2026),
                          CONSTRAINT ck_vehiculo_dias CHECK (dias_arriendo BETWEEN 1 AND 30),
                          CONSTRAINT ck_vehiculo_carga CHECK (capacidad_carga > 0)
);

INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (1, 'Auto');
INSERT INTO tipo_vehiculo (id_tipo, descripcion) VALUES (2, 'Camioneta');