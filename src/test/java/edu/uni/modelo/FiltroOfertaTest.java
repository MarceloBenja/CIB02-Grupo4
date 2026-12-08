package edu.uni.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Casos de prueba de HU-03 (consultar la oferta académica), diseñados con partición de
 * equivalencia y valores límite. La tabla de casos está en docs/calidad/Casos_de_Prueba.md.
 *
 * <p>La oferta de prueba es la de los datos de ejemplo del periodo 2026-2 (03_datos_ejemplo.sql).
 */
@DisplayName("HU-03 Filtro de la oferta académica")
class FiltroOfertaTest {
    private static final List<SeccionOferta> OFERTA = List.of(
            seccion("BIC01", "Introducción a la Computación", 1, "A", 3),
            seccion("BMA01", "Cálculo Diferencial", 1, "A", 12),
            seccion("BMA01", "Cálculo Diferencial", 1, "B", 0),
            seccion("BFI01", "Física I", 2, "A", 17),
            seccion("BMA02", "Cálculo Integral", 2, "A", 0),
            seccion("EE306", "Circuitos Eléctricos I", 4, "A", 7),
            seccion("EE306", "Circuitos Eléctricos I", 4, "B", 25),
            seccion("CIB02", "Ingeniería de Software", 8, "A", 4),
            seccion("EE458", "Sistemas de Control Digital", 8, "A", 10));

    /**
     * Partición de equivalencia. Columnas: caso, ciclo (vacío = todos), texto buscado, solo con
     * vacantes y secciones que deben quedar.
     */
    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', nullValues = "-", value = {
        "CF-01 sin filtros: todas las secciones | - | - | false | "
                + "BIC01A BMA01A BMA01B BFI01A BMA02A EE306A EE306B CIB02A EE458A",
        "CF-02 ciclo con secciones | 2 | - | false | BFI01A BMA02A",
        "CF-03 ciclo sin secciones | 5 | - | false | NINGUNA",
        "CF-04 parte del código, en minúsculas | - | ee3 | false | EE306A EE306B",
        "CF-05 parte del nombre, sin tildes | - | calculo | false | BMA01A BMA01B BMA02A",
        "CF-06 texto con espacios en los extremos | - | '  física  ' | false | BFI01A",
        "CF-07 texto que no está en ningún curso | - | química | false | NINGUNA",
        "CF-08 solo con vacantes | - | - | true | "
                + "BIC01A BMA01A BFI01A EE306A EE306B CIB02A EE458A",
        "CF-09 los tres filtros juntos | 1 | cálculo | true | BMA01A",
        "CF-10 texto de solo espacios: no filtra | 8 | '   ' | false | CIB02A EE458A",
    })
    void particionDeEquivalencia(String caso, Integer ciclo, String texto, boolean conVacantes,
            String esperado) {
        assertEquals(esperado, filtrar(new FiltroOferta(ciclo, texto, conVacantes), OFERTA));
    }

    /** Valores límite de las vacantes con "solo con vacantes": 0, 1 y 2. */
    @ParameterizedTest(name = "CF-11 vacantes = {0}: {1}")
    @CsvSource({"0, NINGUNA", "1, ZZZ01A", "2, ZZZ01A"})
    void limitesDeVacantes(int vacantes, String esperado) {
        List<SeccionOferta> una = List.of(seccion("ZZZ01", "Curso de prueba", 1, "A", vacantes));
        assertEquals(esperado, filtrar(new FiltroOferta(null, null, true), una));
    }

    private static String filtrar(FiltroOferta filtro, List<SeccionOferta> oferta) {
        String quedan = oferta.stream().filter(filtro::acepta)
                .map(s -> s.codigoCurso() + s.letra())
                .collect(Collectors.joining(" "));
        return quedan.isEmpty() ? "NINGUNA" : quedan;
    }

    private static SeccionOferta seccion(String codigo, String nombre, int ciclo, String letra,
            int vacantes) {
        return new SeccionOferta(0, codigo, nombre, ciclo, 4, letra, "Docente", vacantes, 40,
                "Lun 08:00-10:00");
    }
}
