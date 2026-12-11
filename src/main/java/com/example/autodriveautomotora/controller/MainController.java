package com.example.autodriveautomotora.controller;

import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.exception.ValidacionException;
import com.example.autodriveautomotora.model.Vehiculo;
import com.example.autodriveautomotora.repository.VehiculoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Vehiculo> tblVehiculos;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colMarcaModelo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, String> colCliente;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colPrecioFinal;
    @FXML private Label lblEstadoTecnico;

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository();
    private final ObservableList<Vehiculo> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Vehiculo> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstadoI2();
        configurarFiltroTiempoReal();
        configurarSeleccionTabla();
        recargarTabla();
    }

    private void configurarColumnas() {
        colPatente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPatente()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipoVehiculo()));
        colMarcaModelo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarcaModelo()));
        colAnio.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getAnio()).asObject());
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClienteNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colPrecioFinal.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPrecioFinalFormateado()));
    }

    // Variante I2: Estilo visual CSS diferenciado por estado
    private void configurarEstilosPorEstadoI2() {
        tblVehiculos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Vehiculo item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("estado-ingresado", "estado-reservado", "estado-vendido");
                if (item != null && !empty) {
                    switch (item.getEstado()) {
                        case Vehiculo.ESTADO_INGRESADO -> getStyleClass().add("estado-ingresado");
                        case Vehiculo.ESTADO_RESERVADO -> getStyleClass().add("estado-reservado");
                        case Vehiculo.ESTADO_VENDIDO -> getStyleClass().add("estado-vendido");
                    }
                }
            }
        });
    }

    private void configurarFiltroTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            String filtro = nuevo == null ? "" : nuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(v -> {
                if (filtro.isEmpty()) return true;
                return v.getPatente().toLowerCase().contains(filtro)
                        || v.getClienteNombre().toLowerCase().contains(filtro);
            });
        });
        tblVehiculos.setItems(listaFiltrada);
    }

    private void configurarSeleccionTabla() {
        tblVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            if (sel != null) {
                lblEstadoTecnico.setText(sel.evaluarEstadoTecnico());
            } else {
                lblEstadoTecnico.setText("Seleccione un vehículo de la tabla para ver su diagnóstico...");
            }
        });
    }

    public void recargarTabla() {
        try {
            listaMaestra.setAll(vehiculoRepository.obtenerTodos());
            tblVehiculos.refresh();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void abrirFormularioNuevo() {
        abrirModalVehiculo(null);
    }

    @FXML
    private void abrirFormularioEditar() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo de la tabla para editar.");
            return;
        }
        abrirModalVehiculo(seleccionado);
    }

    private void abrirModalVehiculo(Vehiculo vehiculoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/autodriveautomotora/view/vehiculo-form-view.fxml"));
            Scene scene = new Scene(loader.load());
            VehiculoFormController controller = loader.getController();
            controller.inicializarDatos(vehiculoEditar, this);

            Stage stage = new Stage();
            stage.setTitle(vehiculoEditar == null ? "Registrar Vehículo" : "Editar Vehículo " + vehiculoEditar.getPatente());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void abrirModalCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/autodriveautomotora/view/cliente-modal-view.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Registrar Nuevo Cliente");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el modal de cliente: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarVehiculo() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione un vehículo de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar vehículo " + seleccionado.getPatente() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                vehiculoRepository.eliminarVehiculo(seleccionado.getPatente());
                recargarTabla();
            } catch (ValidacionException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
