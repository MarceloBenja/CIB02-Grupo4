# Plan del proyecto: EDT, estimación, red PERT y Gantt

Este plan es la línea base del ciclo 2026-2 para el Sistema de Matrícula Universitaria. El tiempo se mide en **semanas del ciclo**: t = 0 es el inicio de la Semana 2, cuando empezó el proyecto, y la sustentación es el jueves de la Semana 15, t = 13,6.

Las tablas y las tres imágenes salen de [`plan.py`](plan.py), que hace la pasada hacia adelante y hacia atrás de la red. Para recalcular el plan después de cambiar una estimación: `python docs/planificacion/plan.py docs/planificacion`.

## 1. Estructura de descomposición del trabajo (EDT)

![EDT del proyecto](EDT.png)

| Código | Paquete de trabajo | Resultado verificable | Responsable | Esfuerzo (h) |
|---|---|---|---|---|
| **1** | **Gestión del proyecto** | | | **112** |
| 1.1 | Plan del proyecto y de los sprints | Plan de fases y sprints, definición de terminado | Marcelo | 16 |
| 1.2 | Seguimiento de los sprints | Planificación, revisión y retrospectiva en Linear | Marcelo | 24 |
| 1.3 | Repositorio e integración continua | GitHub Flow, protección de main, workflow Compilar | Marcelo | 12 |
| 1.4 | Capacitación técnica (guías 1 a 6) | SQL Server, Git, JavaFX, MVC y CRUD practicados | Angelo | 60 |
| **2** | **Requisitos** | | | **56** |
| 2.1 | Product backlog | Historias HU-01 a HU-12 priorizadas y estimadas | Marvin | 16 |
| 2.2 | Requisitos funcionales y no funcionales | Catálogo RF y RNF con criterio de aceptación | Marvin | 16 |
| 2.3 | Casos de uso | CU-01 a CU-10 con su especificación | Marvin | 24 |
| **3** | **Diseño** | | | **62** |
| 3.1 | Arquitectura y estándar de código | Capas MVC, paquetes y guía R01 a R10 | Marcelo | 12 |
| 3.2 | Modelo de datos | Scripts 01 a 05 de la base UNI_Matricula | Marvin | 20 |
| 3.3 | Diagramas UML | Siete diagramas en Visual Paradigm | Marcelo | 30 |
| **4** | **Construcción** | | | **88** |
| 4.1 | Inicio de sesión con roles | HU-01 integrada en main | Marcelo | 20 |
| 4.2 | Mantenimiento de cursos | HU-02 integrada en main | Angelo | 24 |
| 4.3 | Consulta de la oferta | HU-03 integrada en main | Angelo | 12 |
| 4.4 | Matrícula con vacantes y créditos | HU-04.1 y HU-04.3 integradas en main | Marcelo | 32 |
| **5** | **Pruebas** | | | **26** |
| 5.1 | Pruebas unitarias de las reglas | Casos JUnit que corren en cada solicitud | Angelo | 10 |
| 5.2 | Pruebas de integración y aceptación | Casos ejecutados con SQL Server y su resultado | Angelo | 16 |
| **6** | **Despliegue** | | | **16** |
| 6.1 | Empaquetado e instalación | .jar con dependencias y guía de instalación | Marcelo | 8 |
| 6.2 | Respaldo de la base de datos | UNI_Matricula.bak en db-backup | Marcelo | 8 |
| **7** | **Cierre** | | | **40** |
| 7.1 | Documento de sustentación | Documento final en Word y PDF | Marcelo | 30 |
| 7.2 | Presentación de la sustentación | Diapositivas y ensayo del equipo | Marvin | 10 |
| | **Total** | | | **400** |

Cómo se aplicaron las reglas de la EDT:

- **Regla del 100 %.** La EDT tiene todo el trabajo de la línea base y solo ese trabajo. Quedan fuera HU-05 (cruce de horarios, recortada en la sección 4) y HU-06 a HU-12, que pasan a una versión posterior.
- **Regla del 8/80.** Todos los paquetes están entre 8 y 60 horas.
- **Orientada a resultados.** Cada paquete nombra un resultado que se puede comprobar, por ejemplo "HU-01 integrada en main".
- **Un responsable por paquete.** Cada paquete tiene un dueño único. El seguimiento (1.2) es un esfuerzo continuo de todo el ciclo y por eso no entra en la red.

## 2. Estimación por tres puntos

Para cada actividad se estimaron un valor optimista (O), uno más probable (M) y uno pesimista (P), en semanas:

