package cl.duoc.ecoprint.dao;
import cl.duoc.ecoprint.model.OrdenImpresion;
import cl.duoc.ecoprint.model.Documento;
import cl.duoc.ecoprint.model.Afiche;
import cl.duoc.ecoprint.model.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class OrdenImpresionMySQLDAO implements OrdenImpresionDAO {

    @Override
    public List<OrdenImpresion> obtenerTodos() throws PersistenciaException {
        List<OrdenImpresion> lista = new ArrayList<>();
        String query = "SELECT " +
                "m.placeholder, " +
                "m.placeholder, " +
                "m.placeholder, " +
                "m.placeholder, " +
                "t.placeholder " +
                "FROM ordenes m " +
                "JOIN placeholder t ON m.placeholder = t.placeholder " +
                "JOIN placeholder c ON m placeholder = c.placeholder " +
                "ORDER BY m.placeholder ";
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement bus = conexion.prepareStatement(query);
            ResultSet rs = bus.executeQuery()) {
            while(rs.next()){
                String placeholder = rs.getString("placeholder");
                Cliente cliente = new Cliente(rs.getString("placeholder"), rs.getString("placeholder"), rs.getString("placeholder"));
                OrdenImpresion m;
                if (Documento.TIPO.equals(placeholder)){
                    m = new Documento (rs.getString("placeholder"),
                            rs.getString("placeholder"),
                            rs.getInt("placeholder"),
                            cliente,
                            rs.getInt("placeholder"),
                            rs.getString("placeholder"));
                } else if (Afiche.TIPO.equals(placeholder)) {
                    m = new Afiche(rs.getString("placeholder"),
                            rs.getString("placeholder"),
                            rs.getInt("placeholder"),
                            cliente,
                            rs.getString("placeholder"),
                            rs.getString("placeholder"));
                } else {
                    throw new PersistenciaException("Tipo de orden desconocida");
                }
                String estado = rs.getString("Placeholder");
                while (!m.getEstado().equals(estado)) { m.avanzarEstado(); }
                lista.add(m);
            }
        } catch (SQLException | IllegalArgumentException e){
            throw new PersistenciaException("Error al listar", e);
        }
        return lista;
    }

    @Override
    public void insertar(OrdenImpresion ordenImpresion) throws PersistenciaException {
        try {Connection conexion = ConexionBD.getConnection();
            String query = "INSERT INTO ordenes(placeholder, placeholder, placeholder, placeholder, placeholder) VALUES (?,?,?,?,?)";
            PreparedStatement ins = conexion.prepareStatement(query);
            ins.setString(1, item.getPlaceholder());
            ins.setString(2, item.getPlaceholder());
            ins.setString(3, item.getPlaceholder());
            ins.setString(4, item.getPlaceholder());
            ins.setString(5, item.getPlaceholder());
            ins.executeUpdate();
        } catch (PersistenciaException p){
            System.out.println("Error al agregar"+ p.getMessage());
        } catch (SQLException e) {
            System.out.println("Error al agregar"+e.getMessage());
        }
    }

    @Override
    public void actualizar(OrdenImpresion ordenImpresion) throws PersistenciaException {
        String sql = "UPDATE ordenes set placeholder=?, placeholder=?, placeholder=?, placeholder=? WHERE placeholder=?";
        try(Connection cn = ConexionBD.getConnection();
            PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, item.getPlaceholder());
            ps.setString(2, item.getPlaceholder());
            ps.setString(3, item.getPlaceholder());  //PLACEHOLDER, NOMBRES DE COLUMNAS
            ps.setString(4, item.getPlaceholder());
            ps.setString(5, item.getPlaceholder());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("Código inexistente");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar", e);
        }
    }

    @Override
    public void eliminar(String codigoOrden) throws PersistenciaException {
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "delete from ordenes where codigo=?";
            PreparedStatement del = conexion.prepareStatement(query);
            del.setString(1, codigoOrden);
            del.executeUpdate();
        } catch (PersistenciaException p){
            System.out.println("Error"+p.getMessage());
        } catch (Exception e) {
            System.out.println("Error al eliminar"+e.getMessage());
        }
    }
}
