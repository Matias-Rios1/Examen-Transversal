package cl.duoc.eft.verdeurbano.repository;

import cl.duoc.eft.verdeurbano.dao.OrdenJardineriaDao;
import cl.duoc.eft.verdeurbano.dao.PersistenciaException;
import cl.duoc.eft.verdeurbano.model.OrdenJardineria;
import cl.duoc.eft.verdeurbano.model.Poda;
import cl.duoc.eft.verdeurbano.model.Riego;
import cl.duoc.eft.verdeurbano.model.Solicitante;

import java.util.ArrayList;
import java.util.List;

public class OrdenJardineriaRepository {
    private final OrdenJardineriaDao dao;

    public OrdenJardineriaRepository(OrdenJardineriaDao dao){
        if(dao==null){
            throw new IllegalArgumentException("El DAO no debe ser nulo");
        }
        this.dao=dao;
    }
    public List<OrdenJardineria> listarOdenes() throws PersistenciaException{
        return dao.listar();
    }
    public void registrarOrden(OrdenJardineria orden) throws PersistenciaException {
        dao.Registrar(orden);
    }

    public void editarOrden(OrdenJardineria orden) throws PersistenciaException {
        dao.Editar(orden);
    }

    public void eliminarOrden(OrdenJardineria orden) throws PersistenciaException {
        dao.Eliminar(orden);
    }

    public void avanzarEstado(OrdenJardineria orden) throws PersistenciaException {
        dao.avanzarEstado(orden);
    }

    public void registrarSolicitante(Solicitante solicitante) throws PersistenciaException {
        dao.RegistrarSolicitante(solicitante);
    }

    public List<Solicitante> listarSolicitantes() throws PersistenciaException {
        return dao.listarSolicitante();
    }

}
