# Diseño: diagramas UML y especificación de los casos de uso

Los ocho diagramas están en el proyecto de Visual Paradigm [`SistemaMatriculaUniversitaria.vpp`](../SistemaMatriculaUniversitaria.vpp) y exportados en la carpeta [`uml`](../uml). Cubren los siete tipos que pide la entrega final; el de secuencia se hizo para los dos casos de uso que escriben en la base. Todos describen el alcance construido en la versión 1.0: consultar la oferta (CU-01), registrar la matrícula (CU-02) y registrar los cursos de la oferta (CU-07). Lo que el negocio hace y el sistema todavía no, como la anulación o la constancia, aparece solo en el diagrama de negocio y en el plan de mantenimiento.

## 1. Diagrama de paquetes

![Diagrama de paquetes](../uml/Paquetes_Sistema_Matricula.png)

Organización del código Java en paquetes, según el patrón MVC:

- `edu.uni` arranca la aplicación (`App` y `Launcher`) y solo depende de los controladores.
- `edu.uni.controlador` carga las vistas de `edu.uni.vista` (cinco archivos FXML y la hoja `oferta.css`) y usa los DAO de `edu.uni.datos` y las clases de `edu.uni.modelo`.
- `edu.uni.datos` solo depende del modelo.
- `edu.uni.modelo` no depende de ningún otro paquete del proyecto. Por eso las reglas de negocio (`ReglasCurso`, `ReglasMatricula` y `FiltroOferta`) se prueban sin abrir pantallas ni la base de datos.
- `edu.uni.demo` guarda `MainHerencia`, el programa de consola que muestra la herencia entre `Persona`, `Estudiante` y `Docente`.

Las bibliotecas externas no se dibujan. JavaFX la usan `App`, los controladores y dos clases atadas a la tabla de cursos (`Curso` y `CursoDAO`, deuda DT-07); `java.sql` y el controlador `mssql-jdbc` los usa solo `edu.uni.datos`.

## 2. Diagrama de casos de uso de negocio

![Diagrama de casos de uso de negocio](../uml/Negocio_Matricula_Universitaria.png)

Procesos del negocio de matrícula de la FIEE, con o sin sistema. El ingresante y el estudiante se matriculan, y la matrícula incluye verificar vacantes y cruces de horario; el estudiante también anula matrículas, pide constancias y participa en la oferta de cursos del periodo. El responsable de registros académicos y el docente son trabajadores del negocio: el responsable atiende los cuatro procesos y el docente participa en la oferta de cursos. Es el contexto del sistema: la versión 1.0 automatiza la matrícula y la oferta de cursos (diagrama siguiente), y el resto de los procesos queda en el plan de mantenimiento.

## 3. Diagrama de casos de uso del sistema

![Diagrama de casos de uso del sistema](../uml/Casos_de_Uso_Sistema_Matricula.png)

Los tres casos de uso que la aplicación ya cumple. Todos los usuarios consultan la oferta; el estudiante se matricula a sí mismo y el responsable de registros matricula a cualquier estudiante y registra los cursos. El administrador hereda los casos de uso del responsable (generalización), igual que en la aplicación, donde los dos roles ven las mismas opciones. Antes de usar cualquiera de ellos el usuario inicia sesión (HU-01); no se dibuja como caso de uso porque no le da al actor un resultado por sí mismo.

### Especificación de los casos de uso

