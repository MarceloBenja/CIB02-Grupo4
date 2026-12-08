# Casos de prueba de dos requisitos

Los casos de este documento se diseñaron con dos técnicas de caja negra, partición de equivalencia y análisis de valores límite, a partir del enunciado de cada requisito y sin mirar el código. Cada caso es una prueba JUnit 5 que se ejecuta sola:

- `src/test/java/edu/uni/modelo/ReglasCursoTest.java` (casos CC)
- `src/test/java/edu/uni/modelo/ReglasMatriculaTest.java` (casos CM)

Para ejecutarlas: `.\mvnw.cmd test`. GitHub Actions también las ejecuta en cada solicitud de cambios, porque el workflow "Compilar" corre `mvnw verify`.

Las reglas están en `ReglasCurso` y `ReglasMatricula` (paquete `edu.uni.modelo`), fuera de los controladores, para poder probarlas sin abrir la pantalla ni la base de datos.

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

## 3. Resultado de la ejecución

`.\mvnw.cmd verify` del 7 de diciembre de 2026: **46 pruebas, 0 fallos** (35 de `ReglasCursoTest` y 11 de `ReglasMatriculaTest`).

Para comprobar que los casos encuentran defectos, y no solo confirman que el código anda, se cambiaron a propósito dos comparaciones y se volvieron a ejecutar las pruebas:

| Cambio introducido | Casos que fallaron |
|---|---|
| En `ReglasCurso`, `valor <= maximo` por `valor < maximo` | CC-14 con 6 créditos y CC-15 con ciclo 10 |
| En `ReglasMatricula`, `total > LIMITE_CREDITOS` por `total >= LIMITE_CREDITOS` | CM-07 con 22 créditos |

Ningún caso de partición de equivalencia detectó esos dos errores: solo los de valores límite, que prueban justo la frontera. Después se restauró el código.

## 4. Lo que estas pruebas no cubren

- La pantalla de cursos y `CursoDAO`: no hay pruebas automáticas que usen SQL Server, porque GitHub Actions no tiene una base de datos. Se prueban a mano.
- HU-04.3 en la parte del periodo de matrícula, que depende de HU-09.
- HU-04.2, dos estudiantes que piden la última vacante al mismo tiempo: se resuelve en la base de datos con una transacción y no se puede probar con estas reglas.

Estos huecos están en el [registro de deuda técnica](Deuda_Tecnica.md).
