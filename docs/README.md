# Documentación del proyecto

Esta carpeta reúne la documentación que exige la entrega final de la Semana 15:

- Documento de sustentación `Grupo4_ZumaetaTiburcioAriasChoque_ProyectoSoftware.docx` y su versión en PDF.
- Modelo de Visual Paradigm (`.vpp`) con los siete tipos de diagrama UML y sus imágenes exportadas.
- Avances parciales del documento, como el de la Semana 10.

## Contenido actual

| Archivo | Qué es |
|---|---|
| `Grupo4_ZumaetaTiburcioAriasChoque_ProyectoSoftware.docx` | Documento de sustentación de la versión 1.0, puntos 1 a 10: carátula, objetivo, descripción del proyecto, necesidades, Scrum, y del punto 8 la planificación, los requerimientos, los diagramas UML, el desarrollo, las pruebas, el despliegue y el mantenimiento, más las conclusiones y la bibliografía. Reúne en un solo archivo lo que detallan las demás carpetas. |
| `Grupo4_ZumaetaTiburcioAriasChoque_ProyectoSoftware.pdf` | El mismo documento en PDF, exportado desde Word, para leerlo sin abrir el .docx. |
| `SistemaMatriculaUniversitaria.vpp` | Proyecto de Visual Paradigm Community Edition 18.1 con los ocho diagramas del sistema: los siete tipos que pide la entrega final, con secuencia para CU-02 y CU-07. Todos corresponden al alcance construido. |
| `diseno/Diagramas_y_Casos_de_Uso.md` | Cada diagrama con su descripción breve y la especificación de CU-01, CU-02 y CU-07 en el formato de la Sesión 05 (punto 8.3 del documento). |
| `uml/Paquetes_Sistema_Matricula.png` | Paquetes Java del proyecto con sus clases y dependencias: `edu.uni`, `controlador`, `vista`, `datos`, `modelo` y `demo`. |
| `uml/Negocio_Matricula_Universitaria.png` | Casos de uso de negocio: actores Ingresante y Estudiante, trabajadores Responsable de registros académicos y Docente, cuatro procesos de negocio y la verificación de vacantes y cruces incluida en la matrícula. |
| `uml/Casos_de_Uso_Sistema_Matricula.png` | Casos de uso del sistema construidos: CU-01 Consultar oferta académica, CU-02 Registrar matrícula y CU-07 Registrar cursos de la oferta; el administrador hereda los casos de uso del responsable de registros. |
| `uml/Secuencia_Registrar_Matricula_CU02.png` | Secuencia de CU-02 cuando la matrícula se acepta: confirmación, transacción con bloqueo de filas, `ReglasMatricula`, `UPDATE`, `INSERT` y `commit`. |
| `uml/Secuencia_Registrar_Curso_CU07.png` | Secuencia de CU-07 al registrar un curso, tal como la implementan `CursoController.onGuardar`, `CursoDAO.insertar` y `CursoDAO.listar`. |
| `uml/Actividades_Registrar_Matricula.png` | Actividades de CU-02 en tres carriles (usuario, aplicación y SQL Server), con las decisiones de confirmar y de cumplir las reglas. |
| `uml/Estados_Matricula.png` | Estados de un pedido de matrícula: por confirmar, en verificación, activa y rechazada. |
| `uml/Componentes_Sistema_Matricula.png` | Componentes de la aplicación: vista, controlador, acceso a datos y SQL Server con sus interfaces, más el modelo que usan el controlador y los DAO. |
| `calidad/Casos_de_Prueba.md` | Casos de prueba de HU-02 (registrar un curso), de RF-01 con HU-04.1 y HU-04.3 (confirmar una matrícula) y de HU-03 (filtrar la oferta), diseñados con partición de equivalencia y valores límite; pruebas de integración de la matrícula con SQL Server, incluidos dos pedidos simultáneos por la última vacante, y casos de aceptación ejecutados en la aplicación. |
| `calidad/capturas/Matricula_Estudiante.png` | Pantalla de matrícula de la estudiante de prueba `20261001A`: su código fijo, la oferta 2026-2 con vacantes y horario, sus cursos y sus créditos (CA-01). |
| `calidad/capturas/Matricula_Confirmar.png`, `Matricula_Registrada_Aviso.png`, `Matricula_Registrada.png` | Confirmación antes de matricular, aviso de matrícula registrada y la pantalla actualizada (CA-02 y CA-05). |
| `calidad/capturas/Matricula_Sin_Vacantes.png`, `Matricula_Repetida.png` | Rechazos por sección sin vacantes y por curso ya matriculado (CA-03 y CA-04). |
| `calidad/capturas/Matricula_Registros.png` | El responsable de registros busca a una estudiante por su código (CA-06). |
| `calidad/capturas/Oferta_Todas.png` | Consulta de la oferta académica 2026-2: las 9 secciones con docente, horario y vacantes, y en gris las que no tienen vacantes (CA-07). |
| `calidad/capturas/Oferta_Buscar_Vacantes.png`, `Oferta_Ciclo.png`, `Oferta_Sin_Resultados.png` | Filtros de la consulta: búsqueda sin tildes con solo secciones con vacantes, filtro por ciclo y una búsqueda sin resultados (CA-08 a CA-10). |
| `calidad/Autoevaluacion.md` | Estado del proyecto frente a 28 criterios de análisis, diseño, codificación, pruebas y mantenimiento, con la evidencia o la carencia de cada uno. |
| `calidad/Deuda_Tecnica.md` | Registro de siete deudas técnicas priorizadas, con el costo de convivir con cada una y el de resolverla. |
| `planificacion/Plan_del_Proyecto.md` | EDT, estimación por tres puntos, red PERT con la ruta crítica y las holguras, cronograma de Gantt y seguimiento al 8 de diciembre. |
| `planificacion/EDT.png`, `Red_PERT.png`, `Gantt.png` | Imágenes del plan para el documento de sustentación (punto 8.1). |
| `planificacion/plan.py` | Calcula la red y dibuja las tres imágenes; se vuelve a ejecutar cuando cambia una estimación. |
| `scrum/Linear_Backlog.png` | Historias pendientes del product backlog en Linear, con su prioridad y sus puntos (punto 8.3.8 del documento). |
| `scrum/Linear_Sprint2_Historias.png`, `Linear_Sprint2_Progreso.png` | Sprint 2 en Linear: historias y tareas con sus puntos y solicitudes de GitHub, y el gráfico de alcance contra puntos terminados (19 de 22). |
| `scrum/Linear_Historia_HU02.png` | Historia HU-02 con sus criterios de aceptación, la definición de terminado y la solicitud #4 enlazada. |
| `scrum/Linear_Revision_Sprint2.png` | Revisión del Sprint 2 publicada como actualización del proyecto en Linear. |
| `despliegue/Jar_Construccion.png` | Salida de `.\mvnw.cmd clean package`: `maven-shade-plugin` incluye JavaFX y el driver de SQL Server en el `.jar` y termina con BUILD SUCCESS (guía 11). |
| `despliegue/Jar_Ejecucion_Consola.png` | El `.jar` ejecutado con `java` en una carpeta fuera del proyecto: con `java -cp` y la clase `App` falta JavaFX; con `java -jar`, que arranca por `Launcher`, la aplicación abre. |
| `despliegue/Jar_Inicio_Sesion.png` | Ventana de inicio de sesión abierta desde el `.jar`, sin IntelliJ ni Maven. |
| `despliegue/Jar_Ventana_Principal.png` | Ventana principal tras iniciar sesión con el usuario de prueba `registros`: el `.jar` se conecta a SQL Server con el `db.properties` de la carpeta. |
