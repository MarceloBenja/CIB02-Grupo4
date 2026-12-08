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
}
