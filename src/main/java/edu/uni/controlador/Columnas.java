package edu.uni.controlador;

import java.util.function.Function;
import java.util.function.ToIntFunction;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;

/** Llena las columnas de una tabla con los datos de un registro del modelo. */
final class Columnas {

    private Columnas() {
    }

    /**
     * Muestra en la columna el texto que devuelve la función para cada fila.
     *
     * @param columna columna de la tabla
     * @param valor dato de la fila que se muestra
     */
    static <S> void texto(TableColumn<S, String> columna, Function<S, String> valor) {
        columna.setCellValueFactory(
                celda -> new ReadOnlyStringWrapper(valor.apply(celda.getValue())));
    }

    /**
     * Muestra en la columna el número que devuelve la función; la columna se ordena como número.
     *
     * @param columna columna de la tabla
     * @param valor dato de la fila que se muestra
     */
    static <S> void numero(TableColumn<S, Integer> columna, ToIntFunction<S> valor) {
        columna.setCellValueFactory(
                celda -> new ReadOnlyObjectWrapper<>(valor.applyAsInt(celda.getValue())));
    }

    /**
     * Crea una columna de texto.
     *
     * @param titulo encabezado de la columna
     * @param ancho ancho preferido en píxeles
     * @param valor dato de la fila que se muestra
     * @return la columna lista para agregar a la tabla
     */
    static <S> TableColumn<S, String> texto(String titulo, double ancho,
            Function<S, String> valor) {
        TableColumn<S, String> columna = new TableColumn<>(titulo);
        columna.setPrefWidth(ancho);
        texto(columna, valor);
        return columna;
    }

    /**
     * Crea una columna numérica.
     *
     * @param titulo encabezado de la columna
     * @param ancho ancho preferido en píxeles
     * @param valor dato de la fila que se muestra
     * @return la columna lista para agregar a la tabla
     */
    static <S> TableColumn<S, Integer> numero(String titulo, double ancho, ToIntFunction<S> valor) {
        TableColumn<S, Integer> columna = new TableColumn<>(titulo);
        columna.setPrefWidth(ancho);
        numero(columna, valor);
        return columna;
    }
}
