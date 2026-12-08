package edu.uni.controlador;

import edu.uni.modelo.Usuario;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/** Controla el menú de la ventana principal. */
public class PrincipalController {
    private static final System.Logger LOG = System.getLogger(PrincipalController.class.getName());
    private static final String VISTA_CURSOS = "/edu/uni/vista/Curso.fxml";
    private static final String VISTA_MATRICULA = "/edu/uni/vista/Matricula.fxml";
    private static final String VISTA_OFERTA = "/edu/uni/vista/Oferta.fxml";

    @FXML private BorderPane panelPrincipal;
    @FXML private Label lblSesion;
    @FXML private MenuItem itemCursos;
    @FXML private MenuItem itemSecciones;
    @FXML private MenuItem itemRegistrarMatricula;

    private Usuario usuario;

    /**
     * Prepara la ventana para el usuario que inició sesión. Solo el responsable de registros y el
     * administrador pueden mantener la oferta académica; para los demás esas opciones quedan
     * deshabilitadas (HU-01: cada usuario ve solo lo que le corresponde).
     *
     * @param usuario usuario autenticado
     */
    public void iniciarSesion(Usuario usuario) {
        this.usuario = usuario;
        lblSesion.setText("Sesión iniciada: " + usuario.getUsuario() + " ("
                + usuario.getRol().getDescripcion() + ")");
        boolean gestionaOferta = usuario.getRol().puedeGestionarOferta();
        itemCursos.setDisable(!gestionaOferta);
        itemSecciones.setDisable(!gestionaOferta);
        itemRegistrarMatricula.setDisable(!usuario.getRol().puedeMatricular());
    }

    @FXML
    private void onCerrarSesion() {
        try {
            Navegacion.mostrarLogin((Stage) panelPrincipal.getScene().getWindow());
        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "No se pudo volver al inicio de sesión", e);
            Avisos.mostrar(Alert.AlertType.ERROR, "No se pudo cerrar la sesión.");
        }
    }

    @FXML
    private void onSalir() {
        Platform.exit();
    }

    /** Opciones de módulos que se construyen en los próximos sprints. */
    @FXML
    private void onEnConstruccion(ActionEvent evento) {
        String opcion = ((MenuItem) evento.getSource()).getText();
        Avisos.mostrar(Alert.AlertType.INFORMATION,
                "La opción \"" + opcion + "\" estará disponible en un próximo sprint.");
    }

    /** Muestra la consulta de la oferta académica, disponible para todos los roles (HU-03). */
    @FXML
    private void onConsultarOferta() {
        try {
            mostrarVista(VISTA_OFERTA);
        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "No se pudo abrir la vista de la oferta", e);
            Avisos.mostrar(Alert.AlertType.ERROR, "No se pudo abrir la consulta de la oferta.");
        }
    }

    /** Muestra el mantenimiento de cursos en el centro de la ventana principal. */
    @FXML
    private void onCursos() {
        try {
            mostrarVista(VISTA_CURSOS);
        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "No se pudo abrir la vista de cursos", e);
            Avisos.mostrar(Alert.AlertType.ERROR, "No se pudo abrir la pantalla de cursos.");
        }
    }

    /** Muestra la pantalla para registrar la matrícula, preparada para el usuario de la sesión. */
    @FXML
    private void onRegistrarMatricula() {
        try {
            MatriculaController matricula = mostrarVista(VISTA_MATRICULA);
            matricula.iniciar(usuario);
        } catch (IOException e) {
            LOG.log(System.Logger.Level.ERROR, "No se pudo abrir la vista de matrícula", e);
            Avisos.mostrar(Alert.AlertType.ERROR, "No se pudo abrir la pantalla de matrícula.");
        }
    }

    /**
     * Carga una vista en el centro de la ventana principal.
     *
     * @param ruta ruta del archivo FXML
     * @return el controlador de la vista
     * @throws IOException si no se puede cargar la vista
     */
    private <T> T mostrarVista(String ruta) throws IOException {
        FXMLLoader cargador = new FXMLLoader(PrincipalController.class.getResource(ruta));
        Parent vista = cargador.load();
        panelPrincipal.setCenter(vista);
        return cargador.getController();
    }

    @FXML
    private void onAcercaDe() {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Acerca de");
        alerta.setHeaderText("Sistema de Matrícula Universitaria");
        alerta.setContentText("Ingeniería de Software (CIB02), Grupo 4. FIEE, UNI, ciclo 2026-2.");
        Avisos.mostrar(alerta);
    }
}
