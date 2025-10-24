DROP DATABASE IF EXISTS aero_db;
CREATE DATABASE aero_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE aero_db;

-- Endurecer sesión
SET SESSION sql_mode = 'STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';
SET SESSION innodb_strict_mode = ON;

-- Por si generamos SQL largos
SET SESSION group_concat_max_len = 1048576;

-- =========================
-- 1) CATÁLOGOS GEOGRÁFICOS
-- =========================
CREATE TABLE pais (
  id_pais       INT PRIMARY KEY AUTO_INCREMENT,
  nombre        VARCHAR(100) NOT NULL UNIQUE,
  codigo_iso2   CHAR(2)      NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE ciudad (
  id_ciudad INT PRIMARY KEY AUTO_INCREMENT,
  nombre    VARCHAR(100) NOT NULL,
  id_pais   INT NOT NULL,
  CONSTRAINT uk_ciudad UNIQUE (nombre, id_pais),
  CONSTRAINT fk_ciudad_pais
    FOREIGN KEY (id_pais) REFERENCES pais(id_pais)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE aeropuerto (
  id_aeropuerto INT PRIMARY KEY AUTO_INCREMENT,
  iata   CHAR(3)      NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  id_ciudad INT NOT NULL,
  CONSTRAINT uk_aeropuerto_iata UNIQUE (iata),
  CONSTRAINT fk_aeropuerto_ciudad
    FOREIGN KEY (id_ciudad) REFERENCES ciudad(id_ciudad)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =========================
-- 2) USUARIOS Y ROLES
-- =========================
CREATE TABLE rol (
  id_rol INT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE usuario (
  id_usuario     INT PRIMARY KEY AUTO_INCREMENT,
  nombre         VARCHAR(120) NOT NULL,
  email          VARCHAR(250) NOT NULL,
  password_hash  VARCHAR(150) NOT NULL,
  activo         BOOLEAN NOT NULL DEFAULT TRUE,
  creado_en      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_usuario_email UNIQUE (email),
  CONSTRAINT ck_password_length CHECK (CHAR_LENGTH(password_hash) BETWEEN 60 AND 150)
) ENGINE=InnoDB;

CREATE TABLE usuario_rol (
  id_usuario INT NOT NULL,
  id_rol     INT NOT NULL,
  PRIMARY KEY (id_usuario, id_rol),
  CONSTRAINT fk_ur_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_ur_rol FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- =========================
-- 3) OPERACIONES AÉREAS
-- =========================
CREATE TABLE aerolinea (
  id       BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre   VARCHAR(150) NOT NULL,
  id_pais  INT NULL,
  activo   BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT uk_aerolinea_nombre UNIQUE (nombre),
  CONSTRAINT fk_aerolinea_pais FOREIGN KEY (id_pais) REFERENCES pais(id_pais)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE avion (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT,
  matricula  VARCHAR(20) NOT NULL,
  modelo     VARCHAR(80) NOT NULL,
  capacidad  INT NOT NULL,
  id_aerolinea BIGINT NOT NULL,
  activo     BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT uk_avion_matricula UNIQUE (matricula),
  CONSTRAINT ck_avion_capacidad CHECK (capacidad > 0),
  CONSTRAINT fk_avion_aerolinea FOREIGN KEY (id_aerolinea) REFERENCES aerolinea(id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE ruta (
  id           INT PRIMARY KEY AUTO_INCREMENT,
  id_aerolinea BIGINT NOT NULL,
  id_origen    INT NOT NULL,
  id_destino   INT NOT NULL,
  CONSTRAINT uk_ruta UNIQUE (id_aerolinea, id_origen, id_destino),
  CONSTRAINT fk_ruta_aerolinea FOREIGN KEY (id_aerolinea) REFERENCES aerolinea(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_ruta_origen FOREIGN KEY (id_origen)  REFERENCES aeropuerto(id_aeropuerto)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_ruta_destino FOREIGN KEY (id_destino) REFERENCES aeropuerto(id_aeropuerto)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE vuelo (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  codigo      VARCHAR(15) NOT NULL,
  id_ruta     INT NOT NULL,
  id_avion    BIGINT NOT NULL,
  salida      DATETIME NOT NULL,
  llegada     DATETIME NOT NULL,
  duracion_min INT GENERATED ALWAYS AS (TIMESTAMPDIFF(MINUTE, salida, llegada)) STORED,
  tarifa_base DECIMAL(10,2) NOT NULL,
  estado ENUM('PROGRAMADO','ABORDANDO','EN_VUELO','ATERRIZADO','CANCELADO') NOT NULL DEFAULT 'PROGRAMADO',
  asientos_disponibles INT NULL,
  CONSTRAINT uk_vuelo_codigo_salida UNIQUE (codigo, salida),
  CONSTRAINT ck_vuelo_fechas CHECK (llegada > salida),
  CONSTRAINT ck_tarifa_base CHECK (tarifa_base >= 0),
  CONSTRAINT fk_vuelo_ruta FOREIGN KEY (id_ruta) REFERENCES ruta(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_vuelo_avion FOREIGN KEY (id_avion) REFERENCES avion(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX idx_vuelo_busqueda (id_ruta, salida)
) ENGINE=InnoDB;

-- =========================
-- 4) PASAJEROS / RESERVAS / PAGOS / RECLAMOS
-- =========================
CREATE TABLE pasajero (
  id               BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre_completo  VARCHAR(150) NOT NULL,
  fecha_nacimiento DATE NOT NULL,
  pasaporte        VARCHAR(30) NOT NULL,
  preferencia_asiento VARCHAR(10) NULL,
  CONSTRAINT uk_pasajero_pasaporte UNIQUE (pasaporte)
) ENGINE=InnoDB;

CREATE TABLE reserva (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_vuelo     BIGINT NOT NULL,
  id_usuario   INT NOT NULL,
  id_pasajero  BIGINT NOT NULL,
  asiento      VARCHAR(5) NULL,  -- Ej: 12A; puede ser NULL si aún no elige
  estado ENUM('PENDIENTE','CONFIRMADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE',
  precio_total DECIMAL(10,2) NOT NULL,
  creada_en      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizada_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  -- Único asiento por vuelo (permite múltiples NULL)
  CONSTRAINT uk_asiento_por_vuelo UNIQUE (id_vuelo, asiento),
  CONSTRAINT ck_precio_total CHECK (precio_total >= 0),
  CONSTRAINT fk_reserva_vuelo FOREIGN KEY (id_vuelo) REFERENCES vuelo(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_reserva_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_reserva_pasajero FOREIGN KEY (id_pasajero) REFERENCES pasajero(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX idx_reserva_usuario (id_usuario),
  INDEX idx_reserva_vuelo (id_vuelo)
) ENGINE=InnoDB;

CREATE TABLE pago (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_reserva  BIGINT NOT NULL,
  metodo ENUM('TARJETA','TRANSFERENCIA','EFECTIVO','OTRO') NOT NULL,
  monto       DECIMAL(10,2) NOT NULL,
  estado ENUM('PENDIENTE','APROBADO','RECHAZADO','ANULADO') NOT NULL DEFAULT 'PENDIENTE',
  referencia  VARCHAR(80) NULL,
  pagado_en   TIMESTAMP NULL,
  creado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT ck_pago_monto CHECK (monto >= 0),
  CONSTRAINT fk_pago_reserva FOREIGN KEY (id_reserva) REFERENCES reserva(id)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE reclamo (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  id_usuario   INT NOT NULL,
  id_reserva   BIGINT NULL,
  descripcion  TEXT NOT NULL,
  estado ENUM('ABIERTO','EN_PROCESO','CERRADO') NOT NULL DEFAULT 'ABIERTO',
  creado_en      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_reclamo_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_reclamo_reserva FOREIGN KEY (id_reserva) REFERENCES reserva(id)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- =========================
-- 5) VISTAS ÚTILES
-- =========================
CREATE OR REPLACE VIEW vw_vuelo_busqueda AS
SELECT
  v.id            AS id_vuelo,
  a.nombre        AS aerolinea,
  ao.iata         AS origen_iata,
  ad.iata         AS destino_iata,
  v.codigo,
  v.salida,
  v.llegada,
  v.duracion_min,
  v.tarifa_base,
  v.estado,
  av.modelo       AS tipo_avion,
  av.capacidad,
  v.asientos_disponibles
FROM vuelo v
JOIN ruta r          ON r.id = v.id_ruta
JOIN aerolinea a     ON a.id = r.id_aerolinea
JOIN aeropuerto ao   ON ao.id_aeropuerto = r.id_origen
JOIN aeropuerto ad   ON ad.id_aeropuerto = r.id_destino
JOIN avion av        ON av.id = v.id_avion;

CREATE OR REPLACE VIEW vw_estadisticas_basicas AS
SELECT
  v.id        AS id_vuelo,
  v.codigo,
  v.salida,
  v.llegada,
  SUM(r.estado = 'CONFIRMADA') AS reservas_confirmadas,
  SUM(r.estado = 'PENDIENTE')  AS reservas_pendientes,
  SUM(r.estado = 'CANCELADA')  AS reservas_canceladas
FROM vuelo v
LEFT JOIN reserva r ON r.id_vuelo = v.id
GROUP BY v.id, v.codigo, v.salida, v.llegada;

-- =========================
-- 6) TRIGGERS (ASIENTOS DISPONIBLES)
-- =========================

SHOW TRIGGERS FROM aero_db;



DROP TRIGGER IF EXISTS trg_vuelo_bi;
DROP TRIGGER IF EXISTS trg_reserva_ai;
DROP TRIGGER IF EXISTS trg_reserva_au;
DROP TRIGGER IF EXISTS trg_reserva_ad;
DROP TRIGGER IF EXISTS trg_ruta_chk_bi;
DROP TRIGGER IF EXISTS trg_ruta_chk_bu;

DELIMITER $$

-- =========================================================
-- ✈️ 1) TRIGGER: Inicializar asientos_disponibles en VUELO
-- =========================================================
CREATE TRIGGER trg_vuelo_bi
BEFORE INSERT ON vuelo
FOR EACH ROW
BEGIN
  DECLARE cap INT;
  SELECT capacidad INTO cap FROM avion WHERE id = NEW.id_avion;
  SET NEW.asientos_disponibles = cap;
END$$


-- =========================================================
-- 🧾 2) TRIGGER: Recalcular asientos al INSERT de RESERVA
-- =========================================================
CREATE TRIGGER trg_reserva_ai
AFTER INSERT ON reserva
FOR EACH ROW
BEGIN
  UPDATE vuelo v
  JOIN avion av ON av.id = v.id_avion
  LEFT JOIN (
    SELECT id_vuelo, COUNT(*) AS cnt
    FROM reserva
    WHERE estado = 'CONFIRMADA' AND id_vuelo = NEW.id_vuelo
    GROUP BY id_vuelo
  ) AS x ON x.id_vuelo = v.id
  SET v.asientos_disponibles = GREATEST(av.capacidad - IFNULL(x.cnt,0), 0)
  WHERE v.id = NEW.id_vuelo;
END$$


-- =========================================================
-- 🔄 3) TRIGGER: Recalcular asientos al UPDATE de RESERVA
-- =========================================================
CREATE TRIGGER trg_reserva_au
AFTER UPDATE ON reserva
FOR EACH ROW
BEGIN
  -- Nuevo vuelo
  UPDATE vuelo v
  JOIN avion av ON av.id = v.id_avion
  LEFT JOIN (
    SELECT id_vuelo, COUNT(*) AS cnt
    FROM reserva
    WHERE estado = 'CONFIRMADA' AND id_vuelo = NEW.id_vuelo
    GROUP BY id_vuelo
  ) AS x ON x.id_vuelo = v.id
  SET v.asientos_disponibles = GREATEST(av.capacidad - IFNULL(x.cnt,0), 0)
  WHERE v.id = NEW.id_vuelo;

  -- Si cambió de vuelo, recalcular el anterior también
  IF NEW.id_vuelo <> OLD.id_vuelo THEN
    UPDATE vuelo v2
    JOIN avion av2 ON av2.id = v2.id_avion
    LEFT JOIN (
      SELECT id_vuelo, COUNT(*) AS cnt
      FROM reserva
      WHERE estado = 'CONFIRMADA' AND id_vuelo = OLD.id_vuelo
      GROUP BY id_vuelo
    ) AS y ON y.id_vuelo = v2.id
    SET v2.asientos_disponibles = GREATEST(av2.capacidad - IFNULL(y.cnt,0), 0)
    WHERE v2.id = OLD.id_vuelo;
  END IF;
END$$


-- =========================================================
-- ❌ 4) TRIGGER: Recalcular asientos al DELETE de RESERVA
-- =========================================================
CREATE TRIGGER trg_reserva_ad
AFTER DELETE ON reserva
FOR EACH ROW
BEGIN
  UPDATE vuelo v
  JOIN avion av ON av.id = v.id_avion
  LEFT JOIN (
    SELECT id_vuelo, COUNT(*) AS cnt
    FROM reserva
    WHERE estado = 'CONFIRMADA' AND id_vuelo = OLD.id_vuelo
    GROUP BY id_vuelo
  ) AS x ON x.id_vuelo = v.id
  SET v.asientos_disponibles = GREATEST(av.capacidad - IFNULL(x.cnt,0), 0)
  WHERE v.id = OLD.id_vuelo;
END$$


-- =========================================================
-- 🛫 5) TRIGGER: Validar RUTA (origen != destino) INSERT
-- =========================================================
CREATE TRIGGER trg_ruta_chk_bi
BEFORE INSERT ON ruta
FOR EACH ROW
BEGIN
  IF NEW.id_origen = NEW.id_destino THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'El aeropuerto de origen no puede ser igual al de destino';
  END IF;
END$$


-- =========================================================
-- 🛬 6) TRIGGER: Validar RUTA (origen != destino) UPDATE
-- =========================================================
CREATE TRIGGER trg_ruta_chk_bu
BEFORE UPDATE ON ruta
FOR EACH ROW
BEGIN
  IF NEW.id_origen = NEW.id_destino THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'El aeropuerto de origen no puede ser igual al de destino';
  END IF;
END$$

DELIMITER ;

select * from usuario;  
-- =========================
-- 7) SEED MÍNIMO (SEGURO)
-- =========================
-- Roles
INSERT INTO rol (nombre) VALUES ('ADMIN'), ('USER');

-- Países/Ciudades/Aeropuertos base
INSERT INTO pais (nombre, codigo_iso2) VALUES
  ('El Salvador','SV'),
  ('Estados Unidos','US');

INSERT INTO ciudad (nombre, id_pais) VALUES
  ('San Salvador', 1),
  ('Miami', 2);

INSERT INTO aeropuerto (iata, nombre, id_ciudad) VALUES
  ('SAL','Monseñor Óscar Arnulfo Romero', 1),
  ('MIA','Miami International Airport', 2);

-- Aerolíneas y aviones
INSERT INTO aerolinea (nombre, id_pais) VALUES
  ('TACA', 1),
  ('American Airlines', 2);

INSERT INTO avion (matricula, modelo, capacidad, id_aerolinea) VALUES
  ('YS-ABC','A320', 180, 1),
  ('N-XYZ','B737-800', 186, 2);

-- Rutas
INSERT INTO ruta (id_aerolinea, id_origen, id_destino) VALUES
  (1, 1, 2),  -- TACA SAL -> MIA
  (2, 2, 1);  -- AA   MIA -> SAL

-- Vuelo de ejemplo (asientos_disponibles se inicializa por trigger = capacidad)
INSERT INTO vuelo (codigo, id_ruta, id_avion, salida, llegada, tarifa_base, estado)
VALUES ('TA123', 1, 1, '2025-11-15 08:00:00', '2025-11-15 12:00:00', 199.99, 'PROGRAMADO');

-- Usuarios de ejemplo (usa hashes BCrypt REALES)
-- Admin: admin@demo.com / Admin#2025!
-- User : user@demo.com  / User#2025!
INSERT INTO usuario (nombre, email, password_hash, activo) VALUES
  ('Admin Demo','admin@demo.com','$2a$10$XK9rLr8m2eWm1aX5ZgH.8eD2m7mGh0bX9d0m5rLwV3uD7b7vY2m3K', TRUE),
  ('Usuario Demo','user@demo.com','$2a$10$Rr8nC8O3km1K0b3Y6a3mUO3uB0m2JH9Zq2P1m8i7wE0Yc5h1e2p9K', TRUE);

-- Asignación de roles
INSERT INTO usuario_rol (id_usuario, id_rol) VALUES
  (1, 1), -- Admin -> ADMIN
  (2, 2); -- User  -> USER

-- Pasajero y reserva PENDIENTE (sin asiento aún)
INSERT INTO pasajero (nombre_completo, fecha_nacimiento, pasaporte, preferencia_asiento)
VALUES ('Juan Pérez','1995-05-10','P123456','Window');

INSERT INTO reserva (id_vuelo, id_usuario, id_pasajero, asiento, estado, precio_total)
VALUES (1, 2, 1, NULL, 'PENDIENTE', 199.99);





select * from pais; 



INSERT IGNORE INTO pais (nombre, codigo_iso2) VALUES ('El Salvador','SV');
INSERT IGNORE INTO pais (nombre, codigo_iso2) VALUES ('Estados Unidos','US');

-- Ciudades
INSERT IGNORE INTO ciudad (nombre, id_pais)
SELECT 'San Salvador', p.id_pais FROM pais p WHERE p.codigo_iso2='SV' LIMIT 1;

INSERT IGNORE INTO ciudad (nombre, id_pais)
SELECT 'Miami', p.id_pais FROM pais p WHERE p.codigo_iso2='US' LIMIT 1;

-- Aeropuertos (por IATA único)
INSERT IGNORE INTO aeropuerto (iata, nombre, id_ciudad)
SELECT 'SAL','Monseñor Óscar Arnulfo Romero', c.id_ciudad
FROM ciudad c JOIN pais p ON p.id_pais=c.id_pais
WHERE c.nombre='San Salvador' AND p.codigo_iso2='SV' LIMIT 1;

INSERT IGNORE INTO aeropuerto (iata, nombre, id_ciudad)
SELECT 'MIA','Miami International Airport', c.id_ciudad
FROM ciudad c JOIN pais p ON p.id_pais=c.id_pais
WHERE c.nombre='Miami' AND p.codigo_iso2='US' LIMIT 1;

-- Aerolínea
INSERT IGNORE INTO aerolinea (nombre, id_pais)
SELECT 'TACA', p.id_pais FROM pais p WHERE p.codigo_iso2='SV' LIMIT 1;

-- Avión (matrícula única)
INSERT IGNORE INTO avion (matricula, modelo, capacidad, id_aerolinea)
SELECT 'YS-ABC','A320',180, a.id
FROM aerolinea a WHERE a.nombre='TACA' LIMIT 1;

-- 1) Tomar IDs reales en variables
SET @id_sal := (SELECT id_aeropuerto FROM aeropuerto WHERE iata='SAL' LIMIT 1);
SET @id_mia := (SELECT id_aeropuerto FROM aeropuerto WHERE iata='MIA' LIMIT 1);
SET @id_aerolinea := (SELECT id FROM aerolinea WHERE nombre='TACA' LIMIT 1);
SET @id_avion := (SELECT id FROM avion WHERE matricula='YS-ABC' LIMIT 1);

-- 2) Ruta SAL -> MIA (única por (aerolinea, origen, destino))
INSERT IGNORE INTO ruta (id_aerolinea, id_origen, id_destino)
VALUES (@id_aerolinea, @id_sal, @id_mia);

SET @id_ruta := (
  SELECT id FROM ruta
  WHERE id_aerolinea=@id_aerolinea AND id_origen=@id_sal AND id_destino=@id_mia
  LIMIT 1
);

-- 3) Asegurar trigger correcto del vuelo (BEFORE INSERT)
DROP TRIGGER IF EXISTS trg_vuelo_ai;
DROP TRIGGER IF EXISTS trg_vuelo_bi;
DELIMITER $$
CREATE TRIGGER trg_vuelo_bi
BEFORE INSERT ON vuelo
FOR EACH ROW
BEGIN
  DECLARE cap INT;
  SELECT capacidad INTO cap FROM avion WHERE id = NEW.id_avion;
  SET NEW.asientos_disponibles = cap;
END$$
DELIMITER ;

-- 4) Crear vuelo (si no existe uno igual); clave única (codigo, salida)
INSERT IGNORE INTO vuelo (codigo, id_ruta, id_avion, salida, llegada, tarifa_base, estado)
VALUES ('TA123', @id_ruta, @id_avion, '2025-11-15 08:00:00', '2025-11-15 12:00:00', 199.99, 'PROGRAMADO');

-- Obtener el id del vuelo (el recién creado o uno existente con ese código/fecha)
SET @id_vuelo := (
  SELECT id FROM vuelo
  WHERE codigo='TA123' AND salida='2025-11-15 08:00:00'
  LIMIT 1
);

-- 5) Usuario y pasajero mínimos
-- Usuario USER (email único)
INSERT IGNORE INTO usuario (nombre, email, password_hash, activo)
VALUES ('Usuario Demo','user@demo.com','$2a$10$Rr8nC8O3km1K0b3Y6a3mUO3uB0m2JH9Zq2P1m8i7wE0Yc5h1e2p9K', TRUE);

