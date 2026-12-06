/* ---------------------------------------------------- */
/*  01_crear_tablas_finca.sql                           */
/*  Control de cosecha de una finca tabacalera          */
/*  DBMS : PostgreSQL                                   */
/*  Nombres en minúsculas (sin comillas)                */
/* ---------------------------------------------------- */

/* Drop Tables */

DROP TABLE IF EXISTS pago CASCADE
;

DROP TABLE IF EXISTS corte CASCADE
;

DROP TABLE IF EXISTS campana CASCADE
;

DROP TABLE IF EXISTS casa_cura CASCADE
;

DROP TABLE IF EXISTS lote CASCADE
;

DROP TABLE IF EXISTS recolector CASCADE
;

DROP TABLE IF EXISTS usuario CASCADE
;

/* Create Tables */

CREATE TABLE campana
(
	anio integer NOT NULL,
	precio_cuje numeric(8,2) NOT NULL,
	fecha_fin date NOT NULL,
	fecha_inicio date NOT NULL
)
;

CREATE TABLE casa_cura
(
	cod_casa varchar(10) NOT NULL,
	nombre varchar(50) NOT NULL,
	capacidad integer NOT NULL,
	cujes_ocupados integer NOT NULL   DEFAULT 0
)
;

CREATE TABLE corte
(
	num_corte integer NOT NULL,
	fecha date NOT NULL,
	piso_foliar varchar(20) NOT NULL,
	cantidad_hojas integer NOT NULL,
	anio integer NOT NULL,
	cod_casa varchar(10) NOT NULL,
	cod_lote varchar(10) NOT NULL,
	id_usuario integer NOT NULL,
	cod_rec varchar(10) NOT NULL
)
;

CREATE TABLE lote
(
	cod_lote varchar(10) NOT NULL,
	tipo_cultivo varchar(10) NOT NULL,
	fecha_trasplante date NOT NULL,
	variedad varchar(50) NOT NULL,
	area numeric(8,2) NOT NULL,
	nombre varchar(50) NOT NULL
)
;

CREATE TABLE pago
(
	fecha date NOT NULL,
	total_cujes integer NOT NULL,
	aprobado boolean NOT NULL   DEFAULT false,
	id_usuario integer NULL,
	cod_rec varchar(10) NOT NULL,
	anio integer NOT NULL
)
;

CREATE TABLE recolector
(
	cod_rec varchar(10) NOT NULL,
	nombre varchar(100) NOT NULL,
	ci varchar(11) NOT NULL,
	telefono varchar(8) NULL
)
;

CREATE TABLE usuario
(
	id_usuario serial NOT NULL,
	nombre_usuario varchar(30) NOT NULL,
	contrasena_hash varchar(64) NOT NULL,
	rol varchar(10) NOT NULL,
	nombre varchar(100) NOT NULL
)
;

/* Create Primary Keys, Indexes, Uniques, Checks */

ALTER TABLE campana ADD CONSTRAINT PK_Campana
	PRIMARY KEY (anio)
;

ALTER TABLE campana ADD CONSTRAINT CK_Campana_fechas CHECK (fecha_fin > fecha_inicio)
;

ALTER TABLE campana ADD CONSTRAINT CK_Campana_precio CHECK (precio_cuje > 0)
;

ALTER TABLE casa_cura ADD CONSTRAINT PK_CasaCura
	PRIMARY KEY (cod_casa)
;

ALTER TABLE casa_cura ADD CONSTRAINT CK_CasaCura_capacidad CHECK (capacidad > 0)
;

ALTER TABLE casa_cura ADD CONSTRAINT CK_CasaCura_ocupacion CHECK (cujes_ocupados >= 0 AND cujes_ocupados <= capacidad)
;

ALTER TABLE corte ADD CONSTRAINT PK_Corte
	PRIMARY KEY (num_corte)
;

ALTER TABLE corte ADD CONSTRAINT CK_Corte_piso CHECK (piso_foliar IN ('libra de pie','uno y medio','centro ligero','centro fino','centro gordo','corona'))
;

ALTER TABLE corte ADD CONSTRAINT CK_Corte_hojas CHECK (cantidad_hojas > 0)
;

ALTER TABLE lote ADD CONSTRAINT PK_Lote
	PRIMARY KEY (cod_lote)
;

ALTER TABLE lote ADD CONSTRAINT CK_Lote_tipoCultivo CHECK (tipo_cultivo IN ('sol','tapado'))
;

ALTER TABLE lote ADD CONSTRAINT CK_Lote_area CHECK (area > 0)
;

ALTER TABLE pago ADD CONSTRAINT PK_Pago
	PRIMARY KEY (cod_rec, fecha)
;

ALTER TABLE pago ADD CONSTRAINT CK_Pago_cujes CHECK (total_cujes > 0)
;

ALTER TABLE pago ADD CONSTRAINT CK_Pago_aprobacion CHECK (aprobado = (id_usuario IS NOT NULL))
;

ALTER TABLE recolector ADD CONSTRAINT PK_Recolector
	PRIMARY KEY (cod_rec)
;

ALTER TABLE recolector ADD CONSTRAINT UQ_Recolector_ci UNIQUE (ci)
;

