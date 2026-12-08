package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;

public interface OrdenImpresionDAO {
    List<OrdenImpresion> obtenerTodos() throws PersistenciaException;

    void insertar(OrdenImpresion ordenImpresion) throws PersistenciaException;

    void actualizar(OrdenImpresion ordenImpresion) throws PersistenciaException;

    void eliminar(String codigoOrden) throws PersistenciaException;
}
