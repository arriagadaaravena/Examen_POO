package cl.duoc.ecoprint;

import cl.duoc.ecoprint.model.OrdenImpresion;
import cl.duoc.ecoprint.repository.OrdenImpresionRepository;
import cl.duoc.ecoprint.dao.ClienteMySQLDAO;
import cl.duoc.ecoprint.dao.OrdenImpresionMySQLDAO;
import cl.duoc.ecoprint.dao.PersistenciaException;
import cl.duoc.ecoprint.model.Documento;
import cl.duoc.ecoprint.controller.VentanaSecundariaController;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.io.IOException;

public class HelloController {

    @FXML
    private Label lblMensaje;

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<OrdenImpresion> tblOrdenes;

    @FXML
    private TableColumn<OrdenImpresion, String> colCodigo;

    @FXML
    private TableColumn<OrdenImpresion, String> colTipo;

    @FXML
    private TableColumn<OrdenImpresion, String> colCliente;

    @FXML
    private TableColumn<OrdenImpresion, String> colEstado;

    @FXML
    private TableColumn<OrdenImpresion, Double> colValor;

    @FXML
    private Button btnNuevaOrden;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnAvanzar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnRecargar;

    private OrdenImpresionRepository repository;

    private ObservableList<OrdenImpresion> listaOrdenes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        repository = new OrdenImpresionRepository(
                new OrdenImpresionMySQLDAO(), new ClienteMySQLDAO()
        );

        colCodigo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCodigoOrden()));

        colTipo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue() instanceof Documento ? "Documento" : "Afiche"));

        colCliente.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCliente().getNombre()));

        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getEstado()));

        colValor.setCellValueFactory(dato ->
                new SimpleObjectProperty<>(dato.getValue().calcularValor()));

        tblOrdenes.setItems(listaOrdenes);
        cargarOrdenes();

        txtBuscar.textProperty().addListener((
                observable, anterior, nuevo) -> buscarOrdenes());

    }

    private void buscarOrdenes() {
        try {
            listaOrdenes.setAll(repository.buscar(txtBuscar.getText()));
            lblMensaje.setText("Resultados: " + listaOrdenes.size());

        } catch (PersistenciaException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    private void cargarOrdenes() {

        try {
            listaOrdenes.setAll(repository.obtenerTodos());
            lblMensaje.setText("Órdenes cargadas correctamente");

        } catch (PersistenciaException e) {

            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onRecargar() {
        txtBuscar.clear();
        cargarOrdenes();
    }

    @FXML
    private void onAvanzarEstado() {

        OrdenImpresion orden = tblOrdenes.getSelectionModel().getSelectedItem();

        if (orden == null) {
            lblMensaje.setText("Debe seleccionar una orden");
            return;
        }

        try {
            repository.avanzarEstado(orden.getCodigoOrden());
            buscarOrdenes();

        } catch (PersistenciaException | IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void onEliminarOrden() {

        OrdenImpresion orden = tblOrdenes.getSelectionModel().getSelectedItem();

        if (orden == null) {
            lblMensaje.setText("Debe seleccionar una orden");
            return;
        }

        if ("Finalizada".equals(orden.getEstado())) {
            lblMensaje.setText("No se puede eliminar una orden finalizada");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar orden");
        alerta.setHeaderText("Confirmar eliminación");
        alerta.setContentText("¿Desea eliminar la orden " + orden.getCodigoOrden() + "?");

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

            try {
                repository.eliminar(orden.getCodigoOrden());
                buscarOrdenes();

            } catch (PersistenciaException | IllegalArgumentException e) {
                lblMensaje.setText(e.getMessage());
            }

        }

    }

    @FXML
    private void onNuevaOrden() {
        abrirVentanaSecundaria(null);
    }

    @FXML
    private void onEditarOrden() {

        OrdenImpresion orden = tblOrdenes.getSelectionModel().getSelectedItem();

        if (orden == null) {
            lblMensaje.setText("Debe seleccionar una orden");
            return;
        }

        if ("Finalizada".equals(orden.getEstado())) {
            lblMensaje.setText("No se puede editar una orden finalizada");
            return;
        }

        abrirVentanaSecundaria(orden);
    }

    private void abrirVentanaSecundaria(OrdenImpresion orden) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("VentanaSecundaria.fxml"));

            Scene scene = new Scene(loader.load());

            VentanaSecundariaController controller = loader.getController();

            controller.setRepository(repository);
            controller.setOrden(orden);

            Stage stage = new Stage();

            if (orden == null) {
                stage.setTitle("Nueva orden");
            } else {
                stage.setTitle("Editar orden");
            }

            stage.setScene(scene);
            stage.initOwner(tblOrdenes.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.showAndWait();

            buscarOrdenes();

        } catch (IOException e) {
            lblMensaje.setText("No se pudo abrir la ventana secundaria");
        }
    }
}
