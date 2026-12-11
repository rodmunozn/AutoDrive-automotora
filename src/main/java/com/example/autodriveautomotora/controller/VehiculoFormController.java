package com.example.autodriveautomotora.controller;

import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.exception.ReglaNegocioException;
import com.example.autodriveautomotora.exception.ValidacionException;
import com.example.autodriveautomotora.model.Cliente;
import com.example.autodriveautomotora.model.Vehiculo;
import com.example.autodriveautomotora.model.VehiculoNuevo;
import com.example.autodriveautomotora.model.VehiculoUsado;
import com.example.autodriveautomotora.repository.ClienteRepository;
import com.example.autodriveautomotora.repository.VehiculoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class VehiculoFormController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtPatente;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtPrecioBase;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<Cliente> cmbCliente;

    @FXML private VBox boxVehiculoNuevo;
    @FXML private TextField txtMesesGarantia;
    @FXML private TextField txtBonoMarca;
    @FXML private CheckBox chkPreEntrega;

    @FXML private VBox boxVehiculoUsado;
    @FXML private TextField txtKilometraje;
    @FXML private CheckBox chkRevisionTecnica;
    @FXML private CheckBox chkSinSiniestros;

    private final VehiculoRepository vehiculoRepository = new VehiculoRepository();
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private Vehiculo vehiculoActual;
    private MainController mainController;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Nuevo", "Usado"));
        cmbEstado.setItems(FXCollections.observableArrayList(
                Vehiculo.ESTADO_INGRESADO,
                Vehiculo.ESTADO_RESERVADO,
                Vehiculo.ESTADO_VENDIDO
        ));

        cmbTipo.valueProperty().addListener((obs, ant, tipo) -> actualizarPanelesPolimorficos(tipo));
        cmbTipo.getSelectionModel().select("Nuevo");
        cmbEstado.getSelectionModel().select(Vehiculo.ESTADO_INGRESADO);
        cargarClientes();
    }

    public void inicializarDatos(Vehiculo vehiculo, MainController mainController) {
        this.vehiculoActual = vehiculo;
        this.mainController = mainController;

        if (vehiculo != null) {
            lblTituloFormulario.setText("Editar Vehículo (" + vehiculo.getPatente() + ")");
            txtPatente.setText(vehiculo.getPatente());
            txtPatente.setDisable(true); // C5: Patente inmutable en edición
            cmbTipo.setValue(vehiculo.getTipoVehiculo());
            cmbTipo.setDisable(true);
            txtMarca.setText(vehiculo.getMarca());
            txtModelo.setText(vehiculo.getModelo());
            txtAnio.setText(String.valueOf(vehiculo.getAnio()));
            txtPrecioBase.setText(String.format("%.0f", vehiculo.getPrecioBase()));
            cmbEstado.setValue(vehiculo.getEstado());

            cmbCliente.getItems().stream()
                    .filter(c -> c.getRut().equalsIgnoreCase(vehiculo.getClienteRut()))
                    .findFirst()
                    .ifPresent(c -> cmbCliente.setValue(c));

            if (vehiculo instanceof VehiculoNuevo vn) {
                txtMesesGarantia.setText(String.valueOf(vn.getMesesGarantia()));
                txtBonoMarca.setText(String.format("%.0f", vn.getBonoMarca()));
                chkPreEntrega.setSelected(vn.isPreEntregaAprobada());
            } else if (vehiculo instanceof VehiculoUsado vu) {
                txtKilometraje.setText(String.valueOf(vu.getKilometraje()));
                chkRevisionTecnica.setSelected(vu.isRevisionTecnicaAlDia());
                chkSinSiniestros.setSelected(vu.isSinSiniestrosGraves());
            }
        }
    }

    private void actualizarPanelesPolimorficos(String tipo) {
        boolean esNuevo = "Nuevo".equalsIgnoreCase(tipo);
        boxVehiculoNuevo.setDisable(!esNuevo);
        boxVehiculoUsado.setDisable(esNuevo);
    }

    private void cargarClientes() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar clientes", e.getMessage());
        }
    }

    @FXML
    private void registrarClienteEnMomento() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/autodriveautomotora/view/cliente-modal-view.fxml"));
            Scene scene = new Scene(loader.load());
            ClienteModalController modalCtrl = loader.getController();

            Stage stage = new Stage();
            stage.setTitle("Registrar Cliente Rápido");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            Cliente creado = modalCtrl.getClienteCreado();
            if (creado != null) {
                cargarClientes();
                cmbCliente.getItems().stream()
                        .filter(c -> c.getRut().equalsIgnoreCase(creado.getRut()))
                        .findFirst()
                        .ifPresent(c -> cmbCliente.setValue(c));
            }
        } catch (IOException e) {
            mostrarError("Error", "No se pudo abrir el formulario de cliente: " + e.getMessage());
        }
    }

    @FXML
    private void guardar() {
        try {
            String patente = txtPatente.getText().trim().toUpperCase();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            int anio = parsearEntero(txtAnio.getText(), "Año");
            double precioBase = parsearDouble(txtPrecioBase.getText(), "Precio Base");
            String estado = cmbEstado.getValue();
            Cliente cliente = cmbCliente.getValue();

            Vehiculo vehiculoConstruido;
            if ("Nuevo".equalsIgnoreCase(cmbTipo.getValue())) {
                int mesesGarantia = parsearEntero(txtMesesGarantia.getText(), "Meses de Garantía");
                double bonoMarca = parsearDouble(txtBonoMarca.getText(), "Bono de Marca");
                boolean preEntrega = chkPreEntrega.isSelected();
                vehiculoConstruido = new VehiculoNuevo(
                        patente, marca, modelo, anio, precioBase, estado, cliente,
                        mesesGarantia, bonoMarca, preEntrega
                );
            } else {
                int kilometraje = parsearEntero(txtKilometraje.getText(), "Kilometraje");
                boolean revTecnica = chkRevisionTecnica.isSelected();
                boolean sinSiniestros = chkSinSiniestros.isSelected();
                vehiculoConstruido = new VehiculoUsado(
                        patente, marca, modelo, anio, precioBase, estado, cliente,
                        kilometraje, revTecnica, sinSiniestros
                );
            }

            if (vehiculoActual == null) {
                vehiculoRepository.registrarVehiculo(vehiculoConstruido);
            } else {
                vehiculoRepository.actualizarVehiculo(vehiculoConstruido);
            }

            if (mainController != null) {
                mainController.recargarTabla();
            }
            cerrarVentana();

        } catch (ValidacionException e) {
            mostrarError("Dato Inválido", e.getMessage());
        } catch (ReglaNegocioException e) {
            mostrarError("Límite de Vehículos por Cliente (R2)", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de Base de Datos", e.getMessage());
        }
    }

    private int parsearEntero(String texto, String campo) throws ValidacionException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un número entero válido.");
        }
    }

    private double parsearDouble(String texto, String campo) throws ValidacionException {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo '" + campo + "' debe ser un valor numérico válido.");
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtPatente.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
