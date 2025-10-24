-- ================================
--  ROLES (idempotente)
-- ================================
INSERT INTO rol (nombre) VALUES ('ADMIN')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO rol (nombre) VALUES ('USER')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- ================================
--  USUARIOS (idempotente)
-- ================================
-- admin / pass: admin123 (BCrypt)
INSERT INTO usuario (nombre, email, password_hash, activo)
VALUES ('Administrador General', 'admin@demo.com', '$2a$10$hvpP/w3nXDykEjMvCLymt.n1.1e6cgqkSfwNMMlTBYZ1Owf/CCmL6', TRUE)
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- user / pass: user123 (BCrypt)
INSERT INTO usuario (nombre, email, password_hash, activo)
VALUES ('Usuario Regular', 'user@demo.com', '$2a$10$9ZtdI.6Xv7sBHu2nIbDYPOTQft5ycH2QShF8ytZQuERwTFa0i7Fv2', TRUE)
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- ================================
--  ASIGNACIÓN DE ROLES (sin ambigüedad)
-- ================================
-- ADMIN -> admin@demo.com
INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol
FROM usuario u
         JOIN rol r ON r.nombre = 'ADMIN'
WHERE u.email = 'admin@demo.com'
  AND NOT EXISTS (
    SELECT 1 FROM usuario_rol ur
    WHERE ur.id_usuario = u.id_usuario AND ur.id_rol = r.id_rol
);

-- USER -> user@demo.com
INSERT INTO usuario_rol (id_usuario, id_rol)
SELECT u.id_usuario, r.id_rol
FROM usuario u
         JOIN rol r ON r.nombre = 'USER'
WHERE u.email = 'user@demo.com'
  AND NOT EXISTS (
    SELECT 1 FROM usuario_rol ur
    WHERE ur.id_usuario = u.id_usuario AND ur.id_rol = r.id_rol
);

-- ================================
--  PAÍSES (idempotente)
-- ================================
INSERT INTO pais (nombre, codigo_iso2) VALUES ('El Salvador', 'SV')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO pais (nombre, codigo_iso2) VALUES ('Estados Unidos', 'US')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- ================================
--  CIUDADES (idempotente)
-- ================================
INSERT INTO ciudad (nombre, id_pais)
SELECT 'San Salvador', p.id_pais FROM pais p WHERE p.codigo_iso2 = 'SV'
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO ciudad (nombre, id_pais)
SELECT 'Miami', p.id_pais FROM pais p WHERE p.codigo_iso2 = 'US'
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- ================================
--  AEROPUERTOS (idempotente)
-- ================================
INSERT INTO aeropuerto (iata, nombre, id_ciudad)
SELECT 'SAL', 'Monseñor Óscar Arnulfo Romero', c.id_ciudad
FROM ciudad c WHERE c.nombre = 'San Salvador'
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), id_ciudad = VALUES(id_ciudad);

INSERT INTO aeropuerto (iata, nombre, id_ciudad)
SELECT 'MIA', 'Miami International Airport', c.id_ciudad
FROM ciudad c WHERE c.nombre = 'Miami'
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), id_ciudad = VALUES(id_ciudad);

-- ================================
--  AEROLÍNEAS (idempotente)
-- ================================
INSERT INTO aerolinea (nombre, id_pais, activo)
SELECT 'TACA', p.id_pais, TRUE FROM pais p WHERE p.codigo_iso2 = 'SV'
    ON DUPLICATE KEY UPDATE id_pais = VALUES(id_pais), activo = VALUES(activo);

INSERT INTO aerolinea (nombre, id_pais, activo)
SELECT 'American Airlines', p.id_pais, TRUE FROM pais p WHERE p.codigo_iso2 = 'US'
    ON DUPLICATE KEY UPDATE id_pais = VALUES(id_pais), activo = VALUES(activo);

-- ================================
--  AVIONES (idempotente)
-- ================================
INSERT INTO avion (matricula, modelo, capacidad, id_aerolinea, activo)
SELECT 'YS-ABC', 'A320', 180, a.id, TRUE FROM aerolinea a WHERE a.nombre = 'TACA'
    ON DUPLICATE KEY UPDATE modelo = VALUES(modelo), capacidad = VALUES(capacidad), id_aerolinea = VALUES(id_aerolinea), activo = VALUES(activo);

