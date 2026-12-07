package cl.duoc.eft.verdeurbano.controller;

import cl.duoc.eft.verdeurbano.dao.MySqlDao;
import cl.duoc.eft.verdeurbano.dao.OrdenJardineriaDao;
import cl.duoc.eft.verdeurbano.dao.PersistenciaException;
import cl.duoc.eft.verdeurbano.model.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.Locale;

public class MainController {
    // TextFields
    public TextField txtCode;
    public TextField txtDesc;
    public TextField txtVisitas;
    public TextField txtPlantas;
    public TextField txtCodeSoli;
    public TextField txtNameSoli;
    public TextField txtMailSoli;

    // ComboBoxes
    public ComboBox<Solicitante> cbSolicitante;
    public ComboBox<String> cbTipo;
    public ComboBox<String> cbEstado;
    public ComboBox<String> cbAltura;
    public ComboBox<String> cbSistema;
    public ComboBox<String> cbSector;

    // TitledPanes
    public TitledPane panePoda;
    public TitledPane paneRiego;

    // Buttons
    public Button btnRegistrar;
    public Button btnCancelar;
    public Button btnEdit;
    public Button btnEliminar;

    // Tabla
    public TableView<OrdenJardineria> tvTabla;

    // Columnas
    public TableColumn<OrdenJardineria, String> colCode;
    public TableColumn<OrdenJardineria, String> colTipo;
    public TableColumn<OrdenJardineria, String> colDesc;
    public TableColumn<OrdenJardineria, Integer> colVisitas;
    public TableColumn<OrdenJardineria, Estado> colEstado;
    public TableColumn<OrdenJardineria, String> colPlantas;
    public TableColumn<OrdenJardineria, String> colAltura;
    public TableColumn<OrdenJardineria, String> colSistema;
    public TableColumn<OrdenJardineria, String> colSector;

    // labels
    public Label lblMensaje;

    private OrdenJardineria orden;
    private Solicitante soli;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private final OrdenJardineriaDao dao = new MySqlDao();

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Poda.TIPO, Riego.TIPO));
        cbSolicitante.valueProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        cbEstado.setItems(FXCollections.observableArrayList(OrdenJardineria.PENDIENTE, OrdenJardineria.EN_PROCESO, OrdenJardineria.FINALIZADA));
        cbAltura.setItems(FXCollections.observableArrayList("baja", "alta"));
        cbSistema.setItems(FXCollections.observableArrayList("goteo", "aspersion"));
        cbSector.setItems(FXCollections.observableArrayList("interior", "exterior"));

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarTipo());

        txtCodeSoli.textProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        txtNameSoli.textProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        txtMailSoli.textProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());

        colCode.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTipo()));
        colDesc.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDescripcion()));
        colVisitas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantVisitas()));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));

        colPlantas.setCellValueFactory(c -> {
            OrdenJardineria o = c.getValue();
            return new SimpleStringProperty(o instanceof Poda ? String.valueOf(((Poda) o).getPlantas()) : "");
        });
        colAltura.setCellValueFactory(c -> {
            OrdenJardineria o = c.getValue();
            return new SimpleStringProperty(o instanceof Poda ? ((Poda) o).getAltura() : "");
        });
        colSistema.setCellValueFactory(c -> {
            OrdenJardineria o = c.getValue();
            return new SimpleStringProperty(o instanceof Riego ? ((Riego) o).getSistema() : "");
        });
        colSector.setCellValueFactory(c -> {
            OrdenJardineria o = c.getValue();
            return new SimpleStringProperty(o instanceof Riego ? ((Riego) o).getSector() : "");
        });

        tvTabla.setPlaceholder(new Label("No hay ordenes de jardineria para mostrar"));

        limpiarFormulario();
        cargarTabla();
    }


    public void onTipo(ActionEvent actionEvent) {

    }

    public void onRegistrar(ActionEvent actionEvent) {

    }

    public void onCancelar(ActionEvent actionEvent) {

    }

    public void onEdit(ActionEvent actionEvent) {

    }

    public void onEliminar(ActionEvent actionEvent) {

    }

    private void limpiarFormulario() {
        soli = null;
        orden = null;

        txtCodeSoli.clear();
        txtNameSoli.clear();
        txtMailSoli.clear();
        cargarSolicitantes();
        cbSolicitante.setValue(null);

        txtCode.clear();
        txtDesc.clear();
        txtVisitas.clear();
        cbTipo.setValue(null);
        cbEstado.setValue(null);
        txtPlantas.clear();
        cbAltura.setValue(null);
        cbSistema.setValue(null);
        cbSector.setValue(null);
        actualizarTipo();

        btnRegistrar.setText("Registrar");
        actualizarBotonRegistrar();
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tvTabla.getItems().clear();
            return;
        }
        try {
            tvTabla.setItems(FXCollections.observableArrayList(dao.listar()));
        } catch (PersistenciaException e) {
            tvTabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean haySolicitante() {
        boolean existente = cbSolicitante.getValue() != null;
        boolean nuevo = !txtCodeSoli.getText().trim().isEmpty()
                && !txtNameSoli.getText().trim().isEmpty()
                && !txtMailSoli.getText().trim().isEmpty();
        return existente || nuevo;
    }

    private void actualizarBotonRegistrar() {
        btnRegistrar.setDisable(!haySolicitante());
    }

    private void cargarSolicitantes() {
        try {
            cbSolicitante.setItems(FXCollections.observableArrayList(dao.listarSolicitante()));
        } catch (PersistenciaException e) {
            cbSolicitante.getItems().clear();
            mostrarError("Error al leer los solicitantes: " + e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje);
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    private boolean hayDao() {
        return true;
    }

    public void actualizarTipo() {
        boolean esPoda = Poda.TIPO.equals(cbTipo.getValue());
        boolean esRiego = Riego.TIPO.equals(cbTipo.getValue());

        panePoda.setDisable(!esPoda);
        txtPlantas.setDisable(!esPoda);
        cbAltura.setDisable(!esPoda);

        paneRiego.setDisable(!esRiego);
        cbSistema.setDisable(!esRiego);
        cbSector.setDisable(!esRiego);
    }
}
