package edu.uni.controlador;

import edu.uni.datos.MatriculaDAO;
import edu.uni.datos.OfertaDAO;
import edu.uni.modelo.Estudiante;
import edu.uni.modelo.MatriculaActiva;
import edu.uni.modelo.ReglasMatricula;
import edu.uni.modelo.SeccionOferta;
import edu.uni.modelo.Usuario;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.regex.Pattern;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controla la pantalla para registrar la matrícula (HU-04.1 y HU-04.3, CU-02).
 *
 * <p>El responsable de registros y el administrador buscan al estudiante por su código. Un
 * estudiante solo se matricula a sí mismo: su código es su usuario y no lo puede cambiar.
 */
public class MatriculaController implements Initializable {
    private static final System.Logger LOG = System.getLogger(MatriculaController.class.getName());
    private static final Pattern CODIGO_ESTUDIANTE = Pattern.compile("\\d{8}[A-Z]");
    private static final String PERIODO = ReglasMatricula.PERIODO_ACTUAL;

    @FXML private TextField txtCodigo;
    @FXML private Button btnBuscar;
    @FXML private Label lblEstudiante;
    @FXML private Label lblCreditos;
    @FXML private Label lblOferta;
    @FXML private TableView<SeccionOferta> tablaOferta;
    @FXML private TableColumn<SeccionOferta, String> colCodigo;
    @FXML private TableColumn<SeccionOferta, String> colCurso;
    @FXML private TableColumn<SeccionOferta, Integer> colCiclo;
    @FXML private TableColumn<SeccionOferta, Integer> colCreditos;
    @FXML private TableColumn<SeccionOferta, String> colSeccion;
    @FXML private TableColumn<SeccionOferta, String> colDocente;
    @FXML private TableColumn<SeccionOferta, String> colHorario;
    @FXML private TableColumn<SeccionOferta, String> colVacantes;
    @FXML private TableView<MatriculaActiva> tablaMatriculas;
    @FXML private TableColumn<MatriculaActiva, String> colMatCodigo;
    @FXML private TableColumn<MatriculaActiva, String> colMatCurso;
    @FXML private TableColumn<MatriculaActiva, String> colMatSeccion;
    @FXML private TableColumn<MatriculaActiva, Integer> colMatCreditos;
    @FXML private TableColumn<MatriculaActiva, String> colMatDocente;
    @FXML private TableColumn<MatriculaActiva, String> colMatHorario;

