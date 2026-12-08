package edu.uni.controlador;

import edu.uni.datos.CursoDAO;
import edu.uni.modelo.Curso;
import edu.uni.modelo.ReglasCurso;
import java.net.URL;
import java.sql.SQLException;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Controla la pantalla de mantenimiento de cursos de la oferta académica (HU-02, CU-07). */
public class CursoController implements Initializable {
    private static final System.Logger LOG = System.getLogger(CursoController.class.getName());

    @FXML private TableView<Curso> tablaCursos;
    @FXML private TableColumn<Curso, String> colCodigo;
    @FXML private TableColumn<Curso, String> colNombre;
    @FXML private TableColumn<Curso, Number> colCreditos;
    @FXML private TableColumn<Curso, Number> colCiclo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCreditos;
    @FXML private TextField txtCiclo;

    private final CursoDAO dao = new CursoDAO();
    private Curso seleccionado;

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        colCodigo.setCellValueFactory(celda -> celda.getValue().codigoProperty());
        colNombre.setCellValueFactory(celda -> celda.getValue().nombreProperty());
        colCreditos.setCellValueFactory(celda -> celda.getValue().creditosProperty());
        colCiclo.setCellValueFactory(celda -> celda.getValue().cicloProperty());
        tablaCursos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, nuevo) -> mostrarEnFormulario(nuevo));
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            tablaCursos.setItems(dao.listar());
        } catch (SQLException e) {
            mostrarError("No se pudo cargar la lista de cursos.", e);
        }
    }

    private void mostrarEnFormulario(Curso curso) {
        seleccionado = curso;
        if (curso == null) {
            return;
        }
        txtCodigo.setText(curso.getCodigo());
        txtNombre.setText(curso.getNombre());
        txtCreditos.setText(String.valueOf(curso.getCreditos()));
        txtCiclo.setText(String.valueOf(curso.getCiclo()));
    }

    @FXML
    private void onNuevo() {
        tablaCursos.getSelectionModel().clearSelection();
        seleccionado = null;
        txtCodigo.clear();
        txtNombre.clear();
        txtCreditos.clear();
        txtCiclo.clear();
        txtCodigo.requestFocus();
    }

    @FXML
    private void onGuardar() {
        String error = ReglasCurso.validar(txtCodigo.getText(), txtNombre.getText(),
                txtCreditos.getText(), txtCiclo.getText());
        if (error != null) {
            Avisos.mostrar(Alert.AlertType.WARNING, error);
            return;
        }
        Curso curso = leerFormulario();
        try {
            if (seleccionado == null) {
                dao.insertar(curso);
            } else {
                dao.actualizar(curso);
            }
            cargarTabla();
            onNuevo();
        } catch (SQLException e) {
            if (CursoDAO.esCodigoDuplicado(e)) {
                Avisos.mostrar(Alert.AlertType.WARNING,
                        "Ya existe un curso con el código " + curso.getCodigo() + ".");
            } else {
                mostrarError("No se pudo guardar el curso.", e);
            }
        }
    }

    @FXML
    private void onEliminar() {
        if (seleccionado == null) {
            Avisos.mostrar(Alert.AlertType.INFORMATION,
                    "Seleccione en la tabla el curso que desea eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el curso " + seleccionado.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        if (Avisos.mostrar(confirmacion).orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        try {
            dao.eliminar(seleccionado.getIdCurso());
            cargarTabla();
            onNuevo();
        } catch (SQLException e) {
            if (CursoDAO.tieneSecciones(e)) {
                Avisos.mostrar(Alert.AlertType.WARNING, "No se puede eliminar el curso "
                        + seleccionado.getCodigo() + " porque tiene secciones registradas.");
            } else {
                mostrarError("No se pudo eliminar el curso.", e);
            }
        }
    }

    private Curso leerFormulario() {
        int id = seleccionado == null ? 0 : seleccionado.getIdCurso();
        return new Curso(id,
                txtCodigo.getText().strip().toUpperCase(Locale.ROOT),
                txtNombre.getText().strip(),
                Integer.parseInt(txtCreditos.getText().strip()),
                Integer.parseInt(txtCiclo.getText().strip()));
    }

    /** Muestra un mensaje genérico y deja el detalle técnico en el registro, como pide la guía 5. */
    private void mostrarError(String mensaje, Exception e) {
        LOG.log(System.Logger.Level.ERROR, mensaje, e);
        Avisos.mostrar(Alert.AlertType.ERROR,
                mensaje + " Intente de nuevo o avise al administrador.");
    }
}
