package edu.uni.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Casos de prueba de HU-02 (registrar un curso de la oferta), diseñados con partición de
 * equivalencia y valores límite. La tabla de casos está en docs/calidad/Casos_de_Prueba.md.
 */
@DisplayName("HU-02 Reglas de un curso")
class ReglasCursoTest {
    private static final String CODIGO = "CIB02";
    private static final String NOMBRE = "Ingeniería de Software";
    private static final String CREDITOS = "3";
    private static final String CICLO = "6";

    private static final String ACEPTA = "acepta";
    private static final String OBLIGATORIOS = "El código y el nombre son obligatorios.";
    private static final String LONGITUD =
            "El código admite hasta 10 caracteres y el nombre hasta 100.";
    private static final String MAL_CREDITOS = "Los créditos deben ser un número entero de 1 a 6.";
    private static final String MAL_CICLO = "El ciclo debe ser un número entero de 1 a 10.";

    /** Partición de equivalencia: un caso por cada clase válida e inválida. */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', value = {
        "CC-01 todos los campos válidos | CIB02 | Ingeniería de Software | 3 | 6 | ACEPTA",
        "CC-02 código solo con espacios | '   ' | Ingeniería de Software | 3 | 6 | OBLIGATORIOS",
        "CC-03 código de 15 caracteres | A*15 | Ingeniería de Software | 3 | 6 | LONGITUD",
        "CC-04 nombre vacío | CIB02 | '' | 3 | 6 | OBLIGATORIOS",
        "CC-05 nombre de 150 caracteres | CIB02 | N*150 | 3 | 6 | LONGITUD",
        "CC-06 créditos negativos | CIB02 | Ingeniería de Software | -2 | 6 | MAL_CREDITOS",
        "CC-07 créditos mayores que 6 | CIB02 | Ingeniería de Software | 9 | 6 | MAL_CREDITOS",
        "CC-08 créditos no numéricos | CIB02 | Ingeniería de Software | tres | 6 | MAL_CREDITOS",
        "CC-09 ciclo negativo | CIB02 | Ingeniería de Software | 3 | -3 | MAL_CICLO",
        "CC-10 ciclo mayor que 10 | CIB02 | Ingeniería de Software | 3 | 15 | MAL_CICLO",
        "CC-11 ciclo con decimales | CIB02 | Ingeniería de Software | 3 | 2.5 | MAL_CICLO",
    })
    void particionDeEquivalencia(String caso, String codigo, String nombre, String creditos,
            String ciclo, String esperado) {
        assertEquals(mensaje(esperado),
                ReglasCurso.validar(texto(codigo), texto(nombre), creditos, ciclo));
    }

    /** Valores límite del largo del código: 0, 1 y 2, y 9, 10 y 11 caracteres. */
    @ParameterizedTest(name = "CC-12 código de {0} caracteres: {1}")
    @CsvSource({"0, OBLIGATORIOS", "1, ACEPTA", "2, ACEPTA", "9, ACEPTA", "10, ACEPTA",
        "11, LONGITUD"})
    void limitesDelCodigo(int largo, String esperado) {
        assertEquals(mensaje(esperado),
                ReglasCurso.validar("C".repeat(largo), NOMBRE, CREDITOS, CICLO));
    }

    /** Valores límite del largo del nombre: 0, 1 y 2, y 99, 100 y 101 caracteres. */
    @ParameterizedTest(name = "CC-13 nombre de {0} caracteres: {1}")
    @CsvSource({"0, OBLIGATORIOS", "1, ACEPTA", "2, ACEPTA", "99, ACEPTA", "100, ACEPTA",
        "101, LONGITUD"})
    void limitesDelNombre(int largo, String esperado) {
        assertEquals(mensaje(esperado),
                ReglasCurso.validar(CODIGO, "N".repeat(largo), CREDITOS, CICLO));
    }

    /** Valores límite de los créditos, en el rango de 1 a 6. */
    @ParameterizedTest(name = "CC-14 créditos = {0}: {1}")
    @CsvSource({"0, MAL_CREDITOS", "1, ACEPTA", "2, ACEPTA", "5, ACEPTA", "6, ACEPTA",
        "7, MAL_CREDITOS"})
    void limitesDeCreditos(String creditos, String esperado) {
        assertEquals(mensaje(esperado), ReglasCurso.validar(CODIGO, NOMBRE, creditos, CICLO));
    }

    /** Valores límite del ciclo, en el rango de 1 a 10. */
    @ParameterizedTest(name = "CC-15 ciclo = {0}: {1}")
    @CsvSource({"0, MAL_CICLO", "1, ACEPTA", "2, ACEPTA", "9, ACEPTA", "10, ACEPTA",
        "11, MAL_CICLO"})
    void limitesDelCiclo(String ciclo, String esperado) {
        assertEquals(mensaje(esperado), ReglasCurso.validar(CODIGO, NOMBRE, CREDITOS, ciclo));
    }

    /** Convierte "A*15" en quince letras A; cualquier otro texto se usa tal cual. */
    private static String texto(String valor) {
        int asterisco = valor.indexOf('*');
        if (asterisco == 1) {
            return valor.substring(0, 1).repeat(Integer.parseInt(valor.substring(2)));
        }
        return valor;
    }

    private static String mensaje(String clave) {
        return switch (clave) {
            case "ACEPTA" -> null;
            case "OBLIGATORIOS" -> OBLIGATORIOS;
            case "LONGITUD" -> LONGITUD;
            case "MAL_CREDITOS" -> MAL_CREDITOS;
            case "MAL_CICLO" -> MAL_CICLO;
            default -> throw new IllegalArgumentException("Resultado desconocido: " + clave);
        };
    }
}
