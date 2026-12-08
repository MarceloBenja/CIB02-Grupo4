# Respaldo de la base de datos

Esta carpeta guarda la base de datos `UNI_Matricula` del proyecto, como exige la entrega final de la Semana 15:

- `UNI_Matricula.bak`: copia de seguridad completa de la base final que usa la aplicación.
- Scripts `.sql` para crear la misma base desde cero.

## El respaldo `UNI_Matricula.bak`

| Dato | Valor |
|---|---|
| Tipo | Respaldo completo nativo de SQL Server (`BACKUP DATABASE` con `COPY_ONLY` y `CHECKSUM`) |
| Fecha | 8 de diciembre de 2026 |
| Generado con | SQL Server 2025 Express (versión 17.0), instancia `SQLEXPRESS` |
| Tamaño | 4,55 MB, dentro del límite de 100 MB de GitHub |
| Archivos lógicos | `UNI_Matricula` (datos) y `UNI_Matricula_log` (registro de transacciones) |
| Contenido | Las 7 tablas con sus restricciones e índices, y los datos de ejemplo del periodo 2026-2: 7 cursos, 9 secciones con 18 horarios, 8 docentes, 8 estudiantes, 17 matrículas y los 4 usuarios de prueba. Es el mismo contenido que dejan los scripts 01 a 05. |
| SHA-256 | `5E6141690947F2E5F712F3B87FB52B1C646C9B36BADAC3E3C056819BB9233526` |

**Cómo se comprobó.** El 8 de diciembre:

- `RESTORE VERIFYONLY` validó la suma de comprobación del archivo.
- El respaldo se restauró en una base aparte y `DBCC CHECKDB` no encontró errores.
- La base restaurada tiene los mismos datos y los mismos 58 objetos (tablas, restricciones e índices) que la original.
- Las 64 pruebas del proyecto, incluidas las 5 de integración, pasaron contra la base restaurada.

**Versión de SQL Server.** SQL Server no restaura un respaldo en una versión anterior a la que lo generó. Este `.bak` se restaura en SQL Server 2025 o posterior. En SQL Server 2022 o anteriores, cree la base con los scripts (sección siguiente), que dejan exactamente el mismo contenido.

### Restaurar en SQL Server Management Studio

1. Copie `UNI_Matricula.bak` a la carpeta `Backup` de la instancia, por ejemplo `C:\Program Files\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQL\Backup`. Quien abre el archivo es el servicio de SQL Server, no su usuario de Windows; desde la carpeta del repositorio la restauración suele fallar con el error 5 (acceso denegado).
2. En el Explorador de objetos, clic derecho en *Bases de datos* (*Databases*) y *Restaurar base de datos* (*Restore Database*).
3. Elija *Dispositivo* (*Device*), pulse el botón *...*, luego *Agregar* (*Add*) y seleccione el archivo.
4. Compruebe que la base de destino sea `UNI_Matricula` y pulse *Aceptar*.

Si la instancia ya tiene una base `UNI_Matricula`, marque en la página *Opciones* la casilla *Sobrescribir la base de datos existente (WITH REPLACE)*. Tenga en cuenta que reemplaza la base completa.

### Restaurar con T-SQL

```sql
DECLARE @bak   nvarchar(260) = N'C:\Program Files\Microsoft SQL Server\MSSQL17.SQLEXPRESS\MSSQL\Backup\UNI_Matricula.bak';
DECLARE @datos nvarchar(260) = CAST(SERVERPROPERTY('InstanceDefaultDataPath') AS nvarchar(200));
DECLARE @mdf   nvarchar(260) = @datos + N'UNI_Matricula.mdf';
DECLARE @ldf   nvarchar(260) = @datos + N'UNI_Matricula_log.ldf';

RESTORE DATABASE UNI_Matricula FROM DISK = @bak
    WITH MOVE N'UNI_Matricula' TO @mdf,
         MOVE N'UNI_Matricula_log' TO @ldf,
         CHECKSUM, RECOVERY;
```

Cambie `@bak` si copió el archivo a otra carpeta. `MOVE` deja los archivos en la carpeta de datos de su instancia, aunque sea distinta de la del equipo donde se generó el respaldo.

La base no tiene usuarios propios, así que no quedan usuarios huérfanos al restaurarla en otra computadora. La aplicación se conecta con el inicio de sesión que indique `db.properties`.

## Crear la base desde cero

Ejecute los scripts en este orden. Cada uno se puede repetir sin error: solo crea o inserta lo que todavía no existe.

| Orden | Script | Qué hace |
|---|---|---|
| 1 | `01_crear_base.sql` | Crea la base `UNI_Matricula` y la tabla `Curso`. |
| 2 | `02_tablas_matricula.sql` | Crea las tablas `Docente`, `Estudiante`, `Seccion`, `Horario` y `Matricula`, con sus reglas de negocio. |
| 3 | `03_datos_ejemplo.sql` | Carga datos de ejemplo del periodo 2026-2: los mismos cursos y secciones del prototipo web, con personas ficticias. |
| 4 | `04_consultas.sql` | Prueba la matrícula con control de vacantes y ejecuta las consultas principales del sistema. |
| 5 | `05_usuarios.sql` | Crea la tabla `Usuario` para el inicio de sesión y cuatro usuarios de prueba, uno por rol. |

**Usuarios de prueba** (solo para la base de ejemplo): `admin`, `registros`, `jramos` (docente) y `20261001A` (estudiante), todos con la contraseña `Matricula2026`.

**En SQL Server Management Studio:** abra cada archivo con *File > Open > File* y ejecútelo completo con F5.

**Desde la terminal**, con autenticación de Windows y la instancia `SQLEXPRESS` (los scripts están en UTF-8):

```
sqlcmd -S .\SQLEXPRESS -E -C -I -f 65001 -i 01_crear_base.sql
```

Repita el comando con los otros cuatro scripts, en orden.

## Tablas y reglas

```mermaid
erDiagram
    Curso ||--o{ Seccion : "se dicta en"
    Docente ||--o{ Seccion : "dicta"
    Seccion ||--o{ Horario : "tiene"
    Seccion ||--o{ Matricula : "recibe"
    Estudiante ||--o{ Matricula : "registra"
```

| Regla de negocio | Cómo la garantiza la base |
|---|---|
| Nunca hay sobrecupo (RF-01) | `CK_Seccion_vacantes`: las vacantes están siempre entre 0 y la capacidad. |
| Un estudiante no se matricula dos veces en la misma sección | Índice único `UX_Matricula_activa` sobre las matrículas activas. Una matrícula anulada no impide volver a matricularse. |
| Una matrícula anulada conserva su historial (RF-04) | `Matricula.estado` cambia a `ANULADA`; la fila no se borra. |
| No se repiten códigos ni correos | `UQ_Estudiante_codigo`, `UQ_Estudiante_correo`, `UQ_Docente_correo` y `UQ_Curso_codigo`. |
| Cada curso tiene una sola sección con la misma letra en un periodo | `UQ_Seccion_curso_periodo_letra`. |
| El código de estudiante tiene el formato UNI | `CK_Estudiante_codigo`: 8 dígitos y una letra. |
| Una clase termina después de empezar | `CK_Horario_horas`. |
| No se borra un curso que ya tiene secciones | Clave foránea `FK_Seccion_Curso`. |
| Ninguna contraseña se guarda (RNF-02) | `Usuario` guarda solo la sal y la derivación PBKDF2-HMAC-SHA256 de cada contraseña. |
