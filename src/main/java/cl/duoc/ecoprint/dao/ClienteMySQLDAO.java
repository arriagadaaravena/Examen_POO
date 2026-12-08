package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.database.ConexionBD;
import cl.duoc.ecoprint.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySQLDAO implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {

        List<Cliente> lista = new ArrayList<>();

        String query = "SELECT cod_cliente, nom_cliente, correo_cliente FROM cliente ORDER BY cod_cliente";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("cod_cliente"),
                        rs.getString("nom_cliente"),
                        rs.getString("correo_cliente")
                );

                lista.add(cliente);
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al listar clientes", e);
        }
        return lista;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String query = "INSERT INTO cliente (cod_cliente, nom_cliente, correo_cliente) VALUES (?,?,?)";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el cliente");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar cliente", e);
        }

    }
}