-- Asegurar rol USER existe
INSERT IGNORE INTO rol (nombre) VALUES ('USER'), ('ADMIN');

-- Vincular rol USER al usuario demo
INSERT IGNORE INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol
FROM usuario u JOIN rol r ON r.nombre='USER'
WHERE u.email='user@demo.com';

-- Pasajero (pasaporte único)
INSERT IGNORE INTO pasajero (nombre_completo, fecha_nacimiento, pasaporte, preferencia_asiento)
VALUES ('Juan Pérez','1995-05-10','P123456','Window');

-- Tomar ids reales de usuario y pasajero
SET @id_usuario := (SELECT id_usuario FROM usuario WHERE email='user@demo.com' LIMIT 1);
SET @id_pasajero := (SELECT id FROM pasajero WHERE pasaporte='P123456' LIMIT 1);

-- 6) Finalmente: insertar la RESERVA (PENDIENTE, asiento NULL permitido)
INSERT INTO reserva (id_vuelo, id_usuario, id_pasajero, asiento, estado, precio_total)
VALUES (@id_vuelo, @id_usuario, @id_pasajero, NULL, 'PENDIENTE', 199.99);

-- Comprobación rápida
SELECT @id_vuelo AS vuelo_creado, @id_usuario AS usuario_creado, @id_pasajero AS pasajero_creado;
SELECT id, asientos_disponibles FROM vuelo WHERE id=@id_vuelo;
SELECT * FROM reserva WHERE id_vuelo=@id_vuelo ORDER BY id DESC;

