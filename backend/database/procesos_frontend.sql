-- Procesos del frontend para las pantallas separadas B-11, B-13, B-14, B-17 y B-18.
-- Se puede ejecutar varias veces: no duplica registros existentes.

-- B-13: la pantalla de devoluciones ahora vive en /devoluciones (antes /devolucion).
UPDATE procesos
SET nombre = 'B-13. Gestión de Devoluciones', enlace = 'devoluciones', estado = 1
WHERE codp = 11;

-- B-14: anulación de devoluciones.
INSERT INTO procesos (codp, nombre, enlace, estado)
SELECT 13, 'B-14. Anulación de Devoluciones', 'anulaciones', 1
WHERE NOT EXISTS (SELECT 1 FROM procesos WHERE enlace = 'anulaciones');

-- B-17: asignar procesos a un menú.
INSERT INTO procesos (codp, nombre, enlace, estado)
SELECT 14, 'B-17. Asignar Procesos a un Menú', 'asignar-procesos', 1
WHERE NOT EXISTS (SELECT 1 FROM procesos WHERE enlace = 'asignar-procesos');

-- B-18: asignar menús a un rol.
INSERT INTO procesos (codp, nombre, enlace, estado)
SELECT 15, 'B-18. Asignar Menús a un Rol', 'asignar-menus', 1
WHERE NOT EXISTS (SELECT 1 FROM procesos WHERE enlace = 'asignar-menus');

-- B-11: gestión de ejemplares.
INSERT INTO procesos (codp, nombre, enlace, estado)
SELECT 16, 'B-11. Gestión de Ejemplares', 'ejemplares', 1
WHERE NOT EXISTS (SELECT 1 FROM procesos WHERE enlace = 'ejemplares');

-- B-17 y B-18 pertenecen al menú Administración del Sistema (codm = 1).
INSERT INTO mepro (codm, codp)
SELECT 1, p.codp FROM procesos p
WHERE p.enlace IN ('asignar-procesos', 'asignar-menus')
  AND NOT EXISTS (SELECT 1 FROM mepro m WHERE m.codm = 1 AND m.codp = p.codp);

-- B-11, B-13 y B-14 pertenecen al menú Gestión de Libros (codm = 2).
INSERT INTO mepro (codm, codp)
SELECT 2, p.codp FROM procesos p
WHERE p.enlace IN ('ejemplares', 'devoluciones', 'anulaciones')
  AND NOT EXISTS (SELECT 1 FROM mepro m WHERE m.codm = 2 AND m.codp = p.codp);
