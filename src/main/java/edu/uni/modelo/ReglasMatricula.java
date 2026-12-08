package edu.uni.modelo;

/**
 * Reglas para aceptar la matrícula de un estudiante en una sección (RF-01, HU-04.1 y HU-04.3).
 *
 * <p>La operación de matrícula las consulta antes de registrar nada. El límite de créditos por
 * periodo es un valor fijo mientras no exista la configuración del periodo (HU-09).
 */
public final class ReglasMatricula {
    public static final int LIMITE_CREDITOS = 22;

    private ReglasMatricula() {
    }

    /**
     * Decide si la matrícula se puede registrar.
     *
     * @param vacantes vacantes que le quedan a la sección
     * @param creditosActivos créditos de las matrículas activas del estudiante en el periodo
     * @param creditosCurso créditos del curso de la sección
     * @return el motivo del rechazo, o {@code null} si la matrícula se puede registrar
     */
    public static String verificar(int vacantes, int creditosActivos, int creditosCurso) {
        if (vacantes <= 0) {
            return "La sección no tiene vacantes.";
        }
        int total = creditosActivos + creditosCurso;
        if (total > LIMITE_CREDITOS) {
            return "Con este curso la matrícula suma " + total + " créditos y el límite del periodo es "
                    + LIMITE_CREDITOS + ".";
        }
        return null;
    }
}
