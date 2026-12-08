package edu.uni.modelo;

/**
 * Reglas que debe cumplir un curso de la oferta antes de guardarse (HU-02, CU-07).
 *
 * <p>Están fuera del controlador para poder probarlas sin abrir la pantalla ni la base de datos.
 * La tabla Curso repite los rangos con restricciones CHECK, así que un dato inválido tampoco
 * entra si alguien escribe en la base por otro camino.
 */
public final class ReglasCurso {
    public static final int CODIGO_MAX = 10;
    public static final int NOMBRE_MAX = 100;
    public static final int CREDITOS_MIN = 1;
    public static final int CREDITOS_MAX = 6;
    public static final int CICLO_MIN = 1;
    public static final int CICLO_MAX = 10;

    private ReglasCurso() {
    }

    /**
     * Revisa los datos del formulario de cursos tal como los escribió el usuario.
     *
     * @param codigo código del curso; se ignoran los espacios de los extremos
     * @param nombre nombre del curso; se ignoran los espacios de los extremos
     * @param creditos texto del campo de créditos
     * @param ciclo texto del campo de ciclo
     * @return el primer problema encontrado, o {@code null} si los datos son válidos
     */
    public static String validar(String codigo, String nombre, String creditos, String ciclo) {
        String codigoLimpio = limpiar(codigo);
        String nombreLimpio = limpiar(nombre);
        if (codigoLimpio.isEmpty() || nombreLimpio.isEmpty()) {
            return "El código y el nombre son obligatorios.";
        }
        if (codigoLimpio.length() > CODIGO_MAX || nombreLimpio.length() > NOMBRE_MAX) {
            return "El código admite hasta " + CODIGO_MAX + " caracteres y el nombre hasta "
                    + NOMBRE_MAX + ".";
        }
        if (!enRango(creditos, CREDITOS_MIN, CREDITOS_MAX)) {
            return "Los créditos deben ser un número entero de " + CREDITOS_MIN + " a "
                    + CREDITOS_MAX + ".";
        }
        if (!enRango(ciclo, CICLO_MIN, CICLO_MAX)) {
            return "El ciclo debe ser un número entero de " + CICLO_MIN + " a " + CICLO_MAX + ".";
        }
        return null;
    }

    private static String limpiar(String texto) {
        return texto == null ? "" : texto.strip();
    }

    private static boolean enRango(String texto, int minimo, int maximo) {
        try {
            int valor = Integer.parseInt(limpiar(texto));
            return valor >= minimo && valor <= maximo;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
