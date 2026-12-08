package edu.uni.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import edu.uni.modelo.MatriculaActiva;
import edu.uni.modelo.ReglasMatricula;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de integración de la matrícula contra SQL Server (HU-04.1, HU-04.2 y HU-04.3).
 *
 * <p>Necesitan db.properties en la carpeta del proyecto. Donde no existe, como en GitHub Actions,
 * se omiten. Trabajan en el periodo 2099-1 con cursos ZIT y estudiantes 9999000nZ que crean al
 * empezar y borran al terminar, así que no tocan los datos de ejemplo.
 */
class MatriculaDAOTest {
    private static final String PERIODO = "2099-1";
    private static final String CORREO_DOCENTE = "zit.prueba@uni.edu.pe";

    private final MatriculaDAO dao = new MatriculaDAO();

    @BeforeAll
    static void crearDatos() throws SQLException {
        assumeTrue(ConexionBD.configurada(),
                "Sin db.properties: se omiten las pruebas con SQL Server.");
        borrarDatos();
        try (Connection con = ConexionBD.abrir()) {
            ejecutar(con, "INSERT INTO Docente (nombres, apellidos, correo) "
                    + "VALUES ('Docente', 'De Prueba', ?)", CORREO_DOCENTE);
            for (int n = 1; n <= 6; n++) {
                ejecutar(con, "INSERT INTO Estudiante (codigo, nombres, apellidos, correo) "
                        + "VALUES (?, 'Estudiante', 'De Prueba', ?)",
                        codigo(n), "zit" + n + "@uni.pe");
            }
            crearSeccion(con, "ZIT01", 4, "A", 5, 5);
            crearSeccion(con, "ZIT02", 3, "A", 1, 1);
            crearSeccion(con, "ZIT02", 3, "B", 1, 0);
            crearSeccion(con, "ZIT03", 6, "A", 5, 5);
            crearSeccion(con, "ZIT04", 6, "A", 5, 5);
            crearSeccion(con, "ZIT05", 6, "A", 5, 5);
            crearSeccion(con, "ZIT06", 5, "A", 5, 5);
            crearSeccion(con, "ZIT07", 4, "A", 5, 5);
        }
    }

    @AfterAll
    static void limpiar() throws SQLException {
        if (ConexionBD.configurada()) {
            borrarDatos();
        }
    }

    @Test
    @DisplayName("IT-01 Matrícula válida: queda registrada y la sección tiene una vacante menos")
    void matriculaValida() throws SQLException {
        int estudiante = idEstudiante(1);
        int seccion = idSeccion("ZIT01", "A");
        int antes = vacantes(seccion);

        assertNull(dao.matricular(estudiante, seccion));

        assertEquals(antes - 1, vacantes(seccion));
        List<MatriculaActiva> activas = dao.listarActivas(estudiante, PERIODO);
        assertEquals(1, activas.size());
        assertEquals("ZIT01", activas.get(0).codigoCurso());
    }

    @Test
    @DisplayName("IT-02 Segunda matrícula en el mismo curso: se rechaza sin descontar vacante")
    void matriculaRepetida() throws SQLException {
        int estudiante = idEstudiante(2);
        int seccion = idSeccion("ZIT01", "A");
        assertNull(dao.matricular(estudiante, seccion));
        int antes = vacantes(seccion);

        String rechazo = dao.matricular(estudiante, seccion);

        assertEquals("El estudiante ya está matriculado en ZIT01, sección A.", rechazo);
        assertEquals(antes, vacantes(seccion));
        assertEquals(1, dao.listarActivas(estudiante, PERIODO).size());
    }

    @Test
    @DisplayName("IT-03 Dos pedidos simultáneos por la última vacante: solo uno se registra")
    void ultimaVacanteSimultanea() throws Exception {
        int seccion = idSeccion("ZIT02", "A");
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        try {
            List<Future<String>> resultados = new ArrayList<>();
            for (int n = 3; n <= 4; n++) {
                int estudiante = idEstudiante(n);
                Callable<String> pedido = () -> {
                    salida.await();
                    return dao.matricular(estudiante, seccion);
                };
                resultados.add(hilos.submit(pedido));
            }
            salida.countDown();
            List<String> rechazos = new ArrayList<>();
            for (Future<String> resultado : resultados) {
                rechazos.add(resultado.get());
            }

            assertEquals(1, rechazos.stream().filter(r -> r == null).count());
            assertTrue(rechazos.contains(ReglasMatricula.SIN_VACANTES));
            assertEquals(0, vacantes(seccion));
            assertEquals(1, matriculasActivas(seccion));
        } finally {
            hilos.shutdownNow();
        }
    }

