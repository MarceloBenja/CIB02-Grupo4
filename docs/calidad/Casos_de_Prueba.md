# Casos de prueba de tres requisitos

Los casos de las secciones 1 a 3 se diseñaron con dos técnicas de caja negra, partición de equivalencia y análisis de valores límite, a partir del enunciado de cada requisito y sin mirar el código. Cada caso es una prueba JUnit 5 que se ejecuta sola:

- `src/test/java/edu/uni/modelo/ReglasCursoTest.java` (casos CC)
- `src/test/java/edu/uni/modelo/ReglasMatriculaTest.java` (casos CM)
- `src/test/java/edu/uni/modelo/FiltroOfertaTest.java` (casos CF)
- `src/test/java/edu/uni/datos/MatriculaDAOTest.java` (casos IT, con SQL Server; sección 4)

Para ejecutarlas: `.\mvnw.cmd test`. GitHub Actions también las ejecuta en cada solicitud de cambios, porque el workflow "Compilar" corre `mvnw verify`. Los casos IT necesitan `db.properties` y una base `UNI_Matricula`. Donde no existen, como en GitHub Actions, no se ejecutan, y Maven informa `MatriculaDAOTest` con 0 pruebas.

Las reglas están en `ReglasCurso`, `ReglasMatricula` y `FiltroOferta` (paquete `edu.uni.modelo`), fuera de los controladores, para poder probarlas sin abrir la pantalla ni la base de datos.

## 1. HU-02 (CU-07): registrar un curso de la oferta

**Requisito.** Un curso se guarda solo si tiene código de 1 a 10 caracteres y nombre de 1 a 100 (sin contar los espacios de los extremos), créditos enteros de 1 a 6 y ciclo entero de 1 a 10. Los rangos son los de las restricciones `CK_Curso_creditos` y `CK_Curso_ciclo` de `db-backup/01_crear_base.sql`.

### Clases de equivalencia

| Campo | Clases válidas | Clases inválidas |
|---|---|---|
| Código | V1: de 1 a 10 caracteres | I1: vacío o solo espacios. I2: más de 10 caracteres |
| Nombre | V2: de 1 a 100 caracteres | I3: vacío. I4: más de 100 caracteres |
| Créditos | V3: entero de 1 a 6 | I5: entero menor que 1. I6: entero mayor que 6. I7: no es un entero |
| Ciclo | V4: entero de 1 a 10 | I8: entero menor que 1. I9: entero mayor que 10. I10: no es un entero |

### Casos por partición de equivalencia

Cada caso parte de un curso válido (código `CIB02`, nombre `Ingeniería de Software`, 3 créditos, ciclo 6) y cambia un solo campo, para que una clase inválida no tape a otra.

| Caso | Clases | Dato que cambia | Resultado esperado | Obtenido |
|---|---|---|---|---|
| CC-01 | V1, V2, V3, V4 | Ninguno | Se acepta | Pasa |
| CC-02 | I1 | Código `"   "` | "El código y el nombre son obligatorios." | Pasa |
| CC-03 | I2 | Código de 15 caracteres | "El código admite hasta 10 caracteres y el nombre hasta 100." | Pasa |
| CC-04 | I3 | Nombre vacío | "El código y el nombre son obligatorios." | Pasa |
| CC-05 | I4 | Nombre de 150 caracteres | "El código admite hasta 10 caracteres y el nombre hasta 100." | Pasa |
| CC-06 | I5 | Créditos `-2` | "Los créditos deben ser un número entero de 1 a 6." | Pasa |
| CC-07 | I6 | Créditos `9` | "Los créditos deben ser un número entero de 1 a 6." | Pasa |
| CC-08 | I7 | Créditos `tres` | "Los créditos deben ser un número entero de 1 a 6." | Pasa |
| CC-09 | I8 | Ciclo `-3` | "El ciclo debe ser un número entero de 1 a 10." | Pasa |
| CC-10 | I9 | Ciclo `15` | "El ciclo debe ser un número entero de 1 a 10." | Pasa |
| CC-11 | I10 | Ciclo `2.5` | "El ciclo debe ser un número entero de 1 a 10." | Pasa |

### Casos por valores límite

En cada frontera se prueban el valor de la frontera y sus dos vecinos.

