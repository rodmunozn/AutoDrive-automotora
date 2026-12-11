package com.example.autodriveautomotora.dao;

import com.example.autodriveautomotora.exception.PersistenciaException;
import com.example.autodriveautomotora.model.Cliente;
import java.util.List;

public interface IClienteDAO {
    void insertar(Cliente cliente) throws PersistenciaException;
    List<Cliente> listarTodos() throws PersistenciaException;
    Cliente buscarPorRut(String rut) throws PersistenciaException;
}
