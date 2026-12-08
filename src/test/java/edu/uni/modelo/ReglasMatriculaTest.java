package edu.uni.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Casos de prueba de RF-01, HU-04.1 y HU-04.3 (confirmar una matrícula), diseñados con partición
 * de equivalencia y valores límite. La tabla de casos está en docs/calidad/Casos_de_Prueba.md.
 */
@DisplayName("RF-01 Reglas de una matrícula")
class ReglasMatriculaTest {
    private static final String SIN_VACANTES = "La sección no tiene vacantes.";

    /** Partición de equivalencia: hay o no hay vacantes, y el total pasa o no pasa el límite. */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
        "CM-01 hay vacantes y el total no pasa el límite | 15 | 12 | 4 | ACEPTA",
        "CM-02 sección sin vacantes | 0 | 12 | 4 | SIN_VACANTES",
        "CM-03 el total pasa el límite | 15 | 20 | 5 | EXCEDE",
        "CM-04 sin vacantes y el total pasa el límite | 0 | 20 | 5 | SIN_VACANTES",
        "CM-05 primera matrícula del periodo | 15 | 0 | 6 | ACEPTA",
    })
    void particionDeEquivalencia(String caso, int vacantes, int activos, int curso,
            String esperado) {
        assertEquals(mensaje(esperado, activos + curso),
                ReglasMatricula.verificar(vacantes, activos, curso));
    }

    /** Valores límite de las vacantes: 0, 1 y 2. */
    @ParameterizedTest(name = "CM-06 vacantes = {0}: {1}")
    @CsvSource({"0, SIN_VACANTES", "1, ACEPTA", "2, ACEPTA"})
    void limitesDeVacantes(int vacantes, String esperado) {
        assertEquals(mensaje(esperado, 16), ReglasMatricula.verificar(vacantes, 12, 4));
    }

    /** Valores límite del total de créditos alrededor del límite de 22: 21, 22 y 23. */
    @ParameterizedTest(name = "CM-07 total de {0} créditos: {1}")
    @CsvSource({"21, ACEPTA", "22, ACEPTA", "23, EXCEDE"})
    void limitesDelTotalDeCreditos(int total, String esperado) {
        int activos = 18;
        assertEquals(mensaje(esperado, total),
                ReglasMatricula.verificar(10, activos, total - activos));
    }

    private static String mensaje(String clave, int total) {
        return switch (clave) {
            case "ACEPTA" -> null;
            case "SIN_VACANTES" -> SIN_VACANTES;
            case "EXCEDE" -> "Con este curso la matrícula suma " + total
                    + " créditos y el límite del periodo es 22.";
            default -> throw new IllegalArgumentException("Resultado desconocido: " + clave);
        };
    }
}
