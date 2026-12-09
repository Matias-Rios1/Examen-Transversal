package cl.duoc.eft.verdeurbano.controller;

import cl.duoc.eft.verdeurbano.repository.OrdenJardineriaRepository;
import javafx.collections.FXCollections;
import cl.duoc.eft.verdeurbano.model.*;
import cl.duoc.eft.verdeurbano.dao.*;
import javafx.event.ActionEvent;
import javafx.beans.property.*;
import javafx.scene.control.*;
import javafx.fxml.FXML;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {
    // TextFields
    public TextField txtCode;
    public TextField txtDesc;
    public TextField txtVisitas;
    public TextField txtPlantas;
    public TextField txtCodeSoli;
    public TextField txtNameSoli;
    public TextField txtMailSoli;
    public TextField txtBuscar;

    // ComboBoxes
    public ComboBox<Solicitante> cbSolicitante;
    public ComboBox<String> cbTipo;
    public ComboBox<String> cbAltura;
    public ComboBox<String> cbSistema;
    public ComboBox<String> cbSector;
    public ComboBox<String> cbFiltroTipo;

    // TitledPanes
    public TitledPane panePoda;
    public TitledPane paneRiego;

    // Buttons
    public Button btnRegistrar;
    public Button btnCancelar;
    public Button btnEdit;
    public Button btnEliminar;
    public Button btnEstado;

    // Tabla
    public TableView<OrdenJardineria> tvTabla;

    // Columnas
    public TableColumn<OrdenJardineria, String> colCode;
    public TableColumn<OrdenJardineria, String> colTipo;
    public TableColumn<OrdenJardineria, String> colDesc;
    public TableColumn<OrdenJardineria, Integer> colVisitas;
    public TableColumn<OrdenJardineria, Estado> colEstado;
    public TableColumn<OrdenJardineria, String> colCodeSoli;
    public TableColumn<OrdenJardineria, String> colValor;
    public TableColumn<OrdenJardineria, String> colPlantas;
    public TableColumn<OrdenJardineria, String> colAltura;
    public TableColumn<OrdenJardineria, String> colSistema;
    public TableColumn<OrdenJardineria, String> colSector;

    // labels
    public Label lblMensaje;

    private OrdenJardineria orden;
    private Solicitante soli;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private final OrdenJardineriaRepository repository;
    public MainController(OrdenJardineriaRepository repository){
        this.repository=repository;
    }




    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Poda.TIPO, Riego.TIPO));
        cbSolicitante.valueProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        cbAltura.setItems(FXCollections.observableArrayList("baja", "alta"));
        cbSistema.setItems(FXCollections.observableArrayList("goteo", "aspersion"));
        cbSector.setItems(FXCollections.observableArrayList("interior", "exterior"));
        cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", Poda.TIPO, Riego.TIPO));

        cbTipo.valueProperty().addListener((obs, a, b) -> actualizarTipo());
        cbFiltroTipo.valueProperty().addListener((obs, a, b) -> filtrarTabla());

        txtCodeSoli.textProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        txtNameSoli.textProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        txtMailSoli.textProperty().addListener((obs, a, b) -> actualizarBotonRegistrar());
        txtBuscar.textProperty().addListener((obs, a, b) -> filtrarTabla());

        colCode.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getTipo()));
        colDesc.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDescripcion()));
        colVisitas.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantVisitas()));
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colCodeSoli.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getSolicitante().getCodigo()));

        colValor.setCellValueFactory(c -> {
            double valor = c.getValue().calcularValor();
            String formato = NumberFormat.getCurrencyInstance(LOCALE_CL).format(valor);
            return new SimpleObjectProperty<>(formato);
        });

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

        cbFiltroTipo.setValue("Todos");

        limpiarFormulario();
        cargarTabla();
    }



    public void onTipo(ActionEvent actionEvent) {

    }

    public void onRegistrar(ActionEvent actionEvent) {
        try {
            Solicitante solicitante = obtenerSolicitante();
            OrdenJardineria nueva = crearOrden(solicitante);


            if (orden == null) {
                if (cbSolicitante.getValue() == null) {
                    repository.registrarSolicitante(solicitante);
                }
                repository.registrarOrden(nueva);
                mostrarMensaje("Solicitud registrada correctamente.");
            } else {
                nueva.setEstado(orden.getEstado());
                repository.editarOrden(nueva);
                mostrarMensaje("Solicitud actualizada correctamente.");
            }

            limpiarFormulario();
            cargarTabla();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    public void onCancelar(ActionEvent actionEvent) {
        limpiarFormulario();
        mostrarMensaje("Operación cancelada.");

    }

    public void onEdit(ActionEvent actionEvent) {
        OrdenJardineria seleccionada = tvTabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una solicitud para editar.");
            return;
        }
        if (seleccionada.getEstado() == Estado.FINALIZADA) {
            mostrarMensaje("Una solicitud finalizada no puede editarse.");
            return;
        }

        orden = seleccionada;
        txtCode.setText(seleccionada.getCodigo());
        txtCode.setDisable(true);
        txtDesc.setText(seleccionada.getDescripcion());
        txtVisitas.setText(String.valueOf(seleccionada.getCantVisitas()));

        for (Solicitante s : cbSolicitante.getItems()) {
            if (s.getCodigo().equalsIgnoreCase(seleccionada.getSolicitante().getCodigo())) {
                cbSolicitante.setValue(s);
                break;
            }
        }

        cbTipo.setValue(seleccionada.getTipo());
        if (seleccionada instanceof Poda ) {
            Poda poda= (Poda) seleccionada;
            txtPlantas.setText(String.valueOf(poda.getPlantas()));
            cbAltura.setValue(poda.getAltura());
        } else if (seleccionada instanceof Riego ) {
            Riego riego=(Riego) seleccionada;
            cbSistema.setValue(riego.getSistema());
            cbSector.setValue(riego.getSector());
        }

        btnRegistrar.setText("Guardar cambios");
        actualizarBotonRegistrar();
        mostrarMensaje("Editando solicitud " + seleccionada.getCodigo() + ".");

    }

    public void onEliminar(ActionEvent actionEvent) {
        OrdenJardineria seleccionada = tvTabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Seleccione una solicitud para eliminar.");
            return;
        }
        if (seleccionada.getEstado() == Estado.FINALIZADA) {
            mostrarMensaje("Una solicitud finalizada no puede eliminarse.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Desea eliminar la solicitud " + seleccionada.getCodigo() + "?");

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada);
                cargarTabla();
                mostrarMensaje("Solicitud eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarMensaje(e.getMessage());
            }
        }

    }

    @FXML
    public void onEstado(ActionEvent actionEvent) {
        OrdenJardineria orden = tvTabla.getSelectionModel().getSelectedItem();
        if (orden == null) {
            mostrarMensaje("Seleccione una solicitud.");
            return;
        }
        if (orden.getEstado() == Estado.FINALIZADA) {
            mostrarMensaje("Una solicitud finalizada no puede modificarse.");
            return;
        }
        if (orden.getEstado() == Estado.PENDIENTE) {
            orden.setEstado(Estado.EN_PROCESO);
        } else {
            orden.setEstado(Estado.FINALIZADA);
        }
        tvTabla.refresh();
    }

    private Solicitante obtenerSolicitante() {
        if (cbSolicitante.getValue() != null) {
            return cbSolicitante.getValue();
        }
        return new Solicitante(
                obligatorio(txtCodeSoli.getText(), "Ingrese el código del solicitante."),
                obligatorio(txtNameSoli.getText(), "Ingrese el nombre del solicitante."),
                obligatorio(txtMailSoli.getText(), "Ingrese el correo del solicitante."));
    }

    private OrdenJardineria crearOrden(Solicitante soli) {
        String codigo = obligatorio(txtCode.getText(), "Ingrese el código de la orden.");
        String descripcion = obligatorio(txtDesc.getText(), "Ingrese la descripción.");
        int visitas = leerEntero(txtVisitas.getText(), "La cantidad de visitas debe ser un número.");
        String tipo = obligatorio(cbTipo.getValue(), "Seleccione un tipo de jardín.");

        if (Poda.TIPO.equals(tipo)) {
            int plantas = leerEntero(txtPlantas.getText(), "La cantidad de plantas debe ser un número.");
            String altura = obligatorio(cbAltura.getValue(), "Seleccione la altura.");
            return new Poda(codigo, descripcion, visitas, soli, plantas, altura);
        }

        String sistema = obligatorio(cbSistema.getValue(), "Seleccione el sistema de riego.");
        String sector = obligatorio(cbSector.getValue(), "Seleccione el sector.");
        return new Riego(codigo, descripcion, visitas, soli, sistema, sector);
    }

    private String obligatorio(String valor, String mensaje) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
        return valor.trim();
    }

    private int leerEntero(String texto, String mensaje) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NullPointerException | NumberFormatException e) {
            throw new IllegalArgumentException(mensaje);
        }
    }

    private void filtrarTabla() {
        try {
            tvTabla.setItems(FXCollections.observableArrayList(
                    repository.buscar(txtBuscar.getText(), cbFiltroTipo.getValue())
            ));
        } catch (PersistenciaException e) {
            mostrarError("Error al buscar: " + e.getMessage());
        }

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
            tvTabla.setItems(FXCollections.observableArrayList(repository.listarOdenes()));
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
            cbSolicitante.setItems(FXCollections.observableArrayList(repository.listarSolicitantes()));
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
