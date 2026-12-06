/* ---------------------------------------------------------------- */
/*  02_datos_prueba_finca.sql                                       */
/*  Datos de prueba: control de cosecha de una finca tabacalera     */
/*                                                                  */
/*  Ejecutar DESPUÉS de 01_crear_tablas_finca.sql.                  */
/*  Requiere PostgreSQL 11 o superior (función sha256).             */
/*                                                                  */
/*  Reproduce la situación de ejemplo del enunciado:                */
/*   - En la campaña 2026 el lote La Ceiba (L-01) ya tiene cortados */
/*     los pisos libra de pie y uno y medio.                        */
/*   - El capataz registra en el programa que el recolector R-07    */
/*     cortó 1250 hojas del piso centro ligero en La Ceiba          */
/*     -> 13 cujes enviados a la casa de cura 2 (CC-02), que tiene  */
/*     24 cujes libres.                                             */
/*   - Luego intenta registrar un corte de corona en La Ceiba y el  */
/*     programa lo rechaza: no se ha registrado el centro gordo.    */
/*                                                                  */
/*  Notas:                                                          */
/*   - id_usuario lo asigna la base de datos (serial). Por eso los  */
/*     cortes y pagos buscan el usuario por su nombre_usuario.      */
/*   - num_corte lo asigna el programa (lista enlazada). Aquí se    */
/*     escriben del 1 al 20; el programa debe continuar desde el    */
/*     mayor número guardado.                                       */
/*   - Las capacidades de las casas de cura están reducidas para    */
/*     que se vea la ocupación en las barras y se pueda probar la   */
/*     regla de capacidad (CC-03 solo tiene 5 cujes libres).        */
/*   - Nombres, carnés y teléfonos son inventados.                  */
/* ---------------------------------------------------------------- */


/* Usuarios del sistema (contraseñas de prueba: veguero123 y capataz123,
   guardadas como resumen SHA-256 en hexadecimal) */
INSERT INTO usuario (nombre_usuario, contrasena_hash, rol, nombre) VALUES
	('veguero', encode(sha256('veguero123'::bytea), 'hex'), 'veguero', 'Ramón Díaz Pérez'),
	('capataz', encode(sha256('capataz123'::bytea), 'hex'), 'capataz', 'Luis Hernández Soto')
;


/* Campañas: la 2025 ya terminada (historial para comparar rendimientos)
   y la 2026 en curso. No se admiten campañas anteriores a 2025. */
INSERT INTO campana (anio, fecha_inicio, fecha_fin, precio_cuje) VALUES
	(2025, '2025-09-01', '2026-04-30', 20.00),
	(2026, '2026-09-01', '2027-04-30', 25.00)
;


/* Lotes (Santa Rosa se trasplantó tarde y aún no tiene cortes) */
INSERT INTO lote (cod_lote, nombre, area, variedad, fecha_trasplante, tipo_cultivo) VALUES
	('L-01', 'La Ceiba',   2.50, 'Criollo 98',  '2026-09-28', 'tapado'),
	('L-02', 'El Mamey',   3.00, 'Corojo 99',   '2026-09-25', 'sol'),
	('L-03', 'Las Cañas',  1.80, 'Habana 2000', '2026-10-02', 'sol'),
	('L-04', 'Santa Rosa', 2.20, 'Criollo 98',  '2026-11-05', 'tapado')
;


/* Casas de cura (cujes_ocupados empieza en 0 y se calcula al final) */
INSERT INTO casa_cura (cod_casa, nombre, capacidad) VALUES
	('CC-01', 'Casa de cura Uno', 100),
	('CC-02', 'Casa de cura Dos', 60),
	('CC-03', 'Casa de cura Tres', 30)
;


/* Recolectores (R-09 es recién contratado y aún no tiene cortes) */
INSERT INTO recolector (cod_rec, nombre, ci, telefono) VALUES
	('R-01', 'Pedro Martínez Cruz',   '85031512345', '52310001'),
	('R-03', 'Yoel Rodríguez Blanco', '90072023456', '52310003'),
	('R-05', 'Osmany Pérez Lima',     '88110534567', '52310005'),
	('R-07', 'Alberto Suárez Rivero', '92041245678', '52310007'),
	('R-09', 'Dayron Castillo León',  '99090956789', NULL)
;


/* Cortes. Todos los registró el capataz.
   Los pisos de cada lote se cortan en orden dentro de cada campaña.
   Cujes de cada corte = CEIL(hojas / 100), lo calcula el programa. */