-- Verificación rápida opcional
-- SELECT * FROM vw_vuelo_busqueda;
-- SELECT * FROM vw_estadisticas_basicas;
-- SELECT id, asientos_disponibles FROM vuelo;

-- ===============================================================
-- FIN DEL SCRIPT
-- ===============================================================


SELECT * FROM ruta WHERE id=1;
SELECT * FROM avion WHERE id=1;
SELECT * FROM usuario WHERE id_usuario IN (1,2);
SELECT * FROM pasajero WHERE id=1;
select * from vuelo; 








-- Corrige aeropuerto.iata
ALTER TABLE aeropuerto 
  MODIFY iata VARCHAR(3) NOT NULL;

-- (opcional pero MUY aconsejado) Corrige pais.codigo_iso2 si lo definiste como CHAR(2)
ALTER TABLE pais
  MODIFY codigo_iso2 VARCHAR(2) NOT NULL;

-- Si tenías índices/únicos, se conservan (MySQL los respeta al MODIFY)
-- Verifica rápidamente:
SHOW COLUMNS FROM aeropuerto LIKE 'iata';
SHOW COLUMNS FROM pais LIKE 'codigo_iso2';





UPDATE usuario
SET password_hash = '$2a$10$eCNMV/3Aady2kC3hDbDr9.WR9fSJ5bKCTpST5J0.n2alDRDE4v6/G'
WHERE email = 'user@demo.com';

