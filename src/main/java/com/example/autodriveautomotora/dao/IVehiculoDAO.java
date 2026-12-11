package com.example.autodriveautomotora.dao;

import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.model.Vehiculo;
import java.util.List;

public interface IVehiculoDAO {
    void insertar(Vehiculo vehiculo) throws PersistenciaException;
    void actualizar(Vehiculo vehiculo) throws PersistenciaException;
    void eliminar(String patente) throws PersistenciaException;
    List<Vehiculo> listarTodos() throws PersistenciaException;
    Vehiculo buscarPorPatente(String patente) throws PersistenciaException;
    int contarTotalPorCliente(String rutCliente) throws PersistenciaException;
}
