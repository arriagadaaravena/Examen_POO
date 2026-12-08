package cl.duoc.ecoprint.repository;

import cl.duoc.ecoprint.dao.ClienteDAO;
import cl.duoc.ecoprint.dao.OrdenImpresionDAO;
import cl.duoc.ecoprint.dao.PersistenciaException;
import cl.duoc.ecoprint.model.Cliente;
import cl.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;
import java.util.ArrayList;

public class OrdenImpresionRepository {
    private OrdenImpresionDAO ordenDAO;
    private ClienteDAO clienteDAO;

    public OrdenImpresionRepository(OrdenImpresionDAO ordenDAO,
                                    ClienteDAO clienteDAO) {
        this.ordenDAO = ordenDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<OrdenImpresion> obtenerTodos()
            throws PersistenciaException {
        return ordenDAO.obtenerTodos();
    }

    public List<Cliente> obtenerClientes()
            throws PersistenciaException {
        return clienteDAO.obtenerTodos();
    }

    public void insertar(OrdenImpresion orden) throws PersistenciaException {

        for (OrdenImpresion existente : ordenDAO.obtenerTodos()) {

            if (existente.getCodigoOrden().equals(orden.getCodigoOrden())) {

                throw new IllegalArgumentException("El código de orden ya existe");
            }
        }

        ordenDAO.insertar(orden);
    }

    public void actualizar(OrdenImpresion orden) throws PersistenciaException {

        for (OrdenImpresion existente : ordenDAO.obtenerTodos()) {

            if (existente.getCodigoOrden().equals(orden.getCodigoOrden())) {

                if ("Finalizada".equals(existente.getEstado())) {
                    throw new IllegalArgumentException("No se puede editar una orden finalizada");
                }

                ordenDAO.actualizar(orden);
                return;
            }
        }
        throw new IllegalArgumentException("La orden no existe");
    }

    public void eliminar(String codigoOrden) throws PersistenciaException {

        for (OrdenImpresion existente : ordenDAO.obtenerTodos()) {

            if (existente.getCodigoOrden().equals(codigoOrden)) {

                if ("Finalizada".equals(existente.getEstado())) {
                    throw new IllegalArgumentException("No se puede eliminar una orden finalizada");
                }

                ordenDAO.eliminar(codigoOrden);
                return;
            }
        }
        throw new IllegalArgumentException("La orden no existe");
    }

    public void insertarCliente(Cliente cliente) throws PersistenciaException {

        for (Cliente existente : clienteDAO.obtenerTodos()) {

            if (existente.getCodigo().equals(cliente.getCodigo())) {
                throw new IllegalArgumentException("El código de cliente ya existe");
            }
        }

        clienteDAO.insertar(cliente);
    }

    public List<OrdenImpresion> buscar(String texto) throws PersistenciaException {

        List<OrdenImpresion> lista = new ArrayList<>();

        texto = texto.toLowerCase().trim();

        for (OrdenImpresion orden : ordenDAO.obtenerTodos()) {

            if (orden.getCodigoOrden().toLowerCase().contains(texto) || orden.getCliente().getNombre()
                    .toLowerCase().contains(texto)) {

                lista.add(orden);
            }
        }

        return lista;
    }

    public List<OrdenImpresion> buscar(Cliente cliente) throws PersistenciaException {

        List<OrdenImpresion> lista = new ArrayList<>();

        for (OrdenImpresion orden : ordenDAO.obtenerTodos()) {

            if (orden.getCliente().getCodigo().equals(cliente.getCodigo())) {

                lista.add(orden);
            }
        }

        return lista;
    }

    public void avanzarEstado(String codigoOrden) throws PersistenciaException {

        for (OrdenImpresion orden : ordenDAO.obtenerTodos()) {

            if (orden.getCodigoOrden().equals(codigoOrden)) {

                orden.avanzarEstado();
                ordenDAO.actualizar(orden);
                return;
            }
        }

        throw new IllegalArgumentException("La orden no existe");
    }
}