| Caso | Variable | Valores probados | Resultado esperado | Obtenido |
|---|---|---|---|---|
| CC-12 | Largo del código | 0, 1, 2, 9, 10, 11 | 0: obligatorio. De 1 a 10: se acepta. 11: mensaje de longitud | 6 de 6 pasan |
| CC-13 | Largo del nombre | 0, 1, 2, 99, 100, 101 | 0: obligatorio. De 1 a 100: se acepta. 101: mensaje de longitud | 6 de 6 pasan |
| CC-14 | Créditos | 0, 1, 2, 5, 6, 7 | 0 y 7: mensaje de créditos. De 1 a 6: se acepta | 6 de 6 pasan |
| CC-15 | Ciclo | 0, 1, 2, 9, 10, 11 | 0 y 11: mensaje de ciclo. De 1 a 10: se acepta | 6 de 6 pasan |

## 2. RF-01, HU-04.1 y HU-04.3: confirmar una matrícula

**Requisito.** La matrícula de un estudiante en una sección se acepta solo si la sección tiene al menos una vacante (RF-01, HU-04.1) y si los créditos de sus matrículas activas del periodo más los del curso no pasan del límite (HU-04.3). Si no hay vacantes, se rechaza con un mensaje claro; si pasa el límite, se rechaza indicando el total.

El límite es de 22 créditos por periodo. Es un valor fijo en `ReglasMatricula.LIMITE_CREDITOS` hasta que exista la configuración del periodo (HU-09).

### Clases de equivalencia

| Variable | Clases válidas | Clases inválidas |
|---|---|---|
| Vacantes de la sección | V5: 1 o más | I11: 0 (la base no admite negativas por `CK_Seccion_vacantes`) |
| Créditos activos más créditos del curso | V6: 22 o menos | I12: más de 22 |

### Casos por partición de equivalencia

| Caso | Clases | Vacantes | Créditos activos | Créditos del curso | Resultado esperado | Obtenido |
|---|---|---|---|---|---|---|
| CM-01 | V5, V6 | 15 | 12 | 4 | Se acepta (total 16) | Pasa |
| CM-02 | I11, V6 | 0 | 12 | 4 | "La sección no tiene vacantes." | Pasa |
| CM-03 | V5, I12 | 15 | 20 | 5 | "Con este curso la matrícula suma 25 créditos y el límite del periodo es 22." | Pasa |
| CM-04 | I11, I12 | 0 | 20 | 5 | "La sección no tiene vacantes." (las vacantes se revisan primero) | Pasa |
| CM-05 | V5, V6 | 15 | 0 | 6 | Se acepta: primera matrícula del periodo | Pasa |

### Casos por valores límite

| Caso | Variable | Valores probados | Resultado esperado | Obtenido |
|---|---|---|---|---|
| CM-06 | Vacantes (12 + 4 créditos) | 0, 1, 2 | 0: sin vacantes. 1 y 2: se acepta | 3 de 3 pasan |
| CM-07 | Total de créditos (10 vacantes) | 21, 22, 23 | 21 y 22: se acepta. 23: mensaje con el total | 3 de 3 pasan |

## 3. HU-03 (CU-01): consultar la oferta académica

**Requisito.** La consulta lista las secciones del periodo con curso, ciclo, créditos, docente, horario y vacantes. Se puede filtrar por ciclo, buscar por una parte del código o del nombre del curso y ver solo las secciones con vacantes; los tres filtros se combinan. La búsqueda no distingue mayúsculas ni tildes y no toma en cuenta los espacios de los extremos. Las secciones sin vacantes se ven en gris.

Las pruebas usan las 9 secciones de los datos de ejemplo del periodo 2026-2 (`db-backup/03_datos_ejemplo.sql`), con su código, nombre, ciclo y vacantes. Dos de ellas no tienen vacantes: BMA01 B y BMA02 A.

### Clases de equivalencia

En una consulta ningún dato es inválido: cualquier combinación de filtros se acepta. Las clases separan los datos que la consulta debe tratar de forma distinta.

| Filtro | Clases |
|---|---|
| Ciclo | F1: sin elegir (todos). F2: un ciclo con secciones. F3: un ciclo sin secciones |
| Texto buscado | F4: vacío o solo espacios (no filtra). F5: parte del código, en cualquier mayúscula. F6: parte del nombre, con o sin tildes. F7: con espacios en los extremos. F8: no aparece en ningún curso |
| Solo con vacantes | F9: sin marcar. F10: marcado |

### Casos por partición de equivalencia

