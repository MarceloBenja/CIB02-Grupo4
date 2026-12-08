package edu.uni.modelo;

/** Roles de usuario del sistema, los mismos de la Semana 2 y de la restricción CK_Usuario_rol. */
public enum Rol {
    ESTUDIANTE("Estudiante"),
    DOCENTE("Docente"),
    REGISTROS("Responsable de registros académicos"),
    ADMINISTRADOR("Administrador del sistema");

    private final String descripcion;

    Rol(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Indica si el rol mantiene la oferta académica (CU-07): cursos, secciones y horarios.
     *
     * @return true para el responsable de registros y el administrador
     */
    public boolean puedeGestionarOferta() {
        return this == REGISTROS || this == ADMINISTRADOR;
    }

    /**
     * Indica si el rol registra matrículas (CU-02).
     *
     * @return true para todos los roles menos el docente
     */
    public boolean puedeMatricular() {
        return this != DOCENTE;
    }

    /**
     * Indica si el rol puede matricular a cualquier estudiante. El estudiante solo se matricula a
     * sí mismo.
     *
     * @return true para el responsable de registros y el administrador
     */
    public boolean puedeMatricularAOtros() {
        return this == REGISTROS || this == ADMINISTRADOR;
    }
}