INSERT IGNORE INTO usuario (nombre, email, password_hash, activo)
VALUES ('Daniel','daniel@gmail.com','$2a$10$eCNMV/3Aady2kC3hDbDr9.WR9fSJ5bKCTpST5J0.n2alDRDE4v6/G', TRUE);

INSERT IGNORE INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol
FROM usuario u JOIN rol r ON r.nombre = 'ADMIN'
WHERE u.email = 'admin@demo.com';

INSERT INTO rol (nombre) VALUES ('ADMIN') ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);
UPDATE usuario SET activo = 1 WHERE email IN ('admin@demo.com','user@demo.com');




select * from usuario; 

DELETE ur
FROM usuario_rol ur
JOIN usuario u ON u.id_usuario = ur.id_usuario
WHERE u.email = 'admin@demo.com';

DELETE FROM usuario WHERE email = 'admin@demo.com';


USE aero_db;

-- Tablas esperadas
SHOW FULL TABLES;

-- Vistas
SHOW FULL TABLES WHERE TABLE_TYPE = 'VIEW';

-- Triggers
SHOW TRIGGERS FROM aero_db;

-- Objetos por Information_Schema (conteo rápido)
SELECT
  (SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_type='BASE TABLE') AS tablas,
  (SELECT COUNT(*) FROM information_schema.views  WHERE table_schema = DATABASE()) AS vistas,
  (SELECT COUNT(*) FROM information_schema.triggers WHERE trigger_schema = DATABASE()) AS triggers;






