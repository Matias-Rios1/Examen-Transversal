package cl.duoc.eft.verdeurbano.dao;

import cl.duoc.eft.verdeurbano.conexion.ConexionBD;
import cl.duoc.eft.verdeurbano.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MySqlDao implements OrdenJardineriaDao{
    @Override
    public List<OrdenJardineria> listar() throws PersistenciaException {
        List<OrdenJardineria> lista = new ArrayList<>();

        String sql = "SELECT o.codigo, o.descripcion, o.cant_visitas, o.estado,\n" +
                     "       o.plantas, o.altura, o.sistema, o.sector,\n" +
                     "       t.descripcion AS tipo,\n" +
                     "       s.codigo_solicitante, s.nombre AS sol_nombre, s.correo AS sol_correo\n" +
                     "FROM orden_jardineria o\n" +
                     "JOIN solicitante s ON o.codigo_solicitante = s.codigo_solicitante\n" +
                     "JOIN tipo_orden t ON o.id_tipo = t.id_tipo\n" +
                     "ORDER BY o.codigo;";

        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Solicitante solicitante = new Solicitante(
                        rs.getString("codigo_solicitante"),
                        rs.getString("sol_nombre"),
                        rs.getString("sol_correo")
                );

                String tipo = rs.getString("tipo");
                OrdenJardineria orden;

                if ("poda".equalsIgnoreCase(tipo)) {
                    orden = new Poda(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cant_visitas"),
                            solicitante,
                            rs.getInt("plantas"),
                            rs.getString("altura")
                    );
                } else if ("riego".equalsIgnoreCase(tipo)) {
                    orden = new Riego(
                            rs.getString("codigo"),
                            rs.getString("descripcion"),
                            rs.getInt("cant_visitas"),
                            solicitante,
                            rs.getString("sistema"),
                            rs.getString("sector")
                    );
                } else {
                    throw new PersistenciaException("Tipo de orden desconocida en el sistema: " + tipo);
                }

                String estadoBD = rs.getString("estado").trim().toUpperCase().replace(" ", "_");
                orden.setEstado(Estado.valueOf(estadoBD));

                lista.add(orden);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar órdenes de jardinería: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public void Registrar(OrdenJardineria item) throws PersistenciaException {

    }

    @Override
    public void Editar(OrdenJardineria item) throws PersistenciaException {

    }

    @Override
    public void Eliminar(OrdenJardineria codigo) throws PersistenciaException {

    }

    @Override
    public void RegistrarSolicitante(Solicitante solicitante) throws PersistenciaException {

        String sql = "INSERT INTO solicitante (codigo_solicitante, nombre, correo)\n" +
                     "VALUES(?,?,?);";

        try(Connection cn = ConexionBD.conexion();
            PreparedStatement ps =cn.prepareStatement(sql)){

            ps.setString(1,solicitante.getCodigo());
            ps.setString(2,solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());

            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Error al registrar solicitante:"+e.getMessage(),e);
        }

    }

    @Override
    public List<Solicitante> listarSolicitante() throws PersistenciaException {
        List<Solicitante> lista = new ArrayList<>();

        String sql = "SELECT codigo_solicitante, nombre, correo FROM solicitante";

        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Solicitante(
                        rs.getString("CODIGO"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los solicitantes", e);
        }
        return lista;
    }
}
