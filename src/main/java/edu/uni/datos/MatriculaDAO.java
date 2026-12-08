package edu.uni.datos;

import edu.uni.modelo.Estudiante;
import edu.uni.modelo.MatriculaActiva;
import edu.uni.modelo.ReglasMatricula;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Registro de matrículas (HU-04.1, HU-04.2 y HU-04.3).
 *
 * <p>La matrícula es una sola transacción: o se descuenta la vacante y se registra la matrícula,
 * o no cambia nada. Para que dos pedidos simultáneos no rompan las reglas, la transacción bloquea
 * primero la fila del estudiante y después la de la sección. Dos pedidos por la última vacante se
 * atienden uno detrás del otro, y el segundo ya ve la sección sin vacantes.
 */
public class MatriculaDAO {

    /** Datos de la sección que la transacción necesita para aplicar las reglas. */
    private record DatosSeccion(int idCurso, String codigoCurso, String periodo, int creditos,
            int vacantes) {
    }

    /**
     * Busca un estudiante por su código UNI.
     *
     * @param codigo código del estudiante, por ejemplo 20261001A
     * @return el estudiante, o vacío si no existe
     * @throws SQLException si falla la conexión o la consulta
     */
    public Optional<Estudiante> buscarEstudiante(String codigo) throws SQLException {
        String sql = "SELECT idEstudiante, codigo, nombres, apellidos, correo "
                + "FROM Estudiante WHERE codigo = ?";
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Estudiante(rs.getInt("idEstudiante"),
                        rs.getString("codigo"), rs.getString("nombres"),
                        rs.getString("apellidos"), rs.getString("correo")));
            }
        }
    }

    /**
     * Devuelve las matrículas activas del estudiante en un periodo.
     *
     * @param idEstudiante identificador del estudiante
     * @param periodo periodo académico, por ejemplo 2026-2
     * @return matrículas activas ordenadas por ciclo y código del curso
     * @throws SQLException si falla la conexión o la consulta
     */
    public List<MatriculaActiva> listarActivas(int idEstudiante, String periodo)
            throws SQLException {
        String sql = "SELECT m.idMatricula, c.codigo, c.nombre, s.letra, c.creditos, "
                + "d.apellidos + ', ' + d.nombres AS docente, "
                + OfertaDAO.HORARIO_SECCION + " AS horario "
                + "FROM Matricula m "
                + "JOIN Seccion s ON s.idSeccion = m.idSeccion "
                + "JOIN Curso c ON c.idCurso = s.idCurso "
                + "JOIN Docente d ON d.idDocente = s.idDocente "
                + "WHERE m.idEstudiante = ? AND m.estado = 'ACTIVA' AND s.periodo = ? "
                + "ORDER BY c.ciclo, c.codigo";
        List<MatriculaActiva> activas = new ArrayList<>();
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setString(2, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    activas.add(new MatriculaActiva(rs.getInt("idMatricula"),
                            rs.getString("codigo"), rs.getString("nombre"),
                            rs.getString("letra"), rs.getInt("creditos"),
                            rs.getString("docente"),
                            OfertaDAO.textoHorario(rs.getString("horario"))));
                }
            }
        }
        return activas;
    }

    /**
     * Matricula al estudiante en la sección, si las reglas lo permiten.
     *
     * @param idEstudiante identificador del estudiante
     * @param idSeccion identificador de la sección
     * @return el motivo del rechazo, o {@code null} si la matrícula quedó registrada
     * @throws SQLException si falla la conexión o una sentencia; en ese caso no se registra nada
     */
    public String matricular(int idEstudiante, int idSeccion) throws SQLException {
        try (Connection con = ConexionBD.abrir()) {
            con.setAutoCommit(false);
            try {
                String rechazo = registrar(con, idEstudiante, idSeccion);
                if (rechazo == null) {
                    con.commit();
                } else {
                    con.rollback();
                }
                return rechazo;
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException errorAlDeshacer) {
                    e.addSuppressed(errorAlDeshacer);
                }
                throw e;
            }
        }
    }

    /** Pasos de la matrícula, dentro de la transacción que abre {@link #matricular}. */
    private String registrar(Connection con, int idEstudiante, int idSeccion) throws SQLException {
        if (!bloquearEstudiante(con, idEstudiante)) {
            return "No existe el estudiante.";
        }
        Optional<DatosSeccion> encontrada = bloquearSeccion(con, idSeccion);
        if (encontrada.isEmpty()) {
            return "No existe la sección.";
        }
        DatosSeccion seccion = encontrada.get();
        Optional<String> letraActual = seccionDelCurso(con, idEstudiante, seccion);
        if (letraActual.isPresent()) {
            return "El estudiante ya está matriculado en " + seccion.codigoCurso() + ", sección "
                    + letraActual.get() + ".";
        }
        String rechazo = ReglasMatricula.verificar(seccion.vacantes(),
                creditosActivos(con, idEstudiante, seccion.periodo()), seccion.creditos());
        if (rechazo != null) {
            return rechazo;
        }
        if (!descontarVacante(con, idSeccion)) {
            return ReglasMatricula.SIN_VACANTES;
        }
        insertar(con, idEstudiante, idSeccion);
        return null;
    }

    /** Bloquea al estudiante: sus matrículas simultáneas se atienden una detrás de otra. */
    private boolean bloquearEstudiante(Connection con, int idEstudiante) throws SQLException {
        String sql = "SELECT idEstudiante FROM Estudiante WITH (UPDLOCK, ROWLOCK) "
                + "WHERE idEstudiante = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Bloquea la sección y lee sus vacantes: nadie más las cambia hasta el fin de la operación. */
    private Optional<DatosSeccion> bloquearSeccion(Connection con, int idSeccion)
            throws SQLException {
        String sql = "SELECT s.idCurso, c.codigo, s.periodo, c.creditos, s.vacantes "
                + "FROM Seccion s WITH (UPDLOCK, ROWLOCK) "
                + "JOIN Curso c ON c.idCurso = s.idCurso "
                + "WHERE s.idSeccion = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSeccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new DatosSeccion(rs.getInt("idCurso"),
                        rs.getString("codigo"), rs.getString("periodo"),
                        rs.getInt("creditos"), rs.getInt("vacantes")));
            }
        }
    }

    /** Letra de la sección del mismo curso en la que el estudiante ya está matriculado. */
    private Optional<String> seccionDelCurso(Connection con, int idEstudiante, DatosSeccion seccion)
            throws SQLException {
        String sql = "SELECT TOP (1) s.letra FROM Matricula m "
                + "JOIN Seccion s ON s.idSeccion = m.idSeccion "
                + "WHERE m.idEstudiante = ? AND m.estado = 'ACTIVA' "
                + "AND s.idCurso = ? AND s.periodo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, seccion.idCurso());
            ps.setString(3, seccion.periodo());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString("letra")) : Optional.empty();
            }
        }
    }

    /** Suma los créditos de las matrículas activas del estudiante en el periodo (HU-04.3). */
    private int creditosActivos(Connection con, int idEstudiante, String periodo)
            throws SQLException {
        String sql = "SELECT COALESCE(SUM(c.creditos), 0) FROM Matricula m "
                + "JOIN Seccion s ON s.idSeccion = m.idSeccion "
                + "JOIN Curso c ON c.idCurso = s.idCurso "
                + "WHERE m.idEstudiante = ? AND m.estado = 'ACTIVA' AND s.periodo = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setString(2, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Descuenta una vacante solo si todavía queda alguna (RF-01), como en 04_consultas.sql.
     *
     * @return false si la sección ya no tenía vacantes
     */
    private boolean descontarVacante(Connection con, int idSeccion) throws SQLException {
        String sql = "UPDATE Seccion SET vacantes = vacantes - 1 "
                + "WHERE idSeccion = ? AND vacantes > 0";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idSeccion);
            return ps.executeUpdate() == 1;
        }
    }

    private void insertar(Connection con, int idEstudiante, int idSeccion) throws SQLException {
        String sql = "INSERT INTO Matricula (idEstudiante, idSeccion) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstudiante);
            ps.setInt(2, idSeccion);
            ps.executeUpdate();
        }
    }
}
