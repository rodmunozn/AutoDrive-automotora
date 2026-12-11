package com.example.autodriveautomotora.repository;

import com.example.autodriveautomotora.dao.ClienteDAOImpl;
import com.example.autodriveautomotora.dao.IClienteDAO;
import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.exception.ValidacionException;
import com.example.autodriveautomotora.model.Cliente;
import java.util.List;

public class ClienteRepository {
    private final IClienteDAO clienteDAO;

    public ClienteRepository() {
        this.clienteDAO = new ClienteDAOImpl();
    }

    public List<Cliente> obtenerTodos() throws PersistenciaException {
        return clienteDAO.listarTodos();
    }

    public void registrarCliente(Cliente cliente) throws ValidacionException, PersistenciaException {
        if (cliente == null) {
            throw new ValidacionException("Los datos del cliente no pueden ser nulos.");
        }
        if (cliente.getRut() == null || !cliente.getRut().trim().matches("^[0-9]{7,8}-[0-9Kk]$")) {
            throw new ValidacionException("El RUT debe tener formato válido sin puntos y con guion (Ej: 12345678-9).");
        }
        if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
            throw new ValidacionException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getTelefono() == null || cliente.getTelefono().trim().length() < 8) {
            throw new ValidacionException("El teléfono debe tener al menos 8 dígitos.");
        }
        if (cliente.getCorreo() == null || !cliente.getCorreo().trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new ValidacionException("Debe ingresar un correo electrónico válido (Ej: nombre@dominio.cl).");
        }
        if (clienteDAO.buscarPorRut(cliente.getRut()) != null) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }
        clienteDAO.insertar(cliente);
    }
}
