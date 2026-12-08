# Autoevaluación frente a los criterios de las cinco etapas

Estado del proyecto al 8 de diciembre de 2026, revisado contra los criterios de análisis, diseño, codificación, pruebas y mantenimiento de la Semana 13. Cada criterio se marca como **Cumple**, **En parte** o **No cumple**, con la evidencia que lo respalda o la carencia que lo impide. Las carencias que cuestan trabajo en cada cambio pasan al [registro de deuda técnica](Deuda_Tecnica.md).

## Análisis

| Criterio | Estado | Evidencia o carencia |
|---|---|---|
| Requisitos con identificador y criterio de aceptación | Cumple | RF-01 a RF-04 y RNF-01 a RNF-07 de la Semana 3; HU-01 a HU-12 en Linear, cada una con criterios de aceptación y definición de terminado. |
| Alcance delimitado, con lo excluido declarado | Cumple | La Semana 5 dejó fuera pagos, notas y administración de cuentas; el plan del proyecto deja fuera HU-05 a HU-12. |
| Escenarios de excepción, no solo el camino feliz | Cumple | Los tres casos de uso del sistema (CU-01, CU-02 y CU-07) tienen flujos alternativos en su [especificación](../diseno/Diagramas_y_Casos_de_Uso.md), y los rechazos de cada uno tienen prueba (casos CC, CM, CF, IT y CA). |
| Trazabilidad de cada requisito a su prueba | En parte | Cada historia se enlaza con su solicitud de cambios ("Fixes MAT-n"), pero no hay una matriz que lleve cada requisito a su caso de prueba. Los casos CP-01 a CP-16 se escribieron para la versión web. |
| Modelo del dominio | En parte | Las clases de `edu.uni.modelo` y las tablas de `UNI_Matricula` reflejan el dominio, pero no hay un diagrama de clases que lo muestre. |
| Revisión con quien formuló la necesidad | No cumple | Los requisitos se revisaron solo dentro del equipo; nunca con la oficina de registros académicos ni con estudiantes que se matriculan. |

## Diseño

| Criterio | Estado | Evidencia o carencia |
|---|---|---|
| Capas separadas (MVC) | Cumple | Paquetes `modelo`, `controlador` y `datos`, y vistas FXML. Ningún controlador escribe SQL. |
| Alta cohesión | Cumple | Cada controlador atiende una pantalla, cada DAO una tabla, y `ConexionBD` y `ClaveSegura` tienen una sola responsabilidad. |
| Bajo acoplamiento e inversión de dependencias | No cumple | Los controladores crean sus DAO con `new` y dependen de clases concretas. Sin interfaces, no se puede probar un controlador sin SQL Server. |
| Modelo independiente de la interfaz | No cumple | `Curso` usa propiedades de JavaFX (`StringProperty`, `IntegerProperty`), así que el modelo depende de la biblioteca de la interfaz. Las clases nuevas (`SeccionOferta`, `MatriculaActiva`, `FiltroOferta`) ya usan tipos simples de Java. |
| Complejidad ciclomática de 10 o menos | En parte | Revisados a mano, ningún método pasa de 10 caminos, pero ninguna herramienta lo mide en cada cambio. |
| Diagramas de diseño al día | Cumple | Los 7 tipos de diagramas UML están en `SistemaMatriculaUniversitaria.vpp`, todos sobre el alcance construido y revisados contra el código el 8 de diciembre. |

## Codificación

| Criterio | Estado | Evidencia o carencia |
|---|---|---|
| Conforme al estándar, verificado por una herramienta | No cumple | La guía R01 a R10 de la Semana 7 preveía Spotless, Checkstyle, PMD, SpotBugs y gitleaks en `mvn verify`. Ninguna está configurada: el estándar se revisa de memoria. |
| Consultas parametrizadas y sin secretos en el código | Cumple | Todas las consultas usan `PreparedStatement`. `db.properties` está en `.gitignore` y nunca entró al historial. |
| Probado por su autor | En parte | Las reglas de curso y de matrícula tienen pruebas JUnit desde la solicitud #10, y `MatriculaDAO` pruebas de integración desde la #13. `CursoDAO`, `UsuarioDAO` y los controladores se prueban solo a mano. |
| Integrado con frecuencia | En parte | Las ramas de tablas y de inicio de sesión estuvieron abiertas cerca de dos semanas antes de llegar a main. |
| Errores no silenciados | Cumple | Cada `SQLException` se registra con `System.Logger` y el usuario ve un mensaje general (guía 5). |

## Pruebas

| Criterio | Estado | Evidencia o carencia |
|---|---|---|
| Casos derivados de requisitos con una técnica declarada | En parte | HU-02, HU-03 y RF-01 con HU-04 tienen casos de partición de equivalencia y valores límite ([casos de prueba](Casos_de_Prueba.md)). El resto de las historias no. |
| Repetibles y automatizados | En parte | Los 59 casos de las reglas y del filtro de la oferta corren en cada solicitud. Los 5 de `MatriculaDAO` son automáticos, pero solo corren donde hay SQL Server; las pantallas se prueban a mano. |
| Resultado esperado definido antes de ejecutar | Cumple | Cada caso declara el mensaje exacto que espera. |
| Cobertura acordada alcanzada | No cumple | La definición de terminado de la Semana 6 pedía 70 % de cobertura y no se mide: el proyecto no tiene JaCoCo. |
| Regresión permanente | En parte | Las pruebas corren en cada solicitud, pero los defectos ya corregidos, como el error al borrar un curso con secciones, no dejaron una prueba. |
| Criterio de término acordado | No cumple | No se definió de antemano cuándo se deja de probar. |

## Mantenimiento

| Criterio | Estado | Evidencia o carencia |
|---|---|---|
| Solicitud de cambio registrada por un canal único | Cumple | Cada cambio nace de una historia o tarea en Linear y entra a main por una solicitud en GitHub. |
| Clasificación del cambio | En parte | Linear distingue historia, tarea técnica y defecto, pero no la clasificación correctivo, adaptativo, perfectivo o preventivo. |
| Análisis de impacto | En parte | Las capas acotan qué se toca en cada cambio, pero sin matriz de trazabilidad no se sabe qué pruebas revisar. |
| Regresión antes de aceptar el cambio | En parte | Cada solicitud compila y corre las pruebas unitarias; las que usan la base de datos corren solo en las computadoras del equipo. |
| Documentación al día | En parte | El README y `docs` se actualizan en cada solicitud, pero los casos CP-01 a CP-16 de la Semana 3 describen la versión web. |

## Resumen

| Etapa | Cumple | En parte | No cumple |
|---|---|---|---|
| Análisis | 3 | 2 | 1 |
| Diseño | 3 | 1 | 2 |
| Codificación | 2 | 2 | 1 |
| Pruebas | 1 | 3 | 2 |
| Mantenimiento | 1 | 4 | 0 |
| **Total (28 criterios)** | **10** | **12** | **6** |

La etapa más débil es la de pruebas, seguida del diseño: las dos carencias de diseño (controladores atados a DAO concretos y modelo atado a JavaFX) son las que impiden automatizar más pruebas. La mantenibilidad del sistema se juega ahí, y por eso esas carencias encabezan el registro de deuda técnica.