INSERT INTO avion (matricula, modelo, capacidad, id_aerolinea, activo)
SELECT 'N-XYZ', 'B737-800', 186, a.id, TRUE FROM aerolinea a WHERE a.nombre = 'American Airlines'
    ON DUPLICATE KEY UPDATE modelo = VALUES(modelo), capacidad = VALUES(capacidad), id_aerolinea = VALUES(id_aerolinea), activo = VALUES(activo);

-- ================================
--  RUTAS (evitar duplicado con NOT EXISTS)
-- ================================
-- TACA SAL->MIA
INSERT INTO ruta (id_aerolinea, id_origen, id_destino)
SELECT al.id,
       (SELECT ap1.id_aeropuerto FROM aeropuerto ap1 WHERE ap1.iata = 'SAL'),
       (SELECT ap2.id_aeropuerto FROM aeropuerto ap2 WHERE ap2.iata = 'MIA')
FROM aerolinea al
WHERE al.nombre = 'TACA'
  AND NOT EXISTS (
    SELECT 1 FROM ruta r
    WHERE r.id_aerolinea = al.id
      AND r.id_origen = (SELECT ap1.id_aeropuerto FROM aeropuerto ap1 WHERE ap1.iata = 'SAL')
      AND r.id_destino = (SELECT ap2.id_aeropuerto FROM aeropuerto ap2 WHERE ap2.iata = 'MIA')
);

-- AA MIA->SAL
INSERT INTO ruta (id_aerolinea, id_origen, id_destino)
SELECT al.id,
       (SELECT ap1.id_aeropuerto FROM aeropuerto ap1 WHERE ap1.iata = 'MIA'),
       (SELECT ap2.id_aeropuerto FROM aeropuerto ap2 WHERE ap2.iata = 'SAL')
FROM aerolinea al
WHERE al.nombre = 'American Airlines'
  AND NOT EXISTS (
    SELECT 1 FROM ruta r
    WHERE r.id_aerolinea = al.id
      AND r.id_origen = (SELECT ap1.id_aeropuerto FROM aeropuerto ap1 WHERE ap1.iata = 'MIA')
      AND r.id_destino = (SELECT ap2.id_aeropuerto FROM aeropuerto ap2 WHERE ap2.iata = 'SAL')
);

-- ================================
--  VUELO (evitar duplicado con NOT EXISTS)
-- ================================
INSERT INTO vuelo (codigo, id_ruta, id_avion, salida, llegada, tarifa_base, estado)
SELECT 'TA123',
       (SELECT r.id FROM ruta r
                             JOIN aeropuerto o ON o.id_aeropuerto = r.id_origen AND o.iata = 'SAL'
                             JOIN aeropuerto d ON d.id_aeropuerto = r.id_destino AND d.iata = 'MIA'
                             JOIN aerolinea al ON al.id = r.id_aerolinea AND al.nombre = 'TACA'
           LIMIT 1),
       (SELECT v.id FROM avion v WHERE v.matricula = 'YS-ABC' LIMIT 1),
       '2025-11-15 08:00:00',
       '2025-11-15 12:00:00',
       199.99,
       'PROGRAMADO'
WHERE NOT EXISTS (SELECT 1 FROM vuelo vv WHERE vv.codigo = 'TA123');

-- ================================
--  PASAJERO (idempotente)
-- ================================
INSERT INTO pasajero (nombre_completo, fecha_nacimiento, pasaporte, preferencia_asiento)
VALUES ('Juan Pérez', '1995-05-10', 'P123456', 'Window')
    ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo);

-- ================================
--  RESERVA (evitar duplicado con NOT EXISTS)
--  Nota: asiento puede ser NULL en estado PENDIENTE (luego se asigna).
-- ================================
INSERT INTO reserva (id_vuelo, id_usuario, id_pasajero, asiento, estado, precio_total)
SELECT
    (SELECT id FROM vuelo WHERE codigo = 'TA123' LIMIT 1),
  (SELECT id_usuario FROM usuario WHERE email = 'user@demo.com' LIMIT 1),
  (SELECT id FROM pasajero WHERE pasaporte = 'P123456' LIMIT 1),
  NULL,
  'PENDIENTE',
  199.99
WHERE NOT EXISTS (
    SELECT 1 FROM reserva r
    WHERE r.id_vuelo = (SELECT id FROM vuelo WHERE codigo = 'TA123' LIMIT 1)
  AND r.id_usuario = (SELECT id_usuario FROM usuario WHERE email = 'user@demo.com' LIMIT 1)
  AND r.id_pasajero = (SELECT id FROM pasajero WHERE pasaporte = 'P123456' LIMIT 1)
    );
