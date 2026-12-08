# Registro de deuda técnica

Cada elemento anota qué cuesta convivir con él (el interés que se paga en cada cambio) y qué costaría resolverlo. El orden de prioridad sigue el interés y no la incomodidad: primero lo que más encarece o pone en riesgo el trabajo que viene, que según el [plan del proyecto](../planificacion/Plan_del_Proyecto.md) es la matrícula (HU-04.1) y sus pruebas. El cuadrante es el de Fowler: deliberada o inadvertida, prudente o imprudente.

Estado al 7 de diciembre de 2026.

| Prioridad | Deuda | Cuadrante | Costo de convivir con ella | Costo de resolverla | Cómo se resuelve |
|---|---|---|---|---|---|
| 1 | **DT-01. Una sola conexión compartida.** `ConexionBD` guarda una única `Connection` estática para toda la aplicación. | Inadvertida y prudente | La matrícula debe ser atómica (HU-04.1): con la conexión compartida, una transacción a medio terminar o un `setAutoCommit(false)` olvidado afecta a cualquier otra operación. Es un defecto difícil de reproducir en la parte más delicada del sistema. | 4 h | Abrir una conexión por operación con `try-with-resources` y manejar la transacción de la matrícula dentro de su método. |
| 2 | **DT-02. Controladores atados a DAO concretos.** Cada controlador crea su DAO con `new CursoDAO()`. | Inadvertida y prudente | Ningún controlador se puede probar sin SQL Server, así que cada cambio de pantalla se prueba a mano: unos 30 minutos por cambio, y la regresión depende de que alguien se acuerde. | 8 h | Una interfaz por DAO (por ejemplo `RepositorioCursos`) que el controlador recibe en su constructor mediante la fábrica de controladores de `FXMLLoader`. |
| 3 | **DT-03. Sin pruebas de integración ni medida de cobertura.** Las 46 pruebas cubren solo las reglas; los DAO no tienen pruebas y la cobertura no se mide. | Deliberada y prudente | La definición de terminado (70 % de cobertura) no se puede comprobar, y un error en un SQL solo aparece al usar la aplicación. | 12 h | JaCoCo en `mvn verify` (2 h) y pruebas de los DAO contra una base de prueba de SQL Server que el workflow levanta en un contenedor (10 h). |
| 4 | **DT-04. Conexión con sa y certificado sin validar.** La aplicación entra con sa y `trustServerCertificate=true` (hallazgos H2 y H3 de la Semana 13). | Deliberada y prudente | Cualquier defecto o inyección tendría todos los permisos del servidor, y la conexión acepta un servidor falso en la red. Aceptable solo en la base de ejemplo. | 3 h | Un login de SQL Server con permisos mínimos sobre `UNI_Matricula` y el certificado del servidor importado en el almacén de confianza. |
| 5 | **DT-05. Herramientas del estándar sin configurar.** Spotless, Checkstyle, PMD, SpotBugs y gitleaks, previstos en la guía de la Semana 7, no están en el `pom.xml`. | Deliberada e imprudente | Cada revisión comprueba el formato y las reglas R01 a R10 de memoria (unos 15 minutos por solicitud), y un secreto subido por error no lo detecta nadie. | 6 h | Agregar los complementos a `mvn verify` y corregir lo que reporten la primera vez. |
| 6 | **DT-06. Rol verificado solo en la interfaz.** `PrincipalController` deshabilita las opciones del menú según el rol, pero los DAO no comprueban quién llama (hallazgo H1 de la Semana 13). | Inadvertida y prudente | Cada opción nueva del menú tiene que acordarse de deshabilitarse; si una lo olvida, cualquier rol puede usarla. | 4 h | Un componente central que reciba el usuario de la sesión y rechace la operación si el rol no corresponde, llamado desde cada operación de escritura. |
| 7 | **DT-07. Modelo atado a JavaFX.** `Curso` usa propiedades de JavaFX (`StringProperty`, `IntegerProperty`) en lugar de tipos simples de Java. | Inadvertida y prudente | La API web de la Semana 12 no puede reutilizar el modelo sin cargar JavaFX, y cada clase nueva que siga el ejemplo de `Curso` agranda el problema. | 4 h | `Curso` con tipos simples de Java; las propiedades observables quedan en la capa de vista, donde las necesita la tabla. |

## Cómo se paga

- **DT-01** se paga ahora, al construir la matrícula (HU-04.1), porque escribir esa transacción sobre la conexión compartida sería sumar deuda encima de deuda.
- **DT-02 y DT-03** se pagan juntas en la siguiente versión: la primera es la condición para que la segunda sea posible.
- **DT-04 a DT-07** se pagan reservando cerca del 20 % de cada sprint de la siguiente versión, en ese orden.

La suma de lo que cuesta resolverlas es de 41 horas, cerca de un sprint del equipo. Ni se ignora ni se detiene el proyecto para pagarla de golpe.
