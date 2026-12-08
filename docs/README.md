# Documentación del proyecto

Esta carpeta reúne la documentación que exige la entrega final de la Semana 15:

- Documento de sustentación `Grupo4_ZumaetaTiburcioAriasChoque_ProyectoSoftware.docx` y su versión en PDF.
- Modelo de Visual Paradigm (`.vpp`) con los siete diagramas UML y sus imágenes exportadas.
- Avances parciales del documento, como el de la Semana 10.

## Contenido actual

| Archivo | Qué es |
|---|---|
| `SistemaAcademicoUNI.vpp` | Proyecto de Visual Paradigm Community Edition 18.1. Tiene los casos de uso de negocio de la guía 9 y los casos de uso de sistema, la secuencia y los componentes de la guía 10. Para la entrega final faltan los diagramas de paquetes, actividades y estados. |
| `uml/Negocio_Gestion_Academica.png` | Diagrama de casos de uso de negocio del caso guiado de la guía 9. |
| `uml/Negocio_Matricula_Universitaria.png` | Diagrama de casos de uso de negocio del Sistema de Matrícula: actores Ingresante y Estudiante, trabajadores Responsable de registros académicos y Docente, cuatro procesos de negocio y la verificación de vacantes y cruces incluida en la matrícula. |
| `uml/Sistema_Matricula.png` | Casos de uso de sistema del caso guiado de la guía 10, con una relación include de Matricular curso a Validar deuda y una extend de Emitir constancia a Modificar matrícula. |
| `uml/Secuencia_Registrar_Matricula.png` | Secuencia del caso guiado: vista, controlador, DAO y base de datos al registrar una matrícula. |
| `uml/Arquitectura_Sistema_Academico.png` | Componentes del caso guiado: Vista, Controlador, Acceso a datos y Base de datos con sus interfaces. |
| `uml/Sistema_Matricula_Universitaria.png` | Casos de uso de sistema del Sistema de Matrícula (CU-01 a CU-10): Registrar matrícula incluye Verificar cruce de horarios; Emitir constancia extiende Registrar matrícula y Exportar lista extiende Consultar lista de matriculados. |
| `uml/Secuencia_Registrar_Curso.png` | Secuencia de CU-07 al registrar un curso, tal como la implementan `CursoController.onGuardar`, `CursoDAO.insertar` y `CursoDAO.listar`. |
| `uml/Arquitectura_Sistema_Matricula.png` | Componentes de la aplicación: vistas FXML, controladores, acceso a datos y SQL Server por JDBC, más el modelo que usan los controladores y los DAO. |
| `calidad/Casos_de_Prueba.md` | Casos de prueba de HU-02 (registrar un curso) y de RF-01 con HU-04.1 y HU-04.3 (confirmar una matrícula), diseñados con partición de equivalencia y valores límite; pruebas de integración de la matrícula con SQL Server, incluidos dos pedidos simultáneos por la última vacante, y casos de aceptación ejecutados en la aplicación. |
| `calidad/capturas/Matricula_Estudiante.png` | Pantalla de matrícula de la estudiante de prueba `20261001A`: su código fijo, la oferta 2026-2 con vacantes y horario, sus cursos y sus créditos (CA-01). |
| `calidad/capturas/Matricula_Confirmar.png`, `Matricula_Registrada_Aviso.png`, `Matricula_Registrada.png` | Confirmación antes de matricular, aviso de matrícula registrada y la pantalla actualizada (CA-02 y CA-05). |
| `calidad/capturas/Matricula_Sin_Vacantes.png`, `Matricula_Repetida.png` | Rechazos por sección sin vacantes y por curso ya matriculado (CA-03 y CA-04). |
| `calidad/capturas/Matricula_Registros.png` | El responsable de registros busca a una estudiante por su código (CA-06). |
| `calidad/capturas/Oferta_Todas.png` | Consulta de la oferta académica 2026-2: las 9 secciones con docente, horario y vacantes, y en gris las que no tienen vacantes (CA-07). |
| `calidad/capturas/Oferta_Buscar_Vacantes.png`, `Oferta_Ciclo.png`, `Oferta_Sin_Resultados.png` | Filtros de la consulta: búsqueda sin tildes con solo secciones con vacantes, filtro por ciclo y una búsqueda sin resultados (CA-08 a CA-10). |
| `calidad/Autoevaluacion.md` | Estado del proyecto frente a 28 criterios de análisis, diseño, codificación, pruebas y mantenimiento, con la evidencia o la carencia de cada uno. |
| `calidad/Deuda_Tecnica.md` | Registro de siete deudas técnicas priorizadas, con el costo de convivir con cada una y el de resolverla. |
| `planificacion/Plan_del_Proyecto.md` | EDT, estimación por tres puntos, red PERT con la ruta crítica y las holguras, cronograma de Gantt y seguimiento al 7 de diciembre. |
| `planificacion/EDT.png`, `Red_PERT.png`, `Gantt.png` | Imágenes del plan para el documento de sustentación (punto 8.1). |
| `planificacion/plan.py` | Calcula la red y dibuja las tres imágenes; se vuelve a ejecutar cuando cambia una estimación. |
| `despliegue/Jar_Construccion.png` | Salida de `.\mvnw.cmd clean package`: `maven-shade-plugin` incluye JavaFX y el driver de SQL Server en el `.jar` y termina con BUILD SUCCESS (guía 11). |
| `despliegue/Jar_Ejecucion_Consola.png` | El `.jar` ejecutado con `java` en una carpeta fuera del proyecto: con `java -cp` y la clase `App` falta JavaFX; con `java -jar`, que arranca por `Launcher`, la aplicación abre. |
| `despliegue/Jar_Inicio_Sesion.png` | Ventana de inicio de sesión abierta desde el `.jar`, sin IntelliJ ni Maven. |
| `despliegue/Jar_Ventana_Principal.png` | Ventana principal tras iniciar sesión con el usuario de prueba `registros`: el `.jar` se conecta a SQL Server con el `db.properties` de la carpeta. |