| Caso | Clases | Filtros | Secciones esperadas | Obtenido |
|---|---|---|---|---|
| CF-01 | F1, F4, F9 | Ninguno | Las 9 | Pasa |
| CF-02 | F2 | Ciclo 2 | BFI01 A y BMA02 A | Pasa |
| CF-03 | F3 | Ciclo 5 | Ninguna | Pasa |
| CF-04 | F5 | Texto `ee3` | EE306 A y EE306 B | Pasa |
| CF-05 | F6 | Texto `calculo` | BMA01 A, BMA01 B y BMA02 A | Pasa |
| CF-06 | F7 | Texto `"  física  "` | BFI01 A | Pasa |
| CF-07 | F8 | Texto `química` | Ninguna | Pasa |
| CF-08 | F10 | Solo con vacantes | Las 7 que tienen vacantes | Pasa |
| CF-09 | F2, F6, F10 | Ciclo 1, texto `cálculo` y solo con vacantes | BMA01 A | Pasa |
| CF-10 | F2, F4 | Ciclo 8 y texto `"   "` | CIB02 A y EE458 A | Pasa |

### Casos por valores límite

| Caso | Variable | Valores probados | Resultado esperado | Obtenido |
|---|---|---|---|---|
| CF-11 | Vacantes, con "solo con vacantes" marcado | 0, 1, 2 | 0: la sección no aparece. 1 y 2: aparece | 3 de 3 pasan |

## 4. Pruebas de integración de la matrícula con SQL Server

Las reglas de la sección 2 no prueban lo que pasa en la base de datos: que la vacante se descuente, que no quede nada registrado si la matrícula se rechaza, ni qué pasa con dos pedidos al mismo tiempo. Eso lo prueban los casos IT, que llaman a `MatriculaDAO.matricular` contra SQL Server.

Cada ejecución crea sus propios datos en el periodo 2099-1 (cursos `ZIT01` a `ZIT07` y estudiantes `99990001Z` a `99990006Z`) y los borra al terminar, así que no cambia los datos de ejemplo.

| Caso | Requisito | Situación | Resultado esperado | Obtenido |
|---|---|---|---|---|
| IT-01 | HU-04.1, RF-01 | Estudiante sin matrículas, sección con 5 vacantes | Se registra; la sección queda con una vacante menos y la matrícula aparece entre las activas | Pasa |
| IT-02 | HU-04.1 | El mismo estudiante pide otra vez el mismo curso | "El estudiante ya está matriculado en ZIT01, sección A."; las vacantes no cambian | Pasa |
| IT-03 | HU-04.2, RNF-07 | Dos estudiantes piden a la vez la última vacante (dos hilos que salen juntos) | Uno se registra y el otro recibe "La sección no tiene vacantes."; la sección queda con 0 vacantes y 1 matrícula | Pasa |
| IT-04 | HU-04.1 | Sección con 0 vacantes | "La sección no tiene vacantes."; no se registra nada | Pasa |
| IT-05 | HU-04.3 | Estudiante con 18 créditos pide un curso de 5 y después uno de 4 | 23 créditos: se rechaza con el total y no descuenta la vacante. 22 créditos: se registra | Pasa |

La matrícula es una sola transacción que bloquea primero la fila del estudiante y después la de la sección, así que dos pedidos por la última vacante se atienden uno detrás del otro. Además, el `UPDATE` solo descuenta si `vacantes > 0`, y la restricción `CK_Seccion_vacantes` impide vacantes negativas.

## 5. Pruebas de aceptación en la aplicación

Se ejecutaron a mano con la aplicación empaquetada (`.jar`) y los datos de ejemplo: CA-01 a CA-06 el 7 de diciembre de 2026 y CA-07 a CA-10 el 8. Al terminar se borraron las dos matrículas de prueba y se devolvieron sus vacantes; la consulta de la oferta solo lee, así que no cambió nada.