    private final OfertaDAO ofertaDao = new OfertaDAO();
    private final MatriculaDAO matriculaDao = new MatriculaDAO();
    private boolean buscaOtrosEstudiantes;
    private Estudiante estudiante;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        Columnas.texto(colCodigo, SeccionOferta::codigoCurso);
        Columnas.texto(colCurso, SeccionOferta::nombreCurso);
        Columnas.numero(colCiclo, SeccionOferta::ciclo);
        Columnas.numero(colCreditos, SeccionOferta::creditos);
        Columnas.texto(colSeccion, SeccionOferta::letra);
        Columnas.texto(colDocente, SeccionOferta::docente);
        Columnas.texto(colHorario, SeccionOferta::horario);
        Columnas.texto(colVacantes, SeccionOferta::vacantesTexto);
        Columnas.texto(colMatCodigo, MatriculaActiva::codigoCurso);
        Columnas.texto(colMatCurso, MatriculaActiva::nombreCurso);
        Columnas.texto(colMatSeccion, MatriculaActiva::letra);
        Columnas.numero(colMatCreditos, MatriculaActiva::creditos);
        Columnas.texto(colMatDocente, MatriculaActiva::docente);
        Columnas.texto(colMatHorario, MatriculaActiva::horario);
        lblOferta.setText("Oferta del periodo " + PERIODO);
        mostrarCreditos(0);
        cargarOferta();
    }

    /**
     * Prepara la pantalla según quién inició sesión.
     *
     * @param usuario usuario autenticado
     */
    public void iniciar(Usuario usuario) {
        buscaOtrosEstudiantes = usuario.getRol().puedeMatricularAOtros();
        if (buscaOtrosEstudiantes) {
            return;
        }
        txtCodigo.setText(usuario.getUsuario());
        txtCodigo.setEditable(false);
        txtCodigo.setFocusTraversable(false);
        btnBuscar.setVisible(false);
        btnBuscar.setManaged(false);
        buscar(usuario.getUsuario());
    }

    @FXML
    private void onBuscar() {
        if (!buscaOtrosEstudiantes) {
            return;
        }
        String codigo = txtCodigo.getText().strip().toUpperCase(Locale.ROOT);
        if (!CODIGO_ESTUDIANTE.matcher(codigo).matches()) {
            Avisos.mostrar(Alert.AlertType.WARNING,
                    "El código del estudiante tiene 8 dígitos y una letra, por ejemplo 20261001A.");
            return;
        }
        txtCodigo.setText(codigo);
        buscar(codigo);
    }

    private void buscar(String codigo) {
        try {
            Optional<Estudiante> encontrado = matriculaDao.buscarEstudiante(codigo);
            if (encontrado.isEmpty()) {
                quitarEstudiante();
                Avisos.mostrar(Alert.AlertType.WARNING,
                        "No hay ningún estudiante con el código " + codigo + ".");
                return;
            }
            estudiante = encontrado.get();
            lblEstudiante.setText(estudiante.getNombreCompleto());
            cargarMatriculas();
        } catch (SQLException e) {
            mostrarError("No se pudo buscar al estudiante.", e);
        }
    }

    @FXML
    private void onMatricular() {
        SeccionOferta seccion = tablaOferta.getSelectionModel().getSelectedItem();
        if (estudiante == null) {
            Avisos.mostrar(Alert.AlertType.INFORMATION,
                    "Busque primero al estudiante por su código.");
            return;
        }
        if (seccion == null) {
            Avisos.mostrar(Alert.AlertType.INFORMATION,
                    "Seleccione en la oferta la sección en la que se matricula.");
            return;
        }
        String curso = seccion.codigoCurso() + " " + seccion.nombreCurso() + ", sección "
                + seccion.letra();
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Matricular a "
                + estudiante.getNombreCompleto() + " en " + curso + " (" + seccion.creditos()
                + " créditos)?", ButtonType.YES, ButtonType.NO);
        if (Avisos.mostrar(confirmacion).orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            String rechazo = matriculaDao.matricular(estudiante.getId(), seccion.idSeccion());
            cargarOferta();
            cargarMatriculas();
            if (rechazo == null) {
                Avisos.mostrar(Alert.AlertType.INFORMATION,
                        "Matrícula registrada en " + curso + ".");
            } else {
                Avisos.mostrar(Alert.AlertType.WARNING,
                        "No se registró la matrícula en " + curso + ".\n" + rechazo);
            }
        } catch (SQLException e) {
            mostrarError("No se pudo registrar la matrícula. No se guardó ningún cambio.", e);
        }
    }

    private void cargarOferta() {
        try {
            tablaOferta.setItems(FXCollections.observableArrayList(ofertaDao.listar(PERIODO)));
        } catch (SQLException e) {
            mostrarError("No se pudo cargar la oferta del periodo.", e);
        }
    }

    private void cargarMatriculas() throws SQLException {
        List<MatriculaActiva> activas =
                matriculaDao.listarActivas(estudiante.getId(), PERIODO);
        tablaMatriculas.setItems(FXCollections.observableArrayList(activas));
        mostrarCreditos(activas.stream().mapToInt(MatriculaActiva::creditos).sum());
    }

    private void quitarEstudiante() {
        estudiante = null;
        lblEstudiante.setText("");
        tablaMatriculas.getItems().clear();
        mostrarCreditos(0);
    }

    private void mostrarCreditos(int creditos) {
        lblCreditos.setText("Créditos matriculados: " + creditos + " de "
                + ReglasMatricula.LIMITE_CREDITOS);
    }

    /** Muestra un mensaje genérico y deja el detalle técnico en el registro (guía 5). */
    private void mostrarError(String mensaje, Exception e) {
        LOG.log(System.Logger.Level.ERROR, mensaje, e);
        Avisos.mostrar(Alert.AlertType.ERROR,
                mensaje + " Intente de nuevo o avise al administrador.");
    }
}
