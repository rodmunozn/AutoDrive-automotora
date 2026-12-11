package com.example.autodriveautomotora.controller;

import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.exception.ValidacionException;
import com.example.autodriveautomotora.model.Cliente;
import com.example.autodriveautomotora.repository.ClienteRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ClienteModalController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;

    private final ClienteRepository clienteRepository = new ClienteRepository();
    private Cliente clienteCreado;

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void guardarCliente() {
        try {
            Cliente nuevo = new Cliente(
                    txtRut.getText().trim().toUpperCase(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtCorreo.getText().trim()
            );
            clienteRepository.registrarCliente(nuevo);
            this.clienteCreado = nuevo;
            cerrar();
        } catch (ValidacionException e) {
            mostrarError("Dato Inválido", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage stage = (Stage) txtRut.getScene().getWindow();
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