- Tiempo esperado: TE = (O + 4M + P) / 6
- Desviación estándar: σ = (P - O) / 6

| Actividad | Paquetes de la EDT | Responsable | O | M | P | TE | σ | Rango probable (TE ± σ) |
|---|---|---|---|---|---|---|---|---|
| A · Requisitos | 2.1, 2.2, 2.3 | Marvin | 3,0 | 4,0 | 6,0 | 4,17 | 0,50 | 3,67 a 4,67 |
| B · Plan del proyecto | 1.1 | Marcelo | 1,0 | 2,0 | 3,0 | 2,00 | 0,33 | 1,67 a 2,33 |
| C · Capacitación técnica | 1.4 | Angelo | 5,0 | 7,0 | 8,0 | 6,83 | 0,50 | 6,33 a 7,33 |
| D · Arquitectura y repositorio | 1.3, 3.1 | Marcelo | 0,5 | 1,0 | 1,5 | 1,00 | 0,17 | 0,83 a 1,17 |
| E · Modelo de datos | 3.2 | Marvin | 0,5 | 1,0 | 2,0 | 1,08 | 0,25 | 0,83 a 1,33 |
| F · Inicio de sesión | 4.1 | Marcelo | 0,5 | 1,0 | 2,0 | 1,08 | 0,25 | 0,83 a 1,33 |
| G · Cursos y oferta | 4.2, 4.3 | Angelo | 1,0 | 1,5 | 3,0 | 1,67 | 0,33 | 1,33 a 2,00 |
| H · Matrícula | 4.4 | Marcelo | 1,0 | 1,5 | 3,0 | 1,67 | 0,33 | 1,33 a 2,00 |
| I · Diagramas UML | 3.3 | Marcelo | 1,0 | 2,0 | 3,0 | 2,00 | 0,33 | 1,67 a 2,33 |
| J · Pruebas | 5.1, 5.2 | Angelo | 0,5 | 1,0 | 2,0 | 1,08 | 0,25 | 0,83 a 1,33 |
| K · Empaquetado y respaldo | 6.1, 6.2 | Marcelo | 0,2 | 0,4 | 0,8 | 0,43 | 0,10 | 0,33 a 0,53 |
| L · Documento de sustentación | 7.1, 7.2 | Marcelo | 0,5 | 1,0 | 2,0 | 1,08 | 0,25 | 0,83 a 1,33 |

C es la actividad más larga porque el equipo aprende las herramientas al ritmo de las guías de laboratorio, una por semana. Las que tienen σ más alta (A, C, G, H) son las que más seguimiento necesitan.

## 3. Red PERT, ruta crítica y holguras

![Red PERT del proyecto](Red_PERT.png)

Las holguras se calcularon con el procedimiento de ida y vuelta:

1. **Pasada hacia adelante.** ES es el mayor EF de las predecesoras, y EF = ES + TE.
2. **Pasada hacia atrás.** Desde el fin del proyecto (12,77), LF es el menor LS de las sucesoras, y LS = LF - TE.
3. **Holgura** = LS - ES. Las actividades con holgura cero forman la ruta crítica.

| Actividad | Predecesoras | TE | ES | EF | LS | LF | Holgura | Crítica |
|---|---|---|---|---|---|---|---|---|
| A · Requisitos | ninguna | 4,17 | 0,00 | 4,17 | 0,75 | 4,92 | 0,75 | no |
| B · Plan del proyecto | A | 2,00 | 4,17 | 6,17 | 4,92 | 6,92 | 0,75 | no |
| C · Capacitación técnica | ninguna | 6,83 | 0,00 | 6,83 | 0,00 | 6,83 | 0,00 | sí |
| D · Arquitectura y repositorio | B, C | 1,00 | 6,83 | 7,83 | 6,92 | 7,92 | 0,08 | no |
| E · Modelo de datos | A, C | 1,08 | 6,83 | 7,92 | 6,83 | 7,92 | 0,00 | sí |
| F · Inicio de sesión | D, E | 1,08 | 7,92 | 9,00 | 8,50 | 9,58 | 0,58 | no |
| G · Cursos y oferta | D, E | 1,67 | 7,92 | 9,58 | 7,92 | 9,58 | 0,00 | sí |
| H · Matrícula | F, G | 1,67 | 9,58 | 11,25 | 9,58 | 11,25 | 0,00 | sí |
| I · Diagramas UML | A | 2,00 | 4,17 | 6,17 | 9,68 | 11,68 | 5,52 | no |
| J · Pruebas | H | 1,08 | 11,25 | 12,33 | 11,25 | 12,33 | 0,00 | sí |
| K · Empaquetado y respaldo | J | 0,43 | 12,33 | 12,77 | 12,33 | 12,77 | 0,00 | sí |
| L · Documento de sustentación | H, I | 1,08 | 11,25 | 12,33 | 11,68 | 12,77 | 0,43 | no |

