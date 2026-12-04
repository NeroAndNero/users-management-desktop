# users-menagement-desktop-hezagonal-ddd
Ejemplo de una aplicación Desktop que hace CRUDL y control de acceso de Usuarios, escrita en Java,  arquitectura Hexagonal y enfoque DDD, usando buenas practicas y Clean code
Este es un ejemplo de Proyecto Java con hexagonal para los alumnos de UdeC

## Project (CEA) — CRUDL con arquitectura hexagonal

Se añadió la entidad `Project` con CRUDL completo (listar, buscar, crear, actualizar, eliminar)
siguiendo la misma estructura que `User`. Persistencia: MySQL con JDBC (`ProjectRepositoryMySQL`);
existe además un adaptador en memoria (`ProjectRepositoryMemory`). Base de datos de prueba:
`database/backup_crud_usuarios.sql`.
Opciones del menú: 7 (listar), 8 (buscar), 9 (crear), 10 (actualizar), 11 (eliminar).

## CEA Gestión de proyectos — Reportes y notificaciones

Estudiante: [nombre completo] · Código: [código] · Grupo: [grupo]

Opción 12 del menú ("CEA reports"): ejecuta una de las 8 consultas del CEA contra la base MySQL
remota con JDBC (`PreparedStatement`, sin ORM), exporta el resultado a JSON, Excel o PDF
(patrón Strategy) y puede notificar por correo (SMTP, `EmailSenderPort`).

### Dónde está cada cosa
- Scripts SQL: `database/00-usuarios-proyectos.sql`, `01-ddl.sql`, `02-dml.sql`, `03-reset.sql`
- DER: `docs/der-cea-proyectos.png` · Modelo relacional: `docs/modelo-relacional-cea-proyectos.png`
- Puerto de salida: `application/report/port/ReportQueryPort.java`
- Adaptador JDBC: `infrastructure/adapter/report/jdbc/JdbcReportQueryAdapter.java`
- Estrategias de exportación: `infrastructure/adapter/report/export/`
- Notificación: `application/report/service/ReportNotificationService.java`

### Variables de entorno (no se suben al repositorio)
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `SMTP_HOST`, `SMTP_PORT`,
`SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_FROM_ADDRESS`, `SMTP_FROM_NAME`.
Opcional (solo para provocar un fallo de BD en pruebas): `REPORT_DB_HOST`.
Las credenciales de prueba para el docente se entregan por [canal indicado por el docente].

### Cómo ejecutar
```bash
source ~/cea-env.sh
mvn -q compile exec:java -Dexec.mainClass=com.jcaa.usersmanagement.Main
```

### Consultas implementadas
| Código | Enunciado original | Filtros | Resultado esperado con los datos de prueba |
|---|---|---|---|
| Q1 | Proyectos en curso | — | 2 filas: BORREGO, AURORA |
| Q2 | Tareas de un proyecto | nombre en clave | AURORA: 4 tareas |
| Q3 | Empleados de una tarea | nombre en clave, código de tarea | AURORA, T-001: 2 empleados |
| Q4 | Documentos de una tarea | nombre en clave, código de tarea | AURORA, T-001: DOC-001 y DOC-002 |
| Q5 | Versiones de un documento | código de tarea, código de documento | T-001, DOC-001: 3 versiones |
| Q6 | Empleados por rol en un proyecto | nombre en clave, rol | AURORA, DESARROLLADOR: 3 empleados |
| Q7 | Proyectos completados en un rango | fecha desde, fecha hasta | 2025-01-01 a 2025-12-31: CEIBA y DELTA |
| Q8 | Carga de trabajo por empleado | — | 7 empleados activos; Carlos Pérez: 3 tareas, 200 h |

### Manejo de fallos
- Base remota no disponible: se muestra `FALLO DE BASE DE DATOS` y se vuelve al menú.
- Correo no disponible: el archivo exportado se conserva y se muestran por separado
  `EXPORTACIÓN` y `NOTIFICACIÓN`.

### Pruebas
```bash
mvn test
```