| Caso | Usuario | Pasos | Resultado esperado | Obtenido | Evidencia |
|---|---|---|---|---|---|
| CA-01 | `20261001A` (estudiante) | Matrícula, Registrar matrícula | Su código aparece fijo y sin botón Buscar; se ven la oferta 2026-2, sus 2 cursos y 8 de 22 créditos | Igual al esperado | [captura](capturas/Matricula_Estudiante.png) |
| CA-02 | `20261001A` | Elegir BFI01 A (17 vacantes) y matricular | Pide confirmar con el curso y los créditos; al aceptar, BFI01 A queda con 16 vacantes y la estudiante con 13 créditos | Igual al esperado | [confirmación](capturas/Matricula_Confirmar.png) |
| CA-03 | `20261001A` | Elegir BMA02 A (sin vacantes) y matricular | "No se registró la matrícula... La sección no tiene vacantes." | Igual al esperado | [captura](capturas/Matricula_Sin_Vacantes.png) |
| CA-04 | `20261001A` | Elegir otra vez BFI01 A | "El estudiante ya está matriculado en BFI01, sección A." | Igual al esperado | [captura](capturas/Matricula_Repetida.png) |
| CA-05 | `20261001A` | Elegir EE306 B y matricular | "Matrícula registrada en EE306 Circuitos Eléctricos I, sección B."; 17 de 22 créditos | Igual al esperado | [aviso](capturas/Matricula_Registrada_Aviso.png), [pantalla](capturas/Matricula_Registrada.png) |
| CA-06 | `registros` | Escribir `20252003c` y pulsar Enter | El código pasa a mayúsculas y aparecen Ccori Medina, Valeria, sus 2 cursos y 10 de 22 créditos | Igual al esperado | [captura](capturas/Matricula_Registros.png) |
| CA-07 | `20261001A` | Oferta académica, Consultar oferta | Las 9 secciones del periodo 2026-2 con docente, horario y vacantes; BMA01 B y BMA02 A, sin vacantes, en gris; "9 de 9 secciones" | Igual al esperado | [captura](capturas/Oferta_Todas.png) |
| CA-08 | `20261001A` | Escribir `calculo` y marcar "Solo secciones con vacantes" | Con el texto quedan las 3 secciones de Cálculo; al marcar la casilla queda solo BMA01 A y "1 de 9 secciones" | Igual al esperado | [captura](capturas/Oferta_Buscar_Vacantes.png) |
| CA-09 | `20261001A` | Quitar filtros y elegir el ciclo 4 | Los filtros vuelven a su valor inicial y quedan EE306 A y EE306 B | Igual al esperado | [captura](capturas/Oferta_Ciclo.png) |
| CA-10 | `20261001A` | Con el ciclo 4, escribir `quimica` | "Ninguna sección cumple los filtros elegidos" y "0 de 9 secciones" | Igual al esperado | [captura](capturas/Oferta_Sin_Resultados.png) |

## 6. Resultado de la ejecución

`.\mvnw.cmd clean verify` del 8 de diciembre de 2026, en una computadora con SQL Server: **64 pruebas, 0 fallos** (35 de `ReglasCursoTest`, 11 de `ReglasMatriculaTest`, 13 de `FiltroOfertaTest` y 5 de `MatriculaDAOTest`). En GitHub Actions, la solicitud #15 corrió las 59 que no usan la base (`Tests run: 59, Failures: 0`) y `MatriculaDAOTest` aparece con 0 pruebas, porque se detiene antes de crear sus datos.

Para comprobar que los casos encuentran defectos, y no solo confirman que el código anda, se cambió a propósito el código y se volvieron a ejecutar las pruebas:

| Cambio introducido | Casos que fallaron |
|---|---|
| En `ReglasCurso`, `valor <= maximo` por `valor < maximo` | CC-14 con 6 créditos y CC-15 con ciclo 10 |
| En `ReglasMatricula`, `total > LIMITE_CREDITOS` por `total >= LIMITE_CREDITOS` | CM-07 con 22 créditos |
| En `MatriculaDAO`, sin el bloqueo de la sección y sin la condición `vacantes > 0` | IT-03: el segundo pedido intentó dejar la sección en -1 vacantes y SQL Server lo rechazó por `CK_Seccion_vacantes` |
| En `FiltroOferta`, `vacantes() <= 0` por `vacantes() < 0` | CF-08, CF-09 y CF-11 con 0 vacantes |

Ningún caso de partición de equivalencia detectó los dos primeros errores: solo los de valores límite, que prueban justo la frontera. El tercero muestra que, sin los controles del código, solo la restricción de la base evita el sobrecupo. En el cuarto también fallan dos casos de partición, porque los datos de ejemplo tienen secciones con 0 vacantes, que es justo la frontera. Después de cada cambio se restauró el código.

## 7. Lo que estas pruebas no cubren

- La pantalla de cursos y `CursoDAO`: se prueban a mano.
- La pantalla de la consulta de la oferta y `OfertaDAO`: los filtros se prueban en `FiltroOfertaTest` y la pantalla, a mano (CA-07 a CA-10).
- Las pruebas de integración no corren en GitHub Actions, porque el workflow no tiene SQL Server. Corren en cada computadora del equipo que tenga la base.
- HU-04.3 en la parte del periodo de matrícula, que depende de HU-09.

Estos huecos están en el [registro de deuda técnica](Deuda_Tecnica.md).
