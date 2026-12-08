package edu.uni.datos;

import edu.uni.modelo.SeccionOferta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Consulta de la oferta académica de un periodo (CU-01): secciones con su docente y horario. */
public class OfertaDAO {
    /**
     * Horario de la sección {@code s} en una sola línea, por ejemplo "Lun 08:00-10:00, Mié
     * 08:00-10:00". Lo usa también MatriculaDAO para la lista de matrículas.
     */
    static final String HORARIO_SECCION = "(SELECT STRING_AGG(CONCAT("
            + "CHOOSE(h.diaSemana, N'Lun', N'Mar', N'Mié', N'Jue', N'Vie', N'Sáb'), N' ', "
            + "CONVERT(CHAR(5), h.horaInicio, 108), N'-', "
            + "CONVERT(CHAR(5), h.horaFin, 108)), N', ') "
            + "WITHIN GROUP (ORDER BY h.diaSemana, h.horaInicio) "
            + "FROM Horario h WHERE h.idSeccion = s.idSeccion)";

    /**
     * Devuelve las secciones del periodo ordenadas por ciclo, curso y letra.
     *
     * @param periodo periodo académico, por ejemplo 2026-2
     * @return secciones de la oferta, con o sin vacantes
     * @throws SQLException si falla la conexión o la consulta
     */
    public List<SeccionOferta> listar(String periodo) throws SQLException {
        String sql = "SELECT s.idSeccion, c.codigo, c.nombre, c.ciclo, c.creditos, s.letra, "
                + "d.apellidos + ', ' + d.nombres AS docente, s.vacantes, s.capacidad, "
                + HORARIO_SECCION + " AS horario "
                + "FROM Seccion s "
                + "JOIN Curso c ON c.idCurso = s.idCurso "
                + "JOIN Docente d ON d.idDocente = s.idDocente "
                + "WHERE s.periodo = ? "
                + "ORDER BY c.ciclo, c.codigo, s.letra";
        List<SeccionOferta> oferta = new ArrayList<>();
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, periodo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    oferta.add(new SeccionOferta(rs.getInt("idSeccion"), rs.getString("codigo"),
                            rs.getString("nombre"), rs.getInt("ciclo"), rs.getInt("creditos"),
                            rs.getString("letra"), rs.getString("docente"), rs.getInt("vacantes"),
                            rs.getInt("capacidad"), textoHorario(rs.getString("horario"))));
                }
            }
        }
        return oferta;
    }

    /** Una sección sin bloques de clase todavía no tiene horario publicado. */
    static String textoHorario(String horario) {
        return horario == null ? "Por publicar" : horario;
    }
}
