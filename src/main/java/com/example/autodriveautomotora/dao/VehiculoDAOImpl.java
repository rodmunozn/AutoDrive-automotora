package com.example.autodriveautomotora.dao;

import com.example.autodriveautomotora.bbdd.ConexionBD;
import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.model.Cliente;
import com.example.autodriveautomotora.model.Vehiculo;
import com.example.autodriveautomotora.model.VehiculoNuevo;
import com.example.autodriveautomotora.model.VehiculoUsado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements IVehiculoDAO {

    @Override
    public void insertar(Vehiculo v) throws PersistenciaException {
        String sql = """
            INSERT INTO vehiculo (patente, marca, modelo, anio, precio_base, estado, tipo_vehiculo, cliente_rut,
                                  meses_garantia, bono_marca, pre_entrega_aprobada,
                                  kilometraje, revision_tecnica_al_dia, sin_siniestros_graves)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, v.getPatente());
                ps.setString(2, v.getMarca());
                ps.setString(3, v.getModelo());
                ps.setInt(4, v.getAnio());
                ps.setDouble(5, v.getPrecioBase());
                ps.setString(6, v.getEstado());
                ps.setString(7, v.getTipoVehiculo());
                ps.setString(8, v.getClienteRut());
                cargarParametrosEspecificos(ps, v);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Vehiculo v) throws PersistenciaException {
        String sql = """
            UPDATE vehiculo
            SET marca = ?, modelo = ?, anio = ?, precio_base = ?, estado = ?, cliente_rut = ?,
                meses_garantia = ?, bono_marca = ?, pre_entrega_aprobada = ?,
                kilometraje = ?, revision_tecnica_al_dia = ?, sin_siniestros_graves = ?
            WHERE patente = ?
            """;
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, v.getMarca());
                ps.setString(2, v.getModelo());
                ps.setInt(3, v.getAnio());
                ps.setDouble(4, v.getPrecioBase());
                ps.setString(5, v.getEstado());
                ps.setString(6, v.getClienteRut());

                if (v instanceof VehiculoNuevo vn) {
                    ps.setInt(7, vn.getMesesGarantia());
                    ps.setDouble(8, vn.getBonoMarca());
                    ps.setBoolean(9, vn.isPreEntregaAprobada());
                    ps.setNull(10, Types.INTEGER);
                    ps.setNull(11, Types.BOOLEAN);
                    ps.setNull(12, Types.BOOLEAN);
                } else if (v instanceof VehiculoUsado vu) {
                    ps.setNull(7, Types.INTEGER);
                    ps.setNull(8, Types.DECIMAL);
                    ps.setNull(9, Types.BOOLEAN);
                    ps.setInt(10, vu.getKilometraje());
                    ps.setBoolean(11, vu.isRevisionTecnicaAlDia());
                    ps.setBoolean(12, vu.isSinSiniestrosGraves());
                }
                ps.setString(13, v.getPatente());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(String patente) throws PersistenciaException {
        String sql = "DELETE FROM vehiculo WHERE patente = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, patente);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public List<Vehiculo> listarTodos() throws PersistenciaException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = """
            SELECT v.*, c.nombre AS cliente_nombre, c.telefono AS cliente_telefono, c.correo AS cliente_correo
            FROM vehiculo v
            INNER JOIN cliente c ON v.cliente_rut = c.rut
            ORDER BY v.patente
            """;
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVehiculo(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar vehículos: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return lista;
    }

    @Override
    public Vehiculo buscarPorPatente(String patente) throws PersistenciaException {
        String sql = """
            SELECT v.*, c.nombre AS cliente_nombre, c.telefono AS cliente_telefono, c.correo AS cliente_correo
            FROM vehiculo v
            INNER JOIN cliente c ON v.cliente_rut = c.rut
            WHERE v.patente = ?
            """;
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, patente.toUpperCase().trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapearVehiculo(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar vehículo: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return null;
    }

    @Override
    public int contarTotalPorCliente(String rutCliente) throws PersistenciaException {
        // Variante R2: contabiliza TODOS los vehículos del cliente sin filtrar por estado
        String sql = "SELECT COUNT(*) FROM vehiculo WHERE cliente_rut = ?";
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, rutCliente);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar vehículos del cliente: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
        return 0;
    }

    private void cargarParametrosEspecificos(PreparedStatement ps, Vehiculo v) throws SQLException {
        if (v instanceof VehiculoNuevo vn) {
            ps.setInt(9, vn.getMesesGarantia());
            ps.setDouble(10, vn.getBonoMarca());
            ps.setBoolean(11, vn.isPreEntregaAprobada());
            ps.setNull(12, Types.INTEGER);
            ps.setNull(13, Types.BOOLEAN);
            ps.setNull(14, Types.BOOLEAN);
        } else if (v instanceof VehiculoUsado vu) {
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.DECIMAL);
            ps.setNull(11, Types.BOOLEAN);
            ps.setInt(12, vu.getKilometraje());
            ps.setBoolean(13, vu.isRevisionTecnicaAlDia());
            ps.setBoolean(14, vu.isSinSiniestrosGraves());
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("cliente_rut"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_telefono"),
                rs.getString("cliente_correo")
        );
        String tipo = rs.getString("tipo_vehiculo");
        if ("Nuevo".equalsIgnoreCase(tipo)) {
            return new VehiculoNuevo(
                    rs.getString("patente"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getInt("anio"),
                    rs.getDouble("precio_base"),
                    rs.getString("estado"),
                    cliente,
                    rs.getInt("meses_garantia"),
                    rs.getDouble("bono_marca"),
                    rs.getBoolean("pre_entrega_aprobada")
            );
        } else {
            return new VehiculoUsado(
                    rs.getString("patente"),
                    rs.getString("marca"),
                    rs.getString("modelo"),
                    rs.getInt("anio"),
                    rs.getDouble("precio_base"),
                    rs.getString("estado"),
                    cliente,
                    rs.getInt("kilometraje"),
                    rs.getBoolean("revision_tecnica_al_dia"),
                    rs.getBoolean("sin_siniestros_graves")
            );
        }
    }
}