| CU-01 | Consultar oferta académica |
|---|---|
| **Identificador y nombre** | CU-01 · Consultar oferta académica (HU-03) |
| **Actor principal** | Estudiante. También la usan el docente, el responsable de registros y el administrador. |
| **Precondición** | El usuario inició sesión y la base tiene la oferta del periodo 2026-2. |
| **Flujo básico** | 1. El usuario elige Oferta académica, Consultar oferta.<br>2. El sistema muestra las secciones del periodo con código, curso, ciclo, créditos, sección, docente, horario y vacantes, con las secciones sin vacantes en gris y el total, por ejemplo "9 de 9 secciones".<br>3. El usuario elige un ciclo, escribe parte del código o del nombre del curso, o marca "Solo secciones con vacantes".<br>4. El sistema deja solo las secciones que cumplen todos los filtros, sin distinguir mayúsculas ni tildes, y actualiza el total. |
| **Flujos alternativos** | 2a. Si no se puede leer la base, el sistema avisa "No se pudo cargar la oferta del periodo" y la tabla queda vacía.<br>3a. Si el usuario pulsa Quitar filtros, el sistema vuelve a mostrar todas las secciones.<br>4a. Si ninguna sección cumple los filtros, la tabla muestra "Ninguna sección cumple los filtros elegidos". |
| **Postcondición** | No cambia ningún dato: la consulta solo lee la oferta. |
| **Criterio de aceptación** | Un estudiante encuentra las secciones con vacantes de un curso escribiendo parte de su nombre, con o sin tildes, y distingue a simple vista las que ya no tienen vacantes (casos CF-01 a CF-11 y CA-07 a CA-10). |

| CU-02 | Registrar matrícula |
|---|---|
| **Identificador y nombre** | CU-02 · Registrar matrícula (HU-04.1, HU-04.2 y HU-04.3) |
| **Actor principal** | Estudiante. El responsable de registros y el administrador matriculan a cualquier estudiante. |
| **Precondición** | El usuario inició sesión con un rol que matricula (el docente no tiene la opción). El periodo es el 2026-2, fijo hasta que exista la configuración del periodo (HU-09). |
| **Flujo básico** | 1. El usuario elige Matrícula, Registrar matrícula.<br>2. Si es estudiante, el sistema usa su propio código y no deja cambiarlo; el responsable escribe el código del estudiante y pulsa Buscar.<br>3. El sistema muestra el nombre del estudiante, la oferta del periodo, sus cursos matriculados y "Créditos matriculados: N de 22".<br>4. El usuario elige una sección y pulsa Matricular en la sección seleccionada.<br>5. El sistema pide confirmar con el curso, la sección y los créditos.<br>6. El usuario confirma.<br>7. En una sola transacción, el sistema bloquea al estudiante y la sección, verifica que no tenga ya el curso, que la sección tenga vacantes y que no pase de 22 créditos, descuenta la vacante y registra la matrícula.<br>8. El sistema avisa "Matrícula registrada en ..." y actualiza la oferta, los cursos y los créditos. |
| **Flujos alternativos** | 2a. Si el código no tiene 8 dígitos y una letra, el sistema lo indica y no busca.<br>2b. Si no hay ningún estudiante con ese código, el sistema lo indica.<br>4a. Si no eligió una sección, el sistema le pide elegirla.<br>6a. Si el usuario no confirma, no se registra nada.<br>7a. Si ya está matriculado en el curso, el sistema rechaza con "El estudiante ya está matriculado en ..., sección ...".<br>7b. Si la sección no tiene vacantes, rechaza con "La sección no tiene vacantes."<br>7c. Si pasaría de 22 créditos, rechaza indicando el total.<br>7d. Si falla la base, avisa que no se guardó ningún cambio.<br>En 7a a 7d la transacción se deshace y no cambia nada. |
| **Postcondición** | La matrícula queda activa y la sección con una vacante menos. Si se rechaza, la base queda como estaba. |
| **Criterio de aceptación** | Con dos pedidos al mismo tiempo por la última vacante, solo uno se registra y la sección no queda con vacantes negativas (IT-03). Con 22 créditos la matrícula se acepta y con 23 se rechaza (CM-07 e IT-05). Casos CA-01 a CA-06. |

