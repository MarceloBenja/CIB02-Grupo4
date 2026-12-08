package edu.uni.modelo;

/**
 * Sección de la oferta de un periodo, con lo que se necesita para elegirla (CU-01 y CU-02).
 *
 * @param idSeccion identificador de la sección en la base de datos
 * @param codigoCurso código del curso, por ejemplo CIB02
 * @param nombreCurso nombre del curso
 * @param ciclo ciclo del plan de estudios al que pertenece el curso
 * @param creditos créditos del curso
 * @param letra letra de la sección, por ejemplo A
 * @param docente apellidos y nombres del docente
 * @param vacantes vacantes que le quedan a la sección
 * @param capacidad capacidad de la sección
 * @param horario bloques de clase, por ejemplo "Lun 08:00-10:00, Mié 08:00-10:00"
 */
public record SeccionOferta(int idSeccion, String codigoCurso, String nombreCurso, int ciclo,
        int creditos, String letra, String docente, int vacantes, int capacidad, String horario) {

    /**
     * Describe las vacantes como se muestran en la oferta.
     *
     * @return "Sin vacantes", o las vacantes y la capacidad, por ejemplo "4 de 35"
     */
    public String vacantesTexto() {
        return vacantes > 0 ? vacantes + " de " + capacidad : "Sin vacantes";
    }
}
