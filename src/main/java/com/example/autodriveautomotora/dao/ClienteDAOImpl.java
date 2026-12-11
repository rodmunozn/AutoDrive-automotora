package com.example.autodriveautomotora.dao;

import com.example.autodriveautomotora.bbdd.ConexionBD;
import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements IClienteDAO {

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre, telefono, correo) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, cliente.getRut().trim().toUpperCase());
                ps.setString(2, cliente.getNombre().trim());
                ps.setString(3, cliente.getTelefono().trim());
                ps.setString(4, cliente.getCorreo().trim());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente en BD: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public List<Cliente> listarTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente ORDER BY nombre";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("correo")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar clientes: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return lista;
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, telefono, correo FROM cliente WHERE rut = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rut.trim().toUpperCase());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new Cliente(
                                rs.getString("rut"),
                                rs.getString("nombre"),
                                rs.getString("telefono"),
                                rs.getString("correo")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar cliente: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return null;
    }
}