| CU-07 | Registrar cursos de la oferta |
|---|---|
| **Identificador y nombre** | CU-07 · Registrar cursos de la oferta (HU-02) |
| **Actor principal** | Responsable de registros académicos. También el administrador. |
| **Precondición** | El usuario inició sesión como responsable de registros o administrador; para los demás roles la opción está deshabilitada. |
| **Flujo básico** | 1. El usuario elige Oferta académica, Cursos.<br>2. El sistema muestra los cursos ordenados por ciclo y código.<br>3. El usuario escribe código, nombre, créditos y ciclo, y pulsa Guardar.<br>4. El sistema valida los datos, guarda el curso con el código en mayúsculas, actualiza la tabla y limpia el formulario. |
| **Flujos alternativos** | 3a. Para modificar, el usuario elige un curso de la tabla, cambia sus datos y pulsa Guardar.<br>3b. Para eliminar, elige un curso, pulsa Eliminar y confirma; si el curso tiene secciones, el sistema no lo elimina y lo indica.<br>4a. Si falta el código o el nombre, si pasan de 10 y 100 caracteres, o si los créditos no son un entero de 1 a 6 o el ciclo de 1 a 10, el sistema indica qué corregir y no guarda.<br>4b. Si ya existe un curso con ese código, el sistema lo indica y no guarda. |
| **Postcondición** | El curso queda guardado y aparece en la tabla y en la oferta para abrir secciones. |
| **Criterio de aceptación** | Un curso con datos válidos se guarda y cualquier dato fuera de rango se rechaza con un mensaje que dice qué corregir (casos CC-01 a CC-15). |

Las secciones y sus horarios todavía se cargan con los scripts de `db-backup`; su pantalla ("Secciones y horarios") es una mejora de la siguiente versión.

## 4. Diagramas de secuencia

![Secuencia de CU-02](../uml/Secuencia_Registrar_Matricula_CU02.png)

**Registrar matrícula (CU-02).** El escenario en que la matrícula se acepta, tal como lo hacen `MatriculaController.onMatricular` y `MatriculaDAO.matricular`. Después de la confirmación, el DAO abre la transacción, bloquea las filas con `UPDLOCK`, pide a `ReglasMatricula` que verifique vacantes y créditos, descuenta la vacante solo si todavía queda alguna, inserta la matrícula y confirma con `commit`. Si una regla falla, el DAO hace `rollback` y devuelve el motivo en lugar de `null`.

![Secuencia de CU-07](../uml/Secuencia_Registrar_Curso_CU07.png)

**Registrar curso de la oferta (CU-07).** `CursoController.onGuardar` inserta el curso con `CursoDAO.insertar`, vuelve a leer la lista con `CursoDAO.listar` y limpia el formulario. Todas las consultas usan `PreparedStatement`.

## 5. Diagrama de actividades

![Diagrama de actividades de CU-02](../uml/Actividades_Registrar_Matricula.png)

El flujo de CU-02 repartido en tres carriles: el usuario, la aplicación y SQL Server. Muestra las dos decisiones del caso de uso, si el usuario confirma y si se cumplen las reglas, y deja ver que el bloqueo de filas y el `commit` ocurren en la base, dentro de una sola transacción.

## 6. Diagrama de estados

![Diagrama de estados de una matrícula](../uml/Estados_Matricula.png)

Estados de un pedido de matrícula. Empieza por confirmar; si el usuario confirma pasa a verificación, con la transacción abierta, y de ahí termina activa o rechazada. Una matrícula rechazada no deja rastro porque el `rollback` deshace todo; una activa es la que la base guarda con `estado = 'ACTIVA'`. La base ya admite el estado `ANULADA`, que usará la anulación de matrícula de la siguiente versión.

## 7. Diagrama de componentes

![Diagrama de componentes](../uml/Componentes_Sistema_Matricula.png)

Las capas de la aplicación como componentes. La vista se comunica con el controlador por los eventos FXML; el controlador usa los métodos de los DAO, y los DAO llegan a SQL Server por JDBC con el controlador `mssql-jdbc`. El controlador y el acceso a datos usan el modelo, que no depende de ninguna otra capa.
