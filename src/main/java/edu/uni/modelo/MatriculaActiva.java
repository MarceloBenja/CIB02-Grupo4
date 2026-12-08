package edu.uni.modelo;

/**
 * Matrícula activa de un estudiante en una sección del periodo.
 *
 * @param idMatricula identificador de la matrícula en la base de datos
 * @param codigoCurso código del curso
 * @param nombreCurso nombre del curso
 * @param letra letra de la sección
 * @param creditos créditos del curso
 * @param docente apellidos y nombres del docente
 * @param horario bloques de clase de la sección
 */
public record MatriculaActiva(int idMatricula, String codigoCurso, String nombreCurso, String letra,
        int creditos, String docente, String horario) {
}
