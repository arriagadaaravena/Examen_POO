package cl.duoc.ecoprint.dao;

import cl.duoc.ecoprint.database.ConexionBD;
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

        String query = "SELECT o.cod_orden, o.desc_orden, o.cop_orden, o.est_orden, o.tipo_orden," +
                "c.cod_cliente, c.nom_cliente, c.correo_cliente, " +
                "d.pag_docum, d.mod_docum, a.tamano_afi, a.acabado_afi " +
                "FROM orden o " +
                "JOIN cliente c ON o.cod_cliente = c.cod_cliente " +
                "LEFT JOIN documento d ON o.cod_orden = d.cod_orden " +
                "LEFT JOIN afiche a ON o.cod_orden = a.cod_orden " +
                "ORDER BY o.cod_orden ";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement bus = conexion.prepareStatement(query);
             ResultSet rs = bus.executeQuery()) {

            while (rs.next()) {
                String tipo = rs.getString("tipo_orden");

                Cliente cliente = new Cliente(
                        rs.getString("cod_cliente"),
                        rs.getString("nom_cliente"),
                        rs.getString("correo_cliente"));

                OrdenImpresion orden;

                if (Documento.TIPO.equals(tipo)) {
                    orden = new Documento(
                            rs.getString("cod_orden"),
                            rs.getString("desc_orden"),
                            rs.getInt("cop_orden"),
                            cliente,
                            rs.getInt("pag_docum"),
                            rs.getString("mod_docum"));

                } else if (Afiche.TIPO.equals(tipo)) {
                    orden = new Afiche(rs.getString("cod_orden"),
                            rs.getString("desc_orden"),
                            rs.getInt("cop_orden"),
                            cliente,
                            rs.getString("tamano_afi"),
                            rs.getString("acabado_afi"));

                } else {
                    throw new PersistenciaException("Tipo de orden desconocido");
                }
                String estado = rs.getString("est_orden");

                if ("En proceso".equals(estado)) {
                    orden.avanzarEstado();

                } else if ("Finalizada".equals(estado)) {
                    orden.avanzarEstado();
                    orden.avanzarEstado();

                } else if (!"Pendiente".equals(estado)) {
                    throw new PersistenciaException("Estado de orden desconocido");
                }
                lista.add(orden);

            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("Error al listar", e);
        }
        return lista;
    }

    @Override
    public void insertar(OrdenImpresion ordenImpresion)
            throws PersistenciaException {

        if (!"Pendiente".equals(ordenImpresion.getEstado())) {
            throw new PersistenciaException("Una orden nueva debe estar pendiente");
        }

        String query = "INSERT INTO orden (cod_orden, desc_orden, cop_orden, " +
                "est_orden, cod_cliente, tipo_orden) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                String tipo;

                if (ordenImpresion instanceof Documento) {
                    tipo = Documento.TIPO;
                } else if (ordenImpresion instanceof Afiche) {
                    tipo = Afiche.TIPO;
                } else {
                    throw new PersistenciaException("Tipo de orden desconocido");
                }

                try (PreparedStatement ins = conexion.prepareStatement(query)) {

                    ins.setString(1, ordenImpresion.getCodigoOrden());
                    ins.setString(2, ordenImpresion.getDescripcion());
                    ins.setInt(3, ordenImpresion.getCopias());
                    ins.setString(4, ordenImpresion.getEstado());
                    ins.setString(5, ordenImpresion.getCliente().getCodigo());
                    ins.setString(6, tipo);

                    if (ins.executeUpdate() == 0) {
                        throw new PersistenciaException("No fue posible insertar la orden");
                    }
                }

                if (ordenImpresion instanceof Documento) {

                    Documento documento = (Documento) ordenImpresion;

                    String sql = "INSERT INTO documento " +
                            "(cod_orden, pag_docum, mod_docum) VALUES (?, ?, ?)";

                    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                        ps.setString(1, documento.getCodigoOrden());
                        ps.setInt(2, documento.getPaginas());
                        ps.setString(3, documento.getModalidad());

                        if (ps.executeUpdate() == 0) {
                            throw new PersistenciaException("No fue posible insertar el documento");
                        }
                    }

                } else if (ordenImpresion instanceof Afiche) {

                    Afiche afiche = (Afiche) ordenImpresion;

                    String sql = "INSERT INTO afiche " +
                            "(cod_orden, tamano_afi, acabado_afi) VALUES (?, ?, ?)";

                    try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                        ps.setString(1, afiche.getCodigoOrden());
                        ps.setString(2, afiche.getTamano());
                        ps.setString(3, afiche.getAcabado());

                        if (ps.executeUpdate() == 0) {
                            throw new PersistenciaException("No fue posible insertar el afiche");
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw new PersistenciaException("Error al agregar", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al agregar", e);
        }
    }

    @Override
    public void actualizar(OrdenImpresion ordenImpresion)
            throws PersistenciaException {

        String sql = "UPDATE orden SET desc_orden=?, cop_orden=?, est_orden=?, " +
                "cod_cliente=? WHERE cod_orden=? AND tipo_orden=? " +
                "AND est_orden <> 'Finalizada' " +
                "AND (est_orden=? " +
                "OR (est_orden = 'Pendiente' AND ? = 'En proceso') " +
                "OR (est_orden = 'En proceso' AND ? = 'Finalizada'))";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                String tipo;

                if (ordenImpresion instanceof Documento) {
                    tipo = Documento.TIPO;
                } else if (ordenImpresion instanceof Afiche) {
                    tipo = Afiche.TIPO;
                } else {
                    throw new PersistenciaException("Tipo de orden desconocido");
                }

                try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                    ps.setString(1, ordenImpresion.getDescripcion());
                    ps.setInt(2, ordenImpresion.getCopias());
                    ps.setString(3, ordenImpresion.getEstado());
                    ps.setString(4, ordenImpresion.getCliente().getCodigo());
                    ps.setString(5, ordenImpresion.getCodigoOrden());
                    ps.setString(6, tipo);
                    ps.setString(7, ordenImpresion.getEstado());
                    ps.setString(8, ordenImpresion.getEstado());
                    ps.setString(9, ordenImpresion.getEstado());

                    if (ps.executeUpdate() == 0) {
                        throw new PersistenciaException(
                                "Orden inexistente, finalizada o modificación no permitida");
                    }
                }

                if (ordenImpresion instanceof Documento) {

                    Documento documento = (Documento) ordenImpresion;

                    String query = "UPDATE documento SET pag_docum=?, " +
                            "mod_docum=? WHERE cod_orden=?";

                    try (PreparedStatement ps = conexion.prepareStatement(query)) {

                        ps.setInt(1, documento.getPaginas());
                        ps.setString(2, documento.getModalidad());
                        ps.setString(3, documento.getCodigoOrden());

                        if (ps.executeUpdate() == 0) {
                            throw new PersistenciaException("Documento inexistente");
                        }
                    }

                } else if (ordenImpresion instanceof Afiche) {

                    Afiche afiche = (Afiche) ordenImpresion;

                    String query = "UPDATE afiche SET tamano_afi=?, " +
                            "acabado_afi=? WHERE cod_orden=?";

                    try (PreparedStatement ps = conexion.prepareStatement(query)) {

                        ps.setString(1, afiche.getTamano());
                        ps.setString(2, afiche.getAcabado());
                        ps.setString(3, afiche.getCodigoOrden());

                        if (ps.executeUpdate() == 0) {
                            throw new PersistenciaException("Afiche inexistente");
                        }
                    }
                }

                conexion.commit();

            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw new PersistenciaException("Error al actualizar", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar", e);
        }
    }

    @Override
    public void eliminar(String codigoOrden) throws PersistenciaException {

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);

            try {
                String sqlDocumento = "DELETE FROM documento WHERE cod_orden=?";

                try (PreparedStatement ps = conexion.prepareStatement(sqlDocumento)) {

                    ps.setString(1, codigoOrden);
                    ps.executeUpdate();
                }

                String sqlAfiche = "DELETE FROM afiche WHERE cod_orden=?";

                try (PreparedStatement ps = conexion.prepareStatement(sqlAfiche)) {

                    ps.setString(1, codigoOrden);
                    ps.executeUpdate();
                }

                String query = "DELETE FROM orden WHERE cod_orden=? " +
                        "AND est_orden <> 'Finalizada'";

                try (PreparedStatement del = conexion.prepareStatement(query)) {

                    del.setString(1, codigoOrden);

                    if (del.executeUpdate() == 0) {
                        throw new PersistenciaException("Orden inexistente o finalizada");
                    }
                }

                conexion.commit();

            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw new PersistenciaException("Error al eliminar", e);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar", e);
        }
    }
}