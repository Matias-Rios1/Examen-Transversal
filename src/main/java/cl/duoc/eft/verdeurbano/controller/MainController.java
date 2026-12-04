package cl.duoc.eft.verdeurbano.controller;

import cl.duoc.eft.verdeurbano.dao.PersistenciaException;
import cl.duoc.eft.verdeurbano.model.Estado;
import cl.duoc.eft.verdeurbano.model.OrdenJardineria;
import cl.duoc.eft.verdeurbano.model.Poda;
import cl.duoc.eft.verdeurbano.model.Riego;
import javafx.beans.property.SimpleObjectProperty;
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
    public ComboBox<String> cbTipo;
    public ComboBox<String> cbEstado;
    public ComboBox<String> cbAltura;
    public ComboBox<String> cbSistema;
    public ComboBox<String> cbSector;
    public ComboBox<String> cbSolicitante;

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
    public TableColumn<Poda, Integer> colPlantas;
    public TableColumn<Poda, String> colAltura;
    public TableColumn<Riego, String> colSistema;
    public TableColumn<Riego, String> colSector;

    // labels
    public Label lblMensaje;

    private OrdenJardineria orden;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Poda.TIPO, Riego.TIPO));
        cbEstado.setItems(FXCollections.observableArrayList(OrdenJardineria.PENDIENTE, OrdenJardineria.EN_PROCESO, OrdenJardineria.FINALIZADA));
        cbAltura.setItems(FXCollections.observableArrayList("baja", "alta"));
        cbSistema.setItems(FXCollections.observableArrayList("goteo", "aspersion"));
        cbSector.setItems(FXCollections.observableArrayList("interior", "exterior"));

        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarTipo());

        colCode.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTipo()));
        colDesc.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDescripcion()));
        colVisitas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantVisitas()));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colPlantas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPlantas()));
        colAltura.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAltura()));
        colSistema.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSistema()));
        colSector.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSector()));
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
    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }
    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje);
    }
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de MascotaDAO asignada en MainController.");
            return false;
        }
        return true;

    private void actualizarTipo() {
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