**Ruta crítica: C → E → G → H → J → K**, con 12,77 semanas: el plan termina al final de la Semana 14.

La desviación de la ruta es la raíz de la suma de las varianzas de sus actividades: σ = 0,78 semanas. La probabilidad de terminar antes de la sustentación es P(Z ≤ (13,6 - 12,77) / 0,78) = P(Z ≤ 1,06) ≈ 86 %.

Lo que dice la red:

- Acelerar F (inicio de sesión) o I (diagramas) no adelanta la entrega, porque tienen holgura. Si hace falta, quien trabaja en ellas puede ayudar en G o en H.
- I tiene 5,52 semanas de holgura: los diagramas pueden esperar a que el curso los enseñe (Semanas 12 y 13) sin mover la entrega.
- L tiene solo 0,43 semanas de holgura: el documento se escribe en paralelo con las pruebas, no al final.

## 4. Recorte de alcance

La primera estimación incluía HU-05 (cruce de horarios) dentro de la matrícula (O 1,5, M 2,5, P 4,5) y el documento al final, después del empaquetado. Con esa red, la ruta crítica era C → E → G → H → J → K → L, de **14,85 semanas**, más de una semana después de la sustentación, con una probabilidad de llegar a tiempo de apenas 8 %.

No se ajustó la estimación para que entrara en el plazo. Se cambió el plan: HU-05 sale de la línea base y el documento empieza apenas termina la matrícula. Recortar alcance es la variable que menos daño causa; sumar personas a un proyecto atrasado lo atrasa más (ley de Brooks).

## 5. Cronograma

![Diagrama de Gantt del proyecto](Gantt.png)

Las barras oscuras son la ruta crítica; las claras tienen holgura, dibujada con línea discontinua. La línea punteada marca el fin esperado del plan y el rombo, la sustentación.

## 6. Seguimiento al 8 de diciembre (Semana 15)

| Actividad | Estado | Evidencia |
|---|---|---|
| A · Requisitos | Terminada | Backlog en Linear, RF y RNF de la Semana 3, CU-01 a CU-10 |
| B · Plan del proyecto | Terminada | Modelo y sprints de las Semanas 4 a 6 |
| C · Capacitación técnica | Terminada | Guías 1 a 6 |
| D · Arquitectura y repositorio | Terminada | Repositorio, protección de main y workflow Compilar |
| E · Modelo de datos | Terminada | Scripts 01 a 05 en `db-backup` |
| F · Inicio de sesión | Terminada | HU-01 en main (solicitud #6) |
| G · Cursos y oferta | Terminada | HU-02 (solicitud #4) y HU-03, la consulta de la oferta con filtros (solicitud #15), en main |
| H · Matrícula | Terminada | Pantalla y transacción de matrícula en main (solicitud #13): HU-04.1, HU-04.2 y el límite de créditos de HU-04.3. El periodo de matrícula de HU-04.3 espera a HU-09 |
| I · Diagramas UML | Terminada | Los 7 tipos en `SistemaMatriculaUniversitaria.vpp` y las fichas de CU-01, CU-02 y CU-07 (solicitud #16) |
| J · Pruebas | En curso | 64 pruebas JUnit, 5 de ellas de integración con SQL Server, y 10 casos de aceptación: 6 de la matrícula y 4 de la consulta de la oferta. Faltan las de cursos con la base |
| K · Empaquetado y respaldo | Terminada | `.jar` con su guía de instalación (solicitud #9) y `UNI_Matricula.bak`, restaurado y probado con las 64 pruebas (solicitud #17) |
| L · Documento de sustentación | En cierre | Documento completo, puntos 1 a 10, en `docs/Grupo4_ZumaetaTiburcioAriasChoque_ProyectoSoftware.docx`. Falta la presentación |

El proyecto va atrasado respecto de la línea base: G, H y J están en la ruta crítica y el plan las cerraba en la Semana 14. H se cerró el 7 de diciembre y G el 8, ya en la Semana 15; J sigue abierta. Como acelerar una actividad que no es crítica no adelanta la entrega, el trabajo de los días que quedan va primero a J. I y K también se cerraron el 8; el respaldo se adelantó porque las pruebas que faltan en J no cambian la base. L avanzó en paralelo porque tiene holgura: el documento quedó completo el 8 y solo falta la presentación.