INSERT INTO corte (num_corte, fecha, piso_foliar, cantidad_hojas, anio, cod_casa, cod_lote, id_usuario, cod_rec)
SELECT v.num, CAST(v.fecha AS date), v.piso, v.hojas, v.anio, v.casa, v.lote, u.id_usuario, v.rec
FROM (VALUES
	/* Campaña 2025 (terminada): La Ceiba y El Mamey, los 6 pisos */
	( 1, '2025-11-17', 'libra de pie',  820, 2025, 'CC-01', 'L-01', 'R-01'),  --  9 cujes
	( 2, '2025-11-17', 'libra de pie',  760, 2025, 'CC-01', 'L-02', 'R-03'),  --  8
	( 3, '2025-11-24', 'uno y medio',  1100, 2025, 'CC-01', 'L-01', 'R-01'),  -- 11
	( 4, '2025-11-24', 'uno y medio',   980, 2025, 'CC-02', 'L-02', 'R-05'),  -- 10
	( 5, '2025-12-01', 'centro ligero',1340, 2025, 'CC-02', 'L-01', 'R-07'),  -- 14
	( 6, '2025-12-01', 'centro ligero',1210, 2025, 'CC-02', 'L-02', 'R-03'),  -- 13
	( 7, '2025-12-08', 'centro fino',  1450, 2025, 'CC-02', 'L-01', 'R-07'),  -- 15
	( 8, '2025-12-08', 'centro fino',  1300, 2025, 'CC-03', 'L-02', 'R-05'),  -- 13
	( 9, '2025-12-15', 'centro gordo', 1180, 2025, 'CC-03', 'L-01', 'R-01'),  -- 12
	(10, '2025-12-15', 'centro gordo', 1050, 2025, 'CC-03', 'L-02', 'R-07'),  -- 11
	(11, '2025-12-22', 'corona',        690, 2025, 'CC-01', 'L-01', 'R-03'),  --  7
	(12, '2025-12-22', 'corona',        610, 2025, 'CC-01', 'L-02', 'R-05'),  --  7

	/* Campaña 2026 (en curso) */
	(13, '2026-11-23', 'libra de pie',  850, 2026, 'CC-01', 'L-01', 'R-01'),  --  9
	(14, '2026-11-23', 'libra de pie',  790, 2026, 'CC-01', 'L-02', 'R-03'),  --  8
	(15, '2026-11-24', 'libra de pie',  640, 2026, 'CC-03', 'L-03', 'R-05'),  --  7
	(16, '2026-11-26', 'uno y medio',  1150, 2026, 'CC-02', 'L-01', 'R-07'),  -- 12
	(17, '2026-11-26', 'uno y medio',  1020, 2026, 'CC-02', 'L-02', 'R-01'),  -- 11
	(18, '2026-11-28', 'centro ligero',1300, 2026, 'CC-02', 'L-02', 'R-03'),  -- 13
	(19, '2026-11-30', 'centro fino',  1400, 2026, 'CC-03', 'L-02', 'R-07'),  -- 14
	(20, '2026-11-30', 'centro fino',   380, 2026, 'CC-03', 'L-02', 'R-05')   --  4
) AS v(num, fecha, piso, hojas, anio, casa, lote, rec)
JOIN usuario u ON u.nombre_usuario = 'capataz'
ORDER BY v.num
;


/* Pagos: uno por recolector y día, calculados a partir de los cortes.
   Los del último día (2026-11-30) quedan pendientes de aprobación;
   los demás los aprobó el veguero. */
INSERT INTO pago (cod_rec, fecha, anio, total_cujes, aprobado, id_usuario)
SELECT c.cod_rec,
       c.fecha,
       c.anio,
       SUM(CEIL(c.cantidad_hojas / 100.0))::integer,
       (c.fecha < DATE '2026-11-30'),
       CASE WHEN c.fecha < DATE '2026-11-30'
            THEN (SELECT id_usuario FROM usuario WHERE nombre_usuario = 'veguero')
       END
FROM corte c
GROUP BY c.cod_rec, c.fecha, c.anio
;


/* Ocupación de las casas de cura: cujes de la campaña en curso
   (el tabaco de la campaña 2025 ya salió de las casas).
   Resultado: CC-01 = 17, CC-02 = 36, CC-03 = 25 */
UPDATE casa_cura cc
SET cujes_ocupados = (
	SELECT COALESCE(SUM(CEIL(c.cantidad_hojas / 100.0)), 0)::integer
	FROM corte c
	WHERE c.cod_casa = cc.cod_casa
	  AND c.anio = 2026
)
;


/* ---------------------------------------------------------------- */
/*  OPCIONAL: registrar el corte del ejemplo sin usar el programa,  */
/*  por ejemplo para probar las consultas del estado "después".     */
/*  Borra la línea de apertura y la de cierre del bloque de abajo   */
/*  para ejecutarlo.                                                */
/* ---------------------------------------------------------------- */
/*
INSERT INTO corte (num_corte, fecha, piso_foliar, cantidad_hojas, anio, cod_casa, cod_lote, id_usuario, cod_rec)
SELECT 21, DATE '2026-12-01', 'centro ligero', 1250, 2026, 'CC-02', 'L-01', u.id_usuario, 'R-07'
FROM usuario u WHERE u.nombre_usuario = 'capataz';

UPDATE casa_cura SET cujes_ocupados = cujes_ocupados + 13 WHERE cod_casa = 'CC-02';
*/
