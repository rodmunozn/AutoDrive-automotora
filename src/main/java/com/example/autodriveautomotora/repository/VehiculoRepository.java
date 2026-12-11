package com.example.autodriveautomotora.repository;

import com.example.autodriveautomotora.dao.IVehiculoDAO;
import com.example.autodriveautomotora.dao.VehiculoDAOImpl;
import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.exception.ReglaNegocioException;
import com.example.autodriveautomotora.exception.ValidacionException;
import com.example.autodriveautomotora.model.Vehiculo;
import com.example.autodriveautomotora.model.VehiculoNuevo;
import com.example.autodriveautomotora.model.VehiculoUsado;
import java.util.List;

public class VehiculoRepository {
    private static final int MAX_VEHICULOS_POR_CLIENTE = 3;
    private final IVehiculoDAO vehiculoDAO;

    public VehiculoRepository() {
        this.vehiculoDAO = new VehiculoDAOImpl();
    }

    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        return vehiculoDAO.listarTodos();
    }

    public void registrarVehiculo(Vehiculo v)
            throws ValidacionException, ReglaNegocioException, PersistenciaException {
        validarVehiculo(v);

        if (vehiculoDAO.buscarPorPatente(v.getPatente()) != null) {
            throw new ValidacionException("Ya existe un vehículo registrado con la patente " + v.getPatente() + ".");
        }

        // Variante R2: máximo 3 vehículos en total por cliente (sin excluir Vendido)
        int cantidadActual = vehiculoDAO.contarTotalPorCliente(v.getClienteRut());
        if (cantidadActual >= MAX_VEHICULOS_POR_CLIENTE) {
            throw new ReglaNegocioException(
                    "El cliente " + v.getCliente().getNombre() + " ya posee el máximo permitido de "
                    + MAX_VEHICULOS_POR_CLIENTE + " vehículos asociados (incluyendo Ingresado, Reservado y Vendido)."
            );
        }

        vehiculoDAO.insertar(v);
    }

    public void actualizarVehiculo(Vehiculo v)
            throws ValidacionException, ReglaNegocioException, PersistenciaException {
        validarVehiculo(v);

        Vehiculo existente = vehiculoDAO.buscarPorPatente(v.getPatente());
        if (existente == null) {
            throw new ValidacionException("No se encontró el vehículo con patente " + v.getPatente() + ".");
        }

        // Si se reasigna a otro cliente, verificar límite R2 en el nuevo cliente
        if (!existente.getClienteRut().equalsIgnoreCase(v.getClienteRut())) {
            int cantidadNuevoCliente = vehiculoDAO.contarTotalPorCliente(v.getClienteRut());
            if (cantidadNuevoCliente >= MAX_VEHICULOS_POR_CLIENTE) {
                throw new ReglaNegocioException(
                        "No se puede reasignar: el cliente " + v.getCliente().getNombre()
                        + " ya alcanzó el límite de " + MAX_VEHICULOS_POR_CLIENTE + " vehículos asociados."
                );
            }
        }

        vehiculoDAO.actualizar(v);
    }

    public void eliminarVehiculo(String patente) throws ValidacionException, PersistenciaException {
        if (patente == null || patente.trim().isEmpty()) {
            throw new ValidacionException("Debe seleccionar un vehículo válido para eliminar.");
        }
        vehiculoDAO.eliminar(patente);
    }

    private void validarVehiculo(Vehiculo v) throws ValidacionException {
        if (v == null) {
            throw new ValidacionException("Los datos del vehículo son obligatorios.");
        }
        if (v.getPatente() == null || !v.getPatente().matches("^[A-Z]{4}[0-9]{2}$|^[A-Z]{2}[0-9]{4}$")) {
            throw new ValidacionException("La patente debe tener 6 caracteres alfanuméricos válidos (Ej: BCDF12 o AB1234).");
        }
        if (v.getMarca() == null || v.getMarca().trim().isEmpty()) {
            throw new ValidacionException("La marca del vehículo es obligatoria.");
        }
        if (v.getModelo() == null || v.getModelo().trim().isEmpty()) {
            throw new ValidacionException("El modelo del vehículo es obligatorio.");
        }
        if (v.getAnio() < 1990 || v.getAnio() > 2027) {
            throw new ValidacionException("El año del vehículo debe estar entre 1990 y 2027.");
        }
        if (v.getPrecioBase() <= 0) {
            throw new ValidacionException("El precio base debe ser mayor a $0.");
        }
        if (v.getEstado() == null || v.getEstado().isBlank()) {
            throw new ValidacionException("Debe seleccionar un estado válido (Ingresado, Reservado o Vendido).");
        }
        if (v.getCliente() == null) {
            throw new ValidacionException("Debe asociar un cliente al vehículo.");
        }

        if (v instanceof VehiculoNuevo vn) {
            if (vn.getMesesGarantia() <= 0) {
                throw new ValidacionException("Los meses de garantía deben ser mayores a 0.");
            }
            if (vn.getBonoMarca() < 0) {
                throw new ValidacionException("El bono de marca no puede ser negativo.");
            }
        } else if (v instanceof VehiculoUsado vu) {
            if (vu.getKilometraje() < 0) {
                throw new ValidacionException("El kilometraje no puede ser negativo.");
            }
        }
    }
}
