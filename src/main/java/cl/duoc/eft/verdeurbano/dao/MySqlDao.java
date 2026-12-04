package cl.duoc.eft.verdeurbano.dao;

import cl.duoc.eft.verdeurbano.conexion.ConexionBD;
import cl.duoc.eft.verdeurbano.model.OrdenJardineria;
import cl.duoc.eft.verdeurbano.model.Solicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MySqlDao implements OrdenJardineriaDao{
    @Override
    public List<OrdenJardineria> listar() throws PersistenciaException {
        System.out.println("Listo para listar");
        List<OrdenJardineria> lista = new ArrayList<>();

        String sql = "SELECT o.codigo, o.descripcion, o.cantidad_viisitas, o.estado,\n" +
                     "        o.plantas, o.altura, o.sistema, o.sector,\n" +
                     "        t.descripcion AS tipo,\n" +
                     "        s.codigo AS sol_codigo, s.nombre AS sol_nombre, s.correo AS sol_correo\n" +
                     "FROM ordenes_jardineria o\n" +
                     "JOIN solicitantes s ON o.codigo_solicitante = s.codigo\n" +
                     "JOIN tipos_orden t ON o.id_tipo = t.id_tipo\n" +
                     "ORDER BY o.codigo;";
        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps =cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){

            while (rs.next()){

            }
        }

        return List.of();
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

    }

    @Override
    public void listarSolicitantes() throws PersistenciaException {

    }
}
