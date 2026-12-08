package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;
}
