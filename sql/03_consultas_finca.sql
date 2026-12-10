/* ---------------------------------------------------------------- */
/*  03_consultas_finca.sql                                          */
/*  Consultas de los reportes de la finca tabacalera (PostgreSQL)   */
/*                                                                  */
/*  Ejecutar DESPUÉS de 01_crear_tablas_finca.sql y                 */
/*  02_datos_prueba_finca.sql.                                      */
/*  Ejecutar cada consulta por separado (selecciónala y ejecútala). */
/*                                                                  */
/*  Los "resultados esperados" corresponden a los datos de prueba   */
/*  tal como los deja 02_datos_prueba_finca.sql, antes de usar el   */
/*  programa. En Java los valores fijos (fechas, año, lote) serán   */
/*  parámetros (?) del PreparedStatement.                           */
/*                                                                  */
/*  Cujes de un corte = CEIL(cantidad_hojas / 100.0). No se guarda  */
/*  en la base de datos porque es un valor calculado (3FN).         */
/* ---------------------------------------------------------------- */


/* ================================================================ */
/* 1. Total de hojas y cujes por lote y piso foliar en un día       */
/*    Reporte: "al final de la jornada ... obtener el total de      */
/*    hojas por lote y por piso foliar". Aquí el día 2026-11-23.    */
/* ================================================================ */
SELECT l.cod_lote, l.nombre AS lote, c.piso_foliar,
       SUM(c.cantidad_hojas)                        AS total_hojas,
       SUM(CEIL(c.cantidad_hojas / 100.0))::integer AS total_cujes
FROM corte c
JOIN lote l ON l.cod_lote = c.cod_lote
WHERE c.fecha = DATE '2026-11-23'
GROUP BY l.cod_lote, l.nombre, c.piso_foliar
ORDER BY l.cod_lote;

/* Resultado esperado (2 filas):
   L-01  La Ceiba  libra de pie  850 hojas  9 cujes
   L-02  El Mamey  libra de pie  790 hojas  8 cujes */


/* ================================================================ */
/* 2. Pago de cada recolector en un día                             */
/*    Reporte: "calcular el pago de cada recolector en el día, que  */
/*    es la cantidad de cujes por el precio por cuje de la          */
/*    campaña". Aquí el día 2026-11-26.                             */
/* ================================================================ */
SELECT r.cod_rec, r.nombre,
       SUM(CEIL(c.cantidad_hojas / 100.0))::integer   AS cujes,
       ca.precio_cuje,
       SUM(CEIL(c.cantidad_hojas / 100.0)) * ca.precio_cuje AS pago
FROM corte c
JOIN recolector r ON r.cod_rec = c.cod_rec
JOIN campana ca   ON ca.anio   = c.anio
WHERE c.fecha = DATE '2026-11-26'
GROUP BY r.cod_rec, r.nombre, ca.precio_cuje
ORDER BY r.cod_rec;

/* Resultado esperado (2 filas):
   R-01  Pedro Martínez Cruz    11 cujes  25.00  pago 275.00
   R-07  Alberto Suárez Rivero  12 cujes  25.00  pago 300.00 */


/* ================================================================ */
/* 3. Rendimiento acumulado de cada lote en la campaña              */
/*    Reporte: "el veguero podrá consultar también el rendimiento   */
/*    acumulado de cada lote en la campaña". Campaña 2026.          */
/*    LEFT JOIN para que salgan también los lotes sin cortes.       */
/* ================================================================ */
SELECT l.cod_lote, l.nombre, l.area,
       COUNT(c.num_corte)                                     AS cortes,
       COALESCE(SUM(c.cantidad_hojas), 0)                     AS total_hojas,
       COALESCE(SUM(CEIL(c.cantidad_hojas / 100.0)), 0)::integer AS total_cujes,
       ROUND(COALESCE(SUM(c.cantidad_hojas), 0) / l.area, 2)  AS hojas_por_ha
FROM lote l
LEFT JOIN corte c ON c.cod_lote = l.cod_lote AND c.anio = 2026
GROUP BY l.cod_lote, l.nombre, l.area
ORDER BY total_hojas DESC;

/* Resultado esperado (4 filas):
   L-02  El Mamey    3.00  5 cortes  4890 hojas  50 cujes  1630.00 hojas/ha
   L-01  La Ceiba    2.50  2 cortes  2000 hojas  21 cujes   800.00 hojas/ha
   L-03  Las Cañas   1.80  1 corte    640 hojas   7 cujes   355.56 hojas/ha
   L-04  Santa Rosa  2.20  0 cortes     0 hojas   0 cujes     0.00 hojas/ha */


