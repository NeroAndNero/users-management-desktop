-- =====================================================================
-- CEA: Gestión de proyectos de una empresa  |  DDL (MySQL 8 / TiDB)
-- Coincide con el DER y el modelo relacional de docs/
-- =====================================================================
CREATE TABLE IF NOT EXISTS EMPLEADO (
  DNI               VARCHAR(15)  NOT NULL,
  Nombres           VARCHAR(80)  NOT NULL,
  Apellidos         VARCHAR(80)  NOT NULL,
  FechaNacimiento   DATE         NOT NULL,
  Correo            VARCHAR(120) NOT NULL,
  FechaContratacion DATE         NOT NULL,
  TipoContrato      VARCHAR(30)  NOT NULL,
  Activo            TINYINT(1)   NOT NULL DEFAULT 1,
  DNISupervisor     VARCHAR(15)  NULL,
  PRIMARY KEY (DNI),
  UNIQUE KEY uq_empleado_correo (Correo),
  CONSTRAINT fk_empleado_supervisor FOREIGN KEY (DNISupervisor) REFERENCES EMPLEADO (DNI)
);

CREATE TABLE IF NOT EXISTS EMPLEADO_TELEFONO (
  DNI      VARCHAR(15) NOT NULL,
  Telefono VARCHAR(20) NOT NULL,
  PRIMARY KEY (DNI, Telefono),
  CONSTRAINT fk_telefono_empleado FOREIGN KEY (DNI) REFERENCES EMPLEADO (DNI)
);

CREATE TABLE IF NOT EXISTS DESARROLLADOR (
  DNI               VARCHAR(15) NOT NULL,
  LenguajePrincipal VARCHAR(40) NOT NULL,
  PRIMARY KEY (DNI),
  CONSTRAINT fk_desarrollador_empleado FOREIGN KEY (DNI) REFERENCES EMPLEADO (DNI)
);

CREATE TABLE IF NOT EXISTS ANALISTA (
  DNI VARCHAR(15) NOT NULL,
  PRIMARY KEY (DNI),
  CONSTRAINT fk_analista_empleado FOREIGN KEY (DNI) REFERENCES EMPLEADO (DNI)
);

CREATE TABLE IF NOT EXISTS TESTER (
  DNI         VARCHAR(15) NOT NULL,
  TipoPruebas VARCHAR(40) NOT NULL,
  PRIMARY KEY (DNI),
  CONSTRAINT fk_tester_empleado FOREIGN KEY (DNI) REFERENCES EMPLEADO (DNI)
);

CREATE TABLE IF NOT EXISTS PROYECTO (
  NombreEnClave         VARCHAR(40)  NOT NULL,
  DenominacionComercial VARCHAR(120) NOT NULL,
  FechaInicio           DATE         NOT NULL,
  FechaFinalizacion     DATE         NULL,
  Estado                VARCHAR(20)  NOT NULL,
  DNIPromotor           VARCHAR(15)  NOT NULL,
  PRIMARY KEY (NombreEnClave),
  CONSTRAINT fk_proyecto_promotor FOREIGN KEY (DNIPromotor) REFERENCES EMPLEADO (DNI)
);

CREATE TABLE IF NOT EXISTS TAREA (
  CodigoTarea         VARCHAR(20)  NOT NULL,
  Descripcion         VARCHAR(200) NOT NULL,
  Tipo                VARCHAR(40)  NOT NULL,
  FechaInicioEstimada DATE         NOT NULL,
  FechaInicioReal     DATE         NULL,
  DuracionEstimada    INT          NOT NULL,   -- en días
  Fase                VARCHAR(40)  NOT NULL,
  NombreEnClave       VARCHAR(40)  NOT NULL,
  PRIMARY KEY (CodigoTarea),
  CONSTRAINT fk_tarea_proyecto FOREIGN KEY (NombreEnClave) REFERENCES PROYECTO (NombreEnClave)
);

CREATE TABLE IF NOT EXISTS ASIGNADO_A (
  DNI            VARCHAR(15)  NOT NULL,
  CodigoTarea    VARCHAR(20)  NOT NULL,
  TiempoDedicado DECIMAL(6,2) NOT NULL,        -- en horas
  PRIMARY KEY (DNI, CodigoTarea),
  CONSTRAINT fk_asignado_empleado FOREIGN KEY (DNI) REFERENCES EMPLEADO (DNI),
  CONSTRAINT fk_asignado_tarea FOREIGN KEY (CodigoTarea) REFERENCES TAREA (CodigoTarea)
);

CREATE TABLE IF NOT EXISTS DOCUMENTO (
  CodigoDocumento VARCHAR(20)  NOT NULL,
  Descripcion     VARCHAR(200) NOT NULL,
  Tipo            VARCHAR(40)  NOT NULL,
  CodigoTarea     VARCHAR(20)  NOT NULL,
  PRIMARY KEY (CodigoDocumento),
  CONSTRAINT fk_documento_tarea FOREIGN KEY (CodigoTarea) REFERENCES TAREA (CodigoTarea)
);

CREATE TABLE IF NOT EXISTS VERSION_DOCUMENTO (
  CodigoDocumento   VARCHAR(20)  NOT NULL,
  NumeroVersion     INT          NOT NULL,
  FechaVersion      DATE         NOT NULL,
  DescripcionCambio VARCHAR(200) NOT NULL,
  DNIResponsable    VARCHAR(15)  NOT NULL,
  PRIMARY KEY (CodigoDocumento, NumeroVersion),
  CONSTRAINT fk_version_documento FOREIGN KEY (CodigoDocumento) REFERENCES DOCUMENTO (CodigoDocumento) ON DELETE CASCADE,
  CONSTRAINT fk_version_responsable FOREIGN KEY (DNIResponsable) REFERENCES EMPLEADO (DNI)
);
