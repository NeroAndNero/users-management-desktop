-- =====================================================================
-- CEA: Gestión de proyectos  |  DML con datos de prueba FICTICIOS
-- Ejecutar DESPUÉS de 01-ddl.sql. Para repetirlo, usa antes 03-reset.sql
-- =====================================================================
INSERT INTO EMPLEADO (DNI,Nombres,Apellidos,FechaNacimiento,Correo,FechaContratacion,TipoContrato,Activo,DNISupervisor) VALUES
('1001','Laura','Mendoza Ruiz','1985-03-14','laura.mendoza@empresa.test','2015-02-01','TIEMPO_COMPLETO',1,NULL),
('1002','Carlos','Pérez Gómez','1990-07-22','carlos.perez@empresa.test','2018-06-15','TIEMPO_COMPLETO',1,'1001'),
('1003','Andrea','Torres Díaz','1992-11-05','andrea.torres@empresa.test','2019-09-01','TIEMPO_COMPLETO',1,'1001'),
('1004','Miguel','Rojas Vega','1988-01-30','miguel.rojas@empresa.test','2017-03-20','MEDIO_TIEMPO',1,'1001'),
('1005','Sofía','Castro Núñez','1995-05-17','sofia.castro@empresa.test','2021-01-10','POR_PROYECTO',1,'1002'),
('1006','Juan','Herrera Paz','1993-09-09','juan.herrera@empresa.test','2020-08-03','TIEMPO_COMPLETO',1,'1002'),
('1007','Daniela','Ortiz Lara','1991-12-12','daniela.ortiz@empresa.test','2016-04-25','TIEMPO_COMPLETO',1,'1003'),
('1008','Pedro','Navarro Sol','1987-06-01','pedro.navarro@empresa.test','2014-10-13','TIEMPO_COMPLETO',0,'1001');

INSERT INTO EMPLEADO_TELEFONO (DNI,Telefono) VALUES
('1001','3001110001'),('1001','3001110002'),('1002','3002220001'),('1003','3003330001'),
('1004','3004440001'),('1005','3005550001'),('1006','3006660001'),('1007','3007770001');

INSERT INTO DESARROLLADOR (DNI,LenguajePrincipal) VALUES ('1002','Java'),('1005','Python'),('1006','JavaScript');
INSERT INTO ANALISTA (DNI) VALUES ('1003'),('1007');
INSERT INTO TESTER (DNI,TipoPruebas) VALUES ('1004','Automatizadas');

INSERT INTO PROYECTO (NombreEnClave,DenominacionComercial,FechaInicio,FechaFinalizacion,Estado,DNIPromotor) VALUES
('AURORA','Plataforma de ventas en línea','2026-01-15',NULL,'EN_CURSO','1001'),
('BORREGO','App móvil de entregas','2026-02-10',NULL,'EN_CURSO','1003'),
('CEIBA','Portal de recursos humanos','2025-03-01','2025-09-30','COMPLETADO','1001'),
('DELTA','Migración a la nube','2025-06-01','2025-12-15','COMPLETADO','1007');

INSERT INTO TAREA (CodigoTarea,Descripcion,Tipo,FechaInicioEstimada,FechaInicioReal,DuracionEstimada,Fase,NombreEnClave) VALUES
('T-001','Levantamiento de requisitos','ANALISIS','2026-01-15','2026-01-16',10,'INICIO','AURORA'),
('T-002','Diseño de la base de datos','DISENO','2026-01-27','2026-01-28',8,'DISENO','AURORA'),
('T-003','Implementación del carrito','DESARROLLO','2026-02-10',NULL,20,'CONSTRUCCION','AURORA'),
('T-004','Pruebas de integración','PRUEBAS','2026-03-15',NULL,7,'PRUEBAS','AURORA'),
('T-005','Prototipo de pantallas','DISENO','2026-02-10','2026-02-12',6,'DISENO','BORREGO'),
('T-006','Servicio de geolocalización','DESARROLLO','2026-02-20',NULL,15,'CONSTRUCCION','BORREGO'),
('T-007','Módulo de nómina','DESARROLLO','2025-03-10','2025-03-10',30,'CONSTRUCCION','CEIBA'),
('T-008','Plan de migración','ANALISIS','2025-06-01','2025-06-02',12,'INICIO','DELTA');

INSERT INTO ASIGNADO_A (DNI,CodigoTarea,TiempoDedicado) VALUES
('1003','T-001',40.00),('1007','T-001',24.50),('1002','T-002',30.00),
('1002','T-003',80.00),('1005','T-003',60.00),('1006','T-003',55.50),
('1004','T-004',28.00),('1003','T-005',20.00),('1006','T-006',45.00),
('1002','T-007',90.00),('1007','T-008',36.00);

INSERT INTO DOCUMENTO (CodigoDocumento,Descripcion,Tipo,CodigoTarea) VALUES
('DOC-001','Especificación de requisitos de ventas','ESPECIFICACION_REQUISITOS','T-001'),
('DOC-002','Casos de uso del carrito','ESPECIFICACION_REQUISITOS','T-001'),
('DOC-003','Modelo entidad-relación','DISENO_TECNICO','T-002'),
('DOC-004','Manual del carrito','MANUAL_USUARIO','T-003'),
('DOC-005','Prototipo de pantallas','DISENO_TECNICO','T-005'),
('DOC-006','Plan de migración','DISENO_TECNICO','T-008');

INSERT INTO VERSION_DOCUMENTO (CodigoDocumento,NumeroVersion,FechaVersion,DescripcionCambio,DNIResponsable) VALUES
('DOC-001',1,'2026-01-20','Versión inicial','1003'),
('DOC-001',2,'2026-01-25','Se agregan requisitos no funcionales','1007'),
('DOC-001',3,'2026-02-02','Corrección de alcance','1003'),
('DOC-002',1,'2026-01-22','Versión inicial','1007'),
('DOC-003',1,'2026-02-03','Primer modelo','1002'),
('DOC-003',2,'2026-02-09','Se agrega tabla de pedidos','1002'),
('DOC-004',1,'2026-03-01','Borrador del manual','1005'),
('DOC-005',1,'2026-02-18','Prototipo inicial','1003'),
('DOC-006',1,'2025-06-20','Versión inicial','1007');
