package cl.duoc.eft.verdeurbano.dao;

import cl.duoc.eft.verdeurbano.conexion.ConexionBD;
import cl.duoc.eft.verdeurbano.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySqlDao implements OrdenJardineriaDao{
    private String estadoTextobd(Estado estado){
        if(estado ==Estado.PENDIENTE){
            return "pendiente";
        }else if (estado == Estado.EN_PROCESO){
            return "en proceso";

        }else{
            return "finalizada";
        }
    }

    private Estado textoBdEstado(String texto) throws PersistenciaException{

        String normalizado = texto.trim().toUpperCase().replace(" ","_");
        return Estado.valueOf(normalizado);
    }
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
                orden.setEstado(textoBdEstado(rs.getString("estado")));
                lista.add(orden);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar órdenes de jardinería: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public void Registrar(OrdenJardineria item) throws PersistenciaException {
        String sql= "INSERT INTO orden_jardineria\n" +
                    "(codigo, id_tipo, descripcion, cant_visitas, estado, codigo_solicitante, plantas, altura, sistema, sector)\n" +
                    "VALUES(?,?,?,?,?,?,?,?,?,?);";
        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps =cn.prepareStatement(sql)){

            ps.setString(1,item.getCodigo());
            ps.setString(3, item.getDescripcion());
            ps.setInt(4, item.getCantVisitas());
            ps.setString(5, estadoTextobd(item.getEstado()));
            ps.setString(6, item.getSolicitante().getCodigo());

            if(item instanceof Poda){
                ps.setInt(2,1);
                ps.setInt(7,((Poda) item).getPlantas());
                ps.setString(8, ((Poda) item).getAltura());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10,Types.VARCHAR);
            } else if (item instanceof Riego) {
                ps.setInt(2,2);
                ps.setNull(7,Types.INTEGER);
                ps.setNull(8,Types.VARCHAR);
                ps.setString(9,((Riego) item).getSistema());
                ps.setString(10, ((Riego) item).getSector());

            }else{
                throw new PersistenciaException("tipo  de orden erronea");
            }
            ps.executeUpdate();
        }catch (SQLException e){
            throw new PersistenciaException("Error al registrar orden"+e.getMessage(),e);
        }
    }

    @Override
    public void Editar(OrdenJardineria item) throws PersistenciaException {
        if(item==null){
            throw new PersistenciaException("La orden a editar no debe ser nula");
        }
        if(item.getEstado()==Estado.FINALIZADA){
            throw new PersistenciaException("No puede una orden ya finalizada ");

        }
        String sql= "UPDATE orden_jardineria\n" +
                    "SEt id_tipo=?, descripcion=?, cant_visitas=?, estado=?,\n" +
                    "    codigo_solicitante=?, plantas=?, altura=?, sistema=?,sector=?\n" +
                    "WHERE codigo= ?;";
        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)){
             ps.setString(2,item.getDescripcion());
             ps.setInt(3, item.getCantVisitas());
             ps.setString(4, estadoTextobd(item.getEstado()));
             ps.setString(5, item.getSolicitante().getCodigo());

             if (item instanceof Poda){
                 ps.setInt(1,1);
                 ps.setInt(6, ((Poda) item).getPlantas());
                 ps.setString(7, ((Poda) item).getAltura());
                 ps.setNull(8, Types.VARCHAR);
                 ps.setNull(9, Types.VARCHAR);
             }else if (item instanceof Riego){
                 ps.setInt(1,2);
                 ps.setNull(6, Types.INTEGER);
                 ps.setNull(7, Types.VARCHAR);
                 ps.setString(8, ((Riego) item).getSistema());
                 ps.setString(9, ((Riego) item).getSector());

             }else{
                 throw new PersistenciaException("");
             }
             ps.setString(10,item.getCodigo());
             int filas = ps.executeUpdate();
             if (filas ==0){
                 throw new PersistenciaException("No se encontro ningun orden"+ item.getCodigo());

             }
        }catch (SQLException e){
            throw new PersistenciaException("Error al editas la orden" +e.getMessage());
        }

    }

    @Override
    public void Eliminar(OrdenJardineria orden) throws PersistenciaException {
        if(orden==null){
            throw new PersistenciaException("La orden no debe ser nula");
        }
        if(orden.getEstado()==Estado.FINALIZADA){
            throw new PersistenciaException("No se puede eliminar una orden ya finalizada");
        }
        String sql="DELETE FROM orden_jardineria WHERE codigo=?";

        try(Connection cn=ConexionBD.conexion();
            PreparedStatement ps = cn.prepareStatement(sql)){

            ps.setString(1, orden.getCodigo());

            int filas= ps.executeUpdate();
            if(filas==0){
                throw new PersistenciaException("No se encontro ninguna orden con codigo"+ orden.getCodigo());
            }
        }catch (SQLException e){
            throw new PersistenciaException("Error al aliminar la orden"+ e.getMessage(),e);
        }

    }

    @Override
    public void RegistrarSolicitante(Solicitante solicitante) throws PersistenciaException {
        String sql = "INSERT INTO solicitante (codigo_solicitante, nombre, correo)\n" +
                "VALUES(?,?,?);";

        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, solicitante.getCodigo());
            ps.setString(2, solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());

            int filas = ps.executeUpdate();
            if(filas==0){
                throw new PersistenciaException("No se puede registrar solicitante");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar solicitante: " + e.getMessage(), e);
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
                        rs.getString("codigo_solicitante"),
                        rs.getString("NOMBRE"),
                        rs.getString("CORREO")));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los solicitantes", e);
        }
        return lista;
    }

    @Override
    public void avanzarEstado(OrdenJardineria orden) throws PersistenciaException {
        if(orden==null){
            throw new PersistenciaException("Debe seleccionar una orden para avanzar su estado");
        }
        Estado estadoActual=orden.getEstado();
        Estado nuevoEstado;
        if (estadoActual == Estado.PENDIENTE) {
            nuevoEstado = Estado.EN_PROCESO;
        } else if (estadoActual == Estado.EN_PROCESO) {
            nuevoEstado = Estado.FINALIZADA;
        } else {
            throw new PersistenciaException("La orden ya se encuentra finalizada y no puede avanzar de estado");
        }

        String sql = "UPDATE orden_jardineria SET estado = ? WHERE codigo = ?;";

        try (Connection cn = ConexionBD.conexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, estadoTextobd(nuevoEstado));
            ps.setString(2, orden.getCodigo());


            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró ninguna orden con código " + orden.getCodigo());
            }

            orden.setEstado(nuevoEstado);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al avanzar el estado de la orden " + e.getMessage(), e);
        }
    }
    }

