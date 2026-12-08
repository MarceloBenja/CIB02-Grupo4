package edu.uni.controlador;

import edu.uni.modelo.SeccionOferta;
import java.util.List;
import java.util.Objects;
import javafx.css.PseudoClass;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

/**
 * Prepara una tabla con las secciones de la oferta. La usan la consulta de la oferta (HU-03) y la
 * matrícula (HU-04.1), así que las dos pantallas muestran las mismas columnas.
 */
final class TablaOferta {
    /** Estado de las filas de secciones sin vacantes; oferta.css las pinta en gris. */
    private static final PseudoClass SIN_VACANTES = PseudoClass.getPseudoClass("sin-vacantes");
    private static final String ESTILOS = "/edu/uni/vista/oferta.css";

    private TablaOferta() {
    }

    /**
     * Crea las columnas de la tabla y marca las secciones sin vacantes.
     *
     * @param tabla tabla declarada en la vista, sin columnas
     */
    static void preparar(TableView<SeccionOferta> tabla) {
        List<TableColumn<SeccionOferta, ?>> columnas = List.of(
                Columnas.texto("Código", 70, SeccionOferta::codigoCurso),
                Columnas.texto("Curso", 210, SeccionOferta::nombreCurso),
                Columnas.numero("Ciclo", 50, SeccionOferta::ciclo),
                Columnas.numero("Créditos", 65, SeccionOferta::creditos),
                Columnas.texto("Sección", 60, SeccionOferta::letra),
                Columnas.texto("Docente", 170, SeccionOferta::docente),
                Columnas.texto("Horario", 230, SeccionOferta::horario),
                Columnas.texto("Vacantes", 100, SeccionOferta::vacantesTexto));
        tabla.getColumns().setAll(columnas);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabla.getStylesheets().add(
                Objects.requireNonNull(TablaOferta.class.getResource(ESTILOS)).toExternalForm());
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(SeccionOferta seccion, boolean vacia) {
                super.updateItem(seccion, vacia);
                pseudoClassStateChanged(SIN_VACANTES,
                        !vacia && seccion != null && seccion.vacantes() <= 0);
            }
        });
    }
}