    @Test
    @DisplayName("IT-04 Sección sin vacantes: se rechaza y no registra nada")
    void seccionSinVacantes() throws SQLException {
        int estudiante = idEstudiante(6);
        int seccion = idSeccion("ZIT02", "B");

        assertEquals(ReglasMatricula.SIN_VACANTES, dao.matricular(estudiante, seccion));

        assertEquals(0, vacantes(seccion));
        assertEquals(0, matriculasActivas(seccion));
    }

    @Test
    @DisplayName("IT-05 Límite de créditos: 23 se rechaza y 22 se acepta")
    void limiteDeCreditos() throws SQLException {
        int estudiante = idEstudiante(5);
        assertNull(dao.matricular(estudiante, idSeccion("ZIT03", "A")));
        assertNull(dao.matricular(estudiante, idSeccion("ZIT04", "A")));
        assertNull(dao.matricular(estudiante, idSeccion("ZIT05", "A")));
        int seccionDe5 = idSeccion("ZIT06", "A");

        String rechazo = dao.matricular(estudiante, seccionDe5);

        assertEquals("Con este curso la matrícula suma 23 créditos y el límite del periodo es 22.",
                rechazo);
        assertEquals(5, vacantes(seccionDe5));
        assertNull(dao.matricular(estudiante, idSeccion("ZIT07", "A")));
        int total = dao.listarActivas(estudiante, PERIODO).stream()
                .mapToInt(MatriculaActiva::creditos).sum();
        assertEquals(22, total);
    }

    private static String codigo(int n) {
        return "9999000" + n + "Z";
    }

    private static void crearSeccion(Connection con, String curso, int creditos, String letra,
            int capacidad, int vacantes) throws SQLException {
        ejecutar(con, "IF NOT EXISTS (SELECT 1 FROM Curso WHERE codigo = ?) "
                + "INSERT INTO Curso (codigo, nombre, creditos, ciclo) "
                + "VALUES (?, 'Curso de prueba', ?, 1)",
                curso, curso, creditos);
        ejecutar(con, "INSERT INTO Seccion "
                + "(idCurso, idDocente, periodo, letra, capacidad, vacantes) "
                + "SELECT c.idCurso, d.idDocente, ?, ?, ?, ? FROM Curso c, Docente d "
                + "WHERE c.codigo = ? AND d.correo = ?",
                PERIODO, letra, capacidad, vacantes, curso, CORREO_DOCENTE);
    }

    private static void borrarDatos() throws SQLException {
        String seccionesDePrueba = "SELECT s.idSeccion FROM Seccion s "
                + "JOIN Curso c ON c.idCurso = s.idCurso WHERE c.codigo LIKE 'ZIT%'";
        try (Connection con = ConexionBD.abrir()) {
            ejecutar(con, "DELETE FROM Matricula WHERE idSeccion IN (" + seccionesDePrueba + ")");
            ejecutar(con, "DELETE FROM Seccion WHERE idSeccion IN (" + seccionesDePrueba + ")");
            ejecutar(con, "DELETE FROM Curso WHERE codigo LIKE 'ZIT%'");
            ejecutar(con, "DELETE FROM Matricula WHERE idEstudiante IN "
                    + "(SELECT idEstudiante FROM Estudiante WHERE codigo LIKE '9999000_Z')");
            ejecutar(con, "DELETE FROM Estudiante WHERE codigo LIKE '9999000_Z'");
            ejecutar(con, "DELETE FROM Docente WHERE correo = ?", CORREO_DOCENTE);
        }
    }

    private static void ejecutar(Connection con, String sql, Object... parametros)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            ps.executeUpdate();
        }
    }

    private static int consultarEntero(String sql, Object... parametros) throws SQLException {
        try (Connection con = ConexionBD.abrir();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "La consulta no devolvió filas: " + sql);
                return rs.getInt(1);
            }
        }
    }

    private static int idEstudiante(int n) throws SQLException {
        return consultarEntero("SELECT idEstudiante FROM Estudiante WHERE codigo = ?", codigo(n));
    }

    private static int idSeccion(String curso, String letra) throws SQLException {
        return consultarEntero("SELECT s.idSeccion FROM Seccion s "
                + "JOIN Curso c ON c.idCurso = s.idCurso "
                + "WHERE c.codigo = ? AND s.letra = ? AND s.periodo = ?", curso, letra, PERIODO);
    }

    private static int vacantes(int idSeccion) throws SQLException {
        return consultarEntero("SELECT vacantes FROM Seccion WHERE idSeccion = ?", idSeccion);
    }

    private static int matriculasActivas(int idSeccion) throws SQLException {
        return consultarEntero("SELECT COUNT(*) FROM Matricula "
                + "WHERE idSeccion = ? AND estado = 'ACTIVA'", idSeccion);
    }
}
