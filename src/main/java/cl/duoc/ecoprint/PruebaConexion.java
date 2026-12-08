package cl.duoc.ecoprint;

import cl.duoc.ecoprint.dao.OrdenImpresionMySQLDAO;
import cl.duoc.ecoprint.dao.PersistenciaException;
import cl.duoc.ecoprint.model.OrdenImpresion;

import java.util.List;

public class PruebaConexion {

    public static void main(String[] args) {

        OrdenImpresionMySQLDAO dao = new OrdenImpresionMySQLDAO();

        try {
            List<OrdenImpresion> lista = dao.obtenerTodos();

            System.out.println("Conexion exitosa");
            System.out.println("Total de ordenes: " + lista.size());

            for (OrdenImpresion orden : lista) {
                System.out.println(
                        orden.getCodigoOrden() + " | " +
                                orden.getCliente().getNombre() + " | " +
                                orden.getEstado() + " | $" +
                                orden.calcularValor());
            }
        } catch (PersistenciaException e) {
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