/* ================================================================ */
/* 4. Rendimiento de cada lote por campaña                          */
/*    Reporte: "conocer el rendimiento de cada lote para planificar */
/*    la próxima campaña". Compara las campañas entre sí.           */
/* ================================================================ */
SELECT l.cod_lote, l.nombre, c.anio AS campana,
       SUM(c.cantidad_hojas)                        AS total_hojas,
       SUM(CEIL(c.cantidad_hojas / 100.0))::integer AS total_cujes,
       ROUND(SUM(c.cantidad_hojas) / l.area, 2)     AS hojas_por_ha
FROM corte c
JOIN lote l ON l.cod_lote = c.cod_lote
GROUP BY l.cod_lote, l.nombre, l.area, c.anio
ORDER BY l.cod_lote, c.anio;

/* Resultado esperado (5 filas):
   L-01  La Ceiba   2025  6580 hojas  68 cujes  2632.00 hojas/ha
   L-01  La Ceiba   2026  2000 hojas  21 cujes   800.00 hojas/ha
   L-02  El Mamey   2025  5910 hojas  62 cujes  1970.00 hojas/ha
   L-02  El Mamey   2026  4890 hojas  50 cujes  1630.00 hojas/ha
   L-03  Las Cañas  2026   640 hojas   7 cujes   355.56 hojas/ha
   (La campaña 2026 está en curso: todavía faltan pisos por cortar.) */


/* ================================================================ */
/* 5. Cujes por piso foliar en la campaña                           */
/*    Datos del panel de barras "cujes por piso foliar".            */
/*    La lista de pisos va en orden y con LEFT JOIN para que        */
/*    aparezcan también los pisos que aún no se han cortado.        */
/* ================================================================ */
WITH pisos(orden, piso) AS (
	VALUES (1, 'libra de pie'), (2, 'uno y medio'), (3, 'centro ligero'),
	       (4, 'centro fino'),  (5, 'centro gordo'), (6, 'corona')
)
SELECT p.orden, p.piso,
       COALESCE(SUM(c.cantidad_hojas), 0)                        AS total_hojas,
       COALESCE(SUM(CEIL(c.cantidad_hojas / 100.0)), 0)::integer AS total_cujes
FROM pisos p
LEFT JOIN corte c ON c.piso_foliar = p.piso AND c.anio = 2026
GROUP BY p.orden, p.piso
ORDER BY p.orden;

/* Resultado esperado (6 filas):
   1  libra de pie   2280 hojas  24 cujes
   2  uno y medio    2170 hojas  23 cujes
   3  centro ligero  1300 hojas  13 cujes
   4  centro fino    1780 hojas  18 cujes
   5  centro gordo      0 hojas   0 cujes
   6  corona            0 hojas   0 cujes */


/* ================================================================ */
/* 6. Estado de ocupación de las casas de cura                      */
/*    Datos del panel de barras "estado de ocupación de cada casa   */
/*    de cura". Los disponibles sirven para validar la regla "no se */
/*    pueden enviar cujes a una casa sin capacidad disponible".     */
/* ================================================================ */
SELECT cod_casa, nombre, capacidad, cujes_ocupados,
       capacidad - cujes_ocupados                       AS disponibles,
       ROUND(100.0 * cujes_ocupados / capacidad, 1)     AS porcentaje_ocupado
FROM casa_cura
ORDER BY cod_casa;

/* Resultado esperado (3 filas):
   CC-01  Casa de cura Uno   100  17 ocupados  83 disponibles  17.0 %
   CC-02  Casa de cura Dos    60  36 ocupados  24 disponibles  60.0 %
   CC-03  Casa de cura Tres   30  25 ocupados   5 disponibles  83.3 % */


/* ================================================================ */
/* 7. Pagos pendientes de aprobación                                */
/*    Reporte: "el veguero ... aprueba los pagos". Lista los pagos  */
/*    que aún no ha aprobado, con el monto a pagar.                 */
/* ================================================================ */
SELECT p.fecha, r.cod_rec, r.nombre,
       p.total_cujes, ca.precio_cuje,
       p.total_cujes * ca.precio_cuje AS monto
FROM pago p
JOIN recolector r ON r.cod_rec = p.cod_rec
JOIN campana ca   ON ca.anio   = p.anio
WHERE NOT p.aprobado
ORDER BY p.fecha, r.cod_rec;

/* Resultado esperado (2 filas):
   2026-11-30  R-05  Osmany Pérez Lima      4 cujes  25.00  monto 100.00
   2026-11-30  R-07  Alberto Suárez Rivero  14 cujes 25.00  monto 350.00 */