ALTER TABLE recolector ADD CONSTRAINT CK_Recolector_ci CHECK (ci ~ '^[0-9]{11}$')
;

ALTER TABLE usuario ADD CONSTRAINT PK_Usuario
	PRIMARY KEY (id_usuario)
;

ALTER TABLE usuario ADD CONSTRAINT UQ_Usuario_nombreUsuario UNIQUE (nombre_usuario)
;

ALTER TABLE usuario ADD CONSTRAINT CK_Usuario_rol CHECK (rol IN ('veguero','capataz'))
;

/* Reglas de formato y de rango (las mismas que valida el programa en servicio.Validador) */

ALTER TABLE lote ADD CONSTRAINT CK_Lote_codigo CHECK (cod_lote ~ '^L-([0-9]{2}|[1-9][0-9]{2})$' AND cod_lote <> 'L-00')
;

ALTER TABLE casa_cura ADD CONSTRAINT CK_CasaCura_codigo CHECK (cod_casa ~ '^CC-([0-9]{2}|[1-9][0-9]{2})$' AND cod_casa <> 'CC-00')
;

ALTER TABLE recolector ADD CONSTRAINT CK_Recolector_codigo CHECK (cod_rec ~ '^R-([0-9]{2}|[1-9][0-9]{2})$' AND cod_rec <> 'R-00')
;

ALTER TABLE recolector ADD CONSTRAINT CK_Recolector_telefono CHECK (telefono IS NULL OR telefono ~ '^[0-9]{8}$')
;

/* Los nombres (recolector, lote, casa) no pueden llevar dígitos: !~ significa
   "NO cumple la expresión regular" y '[0-9]' es "contiene algún dígito".
   (La regla completa, solo letras, la aplica Validador en Java.) */
ALTER TABLE recolector ADD CONSTRAINT CK_Recolector_nombre CHECK (length(trim(nombre)) >= 5 AND nombre !~ '[0-9]')
;

ALTER TABLE lote ADD CONSTRAINT CK_Lote_nombre CHECK (length(trim(nombre)) >= 2 AND nombre !~ '[0-9]' AND length(trim(variedad)) >= 2)
;

ALTER TABLE lote ADD CONSTRAINT CK_Lote_areaMaxima CHECK (area <= 1000)
;

ALTER TABLE lote ADD CONSTRAINT CK_Lote_trasplante CHECK (fecha_trasplante >= DATE '2000-01-01')
;

ALTER TABLE casa_cura ADD CONSTRAINT CK_CasaCura_nombre CHECK (length(trim(nombre)) >= 2 AND nombre !~ '[0-9]')
;

ALTER TABLE casa_cura ADD CONSTRAINT CK_CasaCura_capacidadMaxima CHECK (capacidad <= 100000)
;

ALTER TABLE campana ADD CONSTRAINT CK_Campana_anio CHECK (anio BETWEEN 2025 AND 2100)
;

/* La campaña empieza en su año y dura como máximo un año */
ALTER TABLE campana ADD CONSTRAINT CK_Campana_inicioEnSuAnio CHECK (EXTRACT(YEAR FROM fecha_inicio) = anio)
;

ALTER TABLE campana ADD CONSTRAINT CK_Campana_duracion CHECK (fecha_fin <= fecha_inicio + INTERVAL '1 year')
;

ALTER TABLE campana ADD CONSTRAINT CK_Campana_precioMaximo CHECK (precio_cuje <= 10000)
;

ALTER TABLE corte ADD CONSTRAINT CK_Corte_hojasMaximo CHECK (cantidad_hojas <= 100000)
;

/* La capacidad de una casa de cura SÍ se puede modificar (por ejemplo, si la casa se amplía).
   La regla que importa la garantiza el CHECK CK_CasaCura_ocupacion: la capacidad nunca puede
   quedar por debajo de los cujes ocupados. */

DROP FUNCTION IF EXISTS fn_casa_capacidad_fija() CASCADE
;

/* Create Foreign Key Constraints */

ALTER TABLE corte ADD CONSTRAINT FK_Corte_Campana
	FOREIGN KEY (anio) REFERENCES campana (anio) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE corte ADD CONSTRAINT FK_Corte_CasaCura
	FOREIGN KEY (cod_casa) REFERENCES casa_cura (cod_casa) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE corte ADD CONSTRAINT FK_Corte_Lote
	FOREIGN KEY (cod_lote) REFERENCES lote (cod_lote) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE corte ADD CONSTRAINT FK_Corte_Usuario
	FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE corte ADD CONSTRAINT FK_Corte_Recolector
	FOREIGN KEY (cod_rec) REFERENCES recolector (cod_rec) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE pago ADD CONSTRAINT FK_Campana_Pago
	FOREIGN KEY (anio) REFERENCES campana (anio) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE pago ADD CONSTRAINT FK_Usuario_Pago
	FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE Restrict ON UPDATE No Action
;

ALTER TABLE pago ADD CONSTRAINT FK_Recolector_Pago
	FOREIGN KEY (cod_rec) REFERENCES recolector (cod_rec) ON DELETE Cascade ON UPDATE No Action
;
