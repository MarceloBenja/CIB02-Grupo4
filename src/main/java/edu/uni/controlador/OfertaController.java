package edu.uni.controlador;

import edu.uni.datos.OfertaDAO;
import edu.uni.modelo.FiltroOferta;
import edu.uni.modelo.ReglasMatricula;
import edu.uni.modelo.SeccionOferta;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * Controla la consulta de la oferta académica del periodo (HU-03, CU-01). Todos los roles la
 * pueden usar: solo lee la oferta.
 */
public class OfertaController implements Initializable {
    private static final System.Logger LOG = System.getLogger(OfertaController.class.getName());
    private static final String PERIODO = ReglasMatricula.PERIODO_ACTUAL;
    private static final String TODOS_LOS_CICLOS = "Todos";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cboCiclo;
    @FXML private TextField txtBuscar;
    @FXML private CheckBox chkConVacantes;
    @FXML private Label lblTotal;
    @FXML private TableView<SeccionOferta> tablaOferta;

    private final OfertaDAO dao = new OfertaDAO();
    private final ObservableList<SeccionOferta> secciones = FXCollections.observableArrayList();
    private final FilteredList<SeccionOferta> visibles = new FilteredList<>(secciones);

    @Override
    public void initialize(URL url, ResourceBundle recursos) {
        lblTitulo.setText("Oferta académica del periodo " + PERIODO);
        TablaOferta.preparar(tablaOferta);
        SortedList<SeccionOferta> ordenadas = new SortedList<>(visibles);
        ordenadas.comparatorProperty().bind(tablaOferta.comparatorProperty());
        tablaOferta.setItems(ordenadas);
        cboCiclo.valueProperty().addListener((obs, anterior, nuevo) -> filtrar());
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar());
        chkConVacantes.selectedProperty().addListener((obs, anterior, nuevo) -> filtrar());
        cargar();
    }

    private void cargar() {
        try {
            secciones.setAll(dao.listar(PERIODO));
        } catch (SQLException e) {
            LOG.log(System.Logger.Level.ERROR, "No se pudo cargar la oferta", e);
            Avisos.mostrar(Alert.AlertType.ERROR, "No se pudo cargar la oferta del periodo. "
                    + "Intente de nuevo o avise al administrador.");
        }
        cboCiclo.getItems().setAll(TODOS_LOS_CICLOS);
        secciones.stream().map(SeccionOferta::ciclo).distinct().sorted()
                .forEach(ciclo -> cboCiclo.getItems().add(String.valueOf(ciclo)));
        cboCiclo.setValue(TODOS_LOS_CICLOS);
        filtrar();
    }

    private void filtrar() {
        String ciclo = cboCiclo.getValue();
        Integer cicloElegido = ciclo == null || TODOS_LOS_CICLOS.equals(ciclo)
                ? null : Integer.valueOf(ciclo);
        FiltroOferta filtro = new FiltroOferta(cicloElegido, txtBuscar.getText(),
                chkConVacantes.isSelected());
        visibles.setPredicate(filtro::acepta);
        lblTotal.setText(visibles.size() + " de " + secciones.size() + " secciones");
    }

    @FXML
    private void onQuitarFiltros() {
        cboCiclo.setValue(TODOS_LOS_CICLOS);
        txtBuscar.clear();
        chkConVacantes.setSelected(false);
    }
}