/* ================================================================ */
/* 8. Último piso cortado de cada lote en la campaña                */
/*    Regla: "los pisos foliares de un mismo lote deben cosecharse  */
/*    en orden". Un lote puede cortar cualquier piso hasta el       */
/*    siguiente del último registrado EN LA MISMA CAMPAÑA.          */
/* ================================================================ */
WITH pisos(orden, piso) AS (
	VALUES (1, 'libra de pie'), (2, 'uno y medio'), (3, 'centro ligero'),
	       (4, 'centro fino'),  (5, 'centro gordo'), (6, 'corona')
),
ultimo AS (
	SELECT c.cod_lote, MAX(p.orden) AS orden
	FROM corte c
	JOIN pisos p ON p.piso = c.piso_foliar
	WHERE c.anio = 2026
	GROUP BY c.cod_lote
)
SELECT l.cod_lote, l.nombre,
       pu.piso AS ultimo_piso_cortado,
       ps.piso AS puede_cortar_hasta
FROM lote l
LEFT JOIN ultimo u ON u.cod_lote = l.cod_lote
LEFT JOIN pisos pu ON pu.orden = u.orden
LEFT JOIN pisos ps ON ps.orden = COALESCE(u.orden, 0) + 1
ORDER BY l.cod_lote;

/* Resultado esperado (4 filas):
   L-01  La Ceiba    uno y medio   centro ligero   <- corona se rechaza
   L-02  El Mamey    centro fino   centro gordo
   L-03  Las Cañas   libra de pie  uno y medio
   L-04  Santa Rosa  (ninguno)     libra de pie
   (Si un lote ya cortó la corona, puede_cortar_hasta sale vacío:
   el lote terminó la campaña.) */


/* ================================================================ */
/* 9. Cujes y pago acumulado de cada recolector en la campaña       */
/*    Cuánto ha ensartado y cuánto ha ganado cada recolector en la  */
/*    campaña 2026. Incluye a los que aún no tienen cortes.         */
/* ================================================================ */
SELECT r.cod_rec, r.nombre,
       COUNT(c.num_corte)                                        AS cortes,
       COALESCE(SUM(CEIL(c.cantidad_hojas / 100.0)), 0)::integer AS total_cujes,
       COALESCE(SUM(CEIL(c.cantidad_hojas / 100.0)), 0) * ca.precio_cuje AS pago_total
FROM recolector r
CROSS JOIN campana ca
LEFT JOIN corte c ON c.cod_rec = r.cod_rec AND c.anio = ca.anio
WHERE ca.anio = 2026
GROUP BY r.cod_rec, r.nombre, ca.precio_cuje
ORDER BY total_cujes DESC, r.cod_rec;

/* Resultado esperado (5 filas):
   R-07  Alberto Suárez Rivero  2 cortes  26 cujes  650.00
   R-03  Yoel Rodríguez Blanco  2 cortes  21 cujes  525.00
   R-01  Pedro Martínez Cruz    2 cortes  20 cujes  500.00
   R-05  Osmany Pérez Lima      2 cortes  11 cujes  275.00
   R-09  Dayron Castillo León   0 cortes   0 cujes    0.00 */


/* ================================================================ */
/* 10. Verificación del ejemplo del enunciado                       */
/*     Ejecutar antes y después de registrar en el programa el      */
/*     corte de R-07: 1250 hojas de centro ligero en La Ceiba,      */
/*     enviado a la casa de cura 2.                                 */
/* ================================================================ */
SELECT c.num_corte, c.fecha, c.piso_foliar, c.cantidad_hojas,
       CEIL(c.cantidad_hojas / 100.0)::integer AS cujes,
       c.cod_rec, c.cod_casa,
       cc.cujes_ocupados, cc.capacidad
FROM corte c
JOIN casa_cura cc ON cc.cod_casa = c.cod_casa
WHERE c.cod_lote = 'L-01' AND c.anio = 2026
ORDER BY c.num_corte;

/* Antes (2 filas):
   13  2026-11-23  libra de pie  850   9 cujes  R-01  CC-01  (17 / 100)
   16  2026-11-26  uno y medio   1150 12 cujes  R-07  CC-02  (36 / 60)
   Después (3 filas): aparece además
   21  2026-12-01  centro ligero 1250 13 cujes  R-07  CC-02  (49 / 60)
   y la fila de CC-02 pasa de 36 a 49 cujes ocupados.
   El corte de corona NO aparece, porque el programa lo rechaza
   (la consulta 8 dice que La Ceiba solo puede cortar hasta
   centro fino después del ejemplo). */
