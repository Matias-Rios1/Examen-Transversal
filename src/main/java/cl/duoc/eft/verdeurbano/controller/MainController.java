package cl.duoc.eft.verdeurbano.controller;

import cl.duoc.eft.verdeurbano.dao.PersistenciaException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.scene.control.*;

public class MainController {
    // TextFields
    public TextField txtCode;
    public TextField txtDesc;
    public TextField txtVisitas;
    public TextField txtPlantas;

    // ComboBoxes
    public ComboBox cbTipo;
    public ComboBox cbAltura;
    public ComboBox cbSistema;
    public ComboBox cbSector;

    // TitledPanes
    public TitledPane panePoda;
    public TitledPane paneRiego;

    // Buttons
    public Button btnRegistrar;
    public Button btnCancelar;
    public Button btnEdit;
    public Button btnEliminar;

    // labels
    public Label lblMensaje;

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
    }
}
