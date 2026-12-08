package edu.uni.modelo;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Criterios para filtrar la oferta académica (HU-03, CU-01).
 *
 * <p>La búsqueda compara el texto con el código y el nombre del curso sin distinguir mayúsculas ni
 * tildes: "calculo" encuentra "Cálculo Diferencial".
 *
 * @param ciclo ciclo que se muestra, o {@code null} para mostrar todos
 * @param texto parte del código o del nombre del curso; vacío o {@code null} para no buscar
 * @param soloConVacantes true para ocultar las secciones sin vacantes
 */
public record FiltroOferta(Integer ciclo, String texto, boolean soloConVacantes) {
    private static final Pattern MARCAS = Pattern.compile("\\p{M}+");

    /**
     * Indica si la sección cumple los tres criterios.
     *
     * @param seccion sección de la oferta
     * @return true si la sección se muestra
     */
    public boolean acepta(SeccionOferta seccion) {
        if (ciclo != null && seccion.ciclo() != ciclo) {
            return false;
        }
        if (soloConVacantes && seccion.vacantes() <= 0) {
            return false;
        }
        String buscado = normalizar(texto);
        return buscado.isEmpty()
                || normalizar(seccion.codigoCurso()).contains(buscado)
                || normalizar(seccion.nombreCurso()).contains(buscado);
    }

    /** Quita espacios de los extremos, tildes y mayúsculas. */
    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = MARCAS.matcher(Normalizer.normalize(texto.strip(), Normalizer.Form.NFD))
                .replaceAll("");
        return sinTildes.toLowerCase(Locale.ROOT);
    }
}
