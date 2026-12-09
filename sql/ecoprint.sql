
-- =====================================================
-- ECOPRINT - SISTEMA DE ORDENES DE IMPRESION
-- Base de datos MySQL
-- Duoc UC - Programacion Orientada a Objetos
-- =====================================================

-- 1. CREACION DE LA BASE DE DATOS

CREATE DATABASE IF NOT EXISTS ecoprint
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ecoprint;

-- 2. CREACION DE LA TABLA CLIENTE

CREATE TABLE cliente (
                         cod_cliente VARCHAR(10) NOT NULL,
                         nom_cliente VARCHAR(60) NOT NULL,
                         correo_cliente VARCHAR(50) NOT NULL,
                         PRIMARY KEY (cod_cliente)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 3. CREACION DE LA TABLA ORDEN

CREATE TABLE orden (
                       cod_orden VARCHAR(10) NOT NULL,
                       desc_orden VARCHAR(500) NOT NULL,
                       cop_orden INT NOT NULL,
                       est_orden VARCHAR(25) NOT NULL,
                       cod_cliente VARCHAR(10) NOT NULL,
                       tipo_orden VARCHAR(25) NOT NULL,
                       PRIMARY KEY (cod_orden),

                       CONSTRAINT orden_cliente_fk
                           FOREIGN KEY (cod_cliente)
                               REFERENCES cliente (cod_cliente),

                       CONSTRAINT ck_ord_cop
                           CHECK (cop_orden BETWEEN 1 AND 100),

                       CONSTRAINT ck_ord_est
                           CHECK (est_orden IN
                                  ('Pendiente', 'En proceso', 'Finalizada')),

                       CONSTRAINT ck_ord_tipo
                           CHECK (tipo_orden IN ('Documento', 'Afiche'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 4. CREACION DE LA TABLA DOCUMENTO

CREATE TABLE documento (
                           cod_orden VARCHAR(10) NOT NULL,
                           pag_docum INT NOT NULL,
                           mod_docum VARCHAR(25) NOT NULL,
                           PRIMARY KEY (cod_orden),

                           CONSTRAINT documento_orden_fk
                               FOREIGN KEY (cod_orden)
                                   REFERENCES orden (cod_orden),

                           CONSTRAINT ck_doc_mod
                               CHECK (mod_docum IN ('Blanco y negro', 'Color')),

                           CONSTRAINT ck_doc_pag
                               CHECK (pag_docum BETWEEN 1 AND 500)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 5. CREACION DE LA TABLA AFICHE

CREATE TABLE afiche (
                        cod_orden VARCHAR(10) NOT NULL,
                        tamano_afi VARCHAR(2) NOT NULL,
                        acabado_afi VARCHAR(10) NOT NULL,
                        PRIMARY KEY (cod_orden),

                        CONSTRAINT afiche_orden_fk
                            FOREIGN KEY (cod_orden)
                                REFERENCES orden (cod_orden),

                        CONSTRAINT ck_afi_aca
                            CHECK (acabado_afi IN ('Mate', 'Brillante')),

                        CONSTRAINT ck_afi_tam
                            CHECK (tamano_afi IN ('A3', 'A2'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci;

-- 6. INSERCION DE CLIENTES FICTICIOS

INSERT INTO cliente
(cod_cliente, nom_cliente, correo_cliente)
VALUES
    ('CLI-0001', 'Camila Torres', 'camila@example.com'),
    ('CLI-0002', 'Matias Rojas', 'matias@example.com'),
    ('CLI-0003', 'Valentina Soto', 'valentina@example.com'),
    ('CLI-0004', 'Diego Fuentes', 'diego@example.com');

-- 7. INSERCION DE ORDENES DE IMPRESION

INSERT INTO orden
(cod_orden, desc_orden, cop_orden, est_orden,
 cod_cliente, tipo_orden)
VALUES
    ('IMP-0001', 'Informe academico', 2,
     'Pendiente', 'CLI-0001', 'Documento'),

    ('IMP-0002', 'Manual de instrucciones', 5,
     'Pendiente', 'CLI-0002', 'Documento'),

    ('IMP-0003', 'Afiche publicitario', 3,
     'Pendiente', 'CLI-0003', 'Afiche'),

    ('IMP-0004', 'Afiche informativo', 4,
     'Pendiente', 'CLI-0004', 'Afiche'),

    ('IMP-0005', 'Material de estudio', 10,
     'Pendiente', 'CLI-0001', 'Documento'),

    ('IMP-0006', 'Afiche promocional', 2,
     'Pendiente', 'CLI-0002', 'Afiche');

-- 8. INSERCION DE DOCUMENTOS

INSERT INTO documento
(cod_orden, pag_docum, mod_docum)
VALUES
    ('IMP-0001', 20, 'Blanco y negro'),
    ('IMP-0002', 15, 'Color'),
    ('IMP-0005', 30, 'Blanco y negro');

-- 9. INSERCION DE AFICHES

INSERT INTO afiche
(cod_orden, tamano_afi, acabado_afi)
VALUES
    ('IMP-0003', 'A3', 'Mate'),
    ('IMP-0004', 'A2', 'Brillante'),
    ('IMP-0006', 'A3', 'Brillante');

-- 10. CONSULTAS DE VERIFICACION

SELECT * FROM cliente;
SELECT * FROM orden;
SELECT * FROM documento;
SELECT * FROM afiche;
