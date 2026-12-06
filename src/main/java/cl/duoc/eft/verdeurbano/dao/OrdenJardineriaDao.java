package cl.duoc.eft.verdeurbano.dao;

import cl.duoc.eft.verdeurbano.model.OrdenJardineria;
import cl.duoc.eft.verdeurbano.model.Solicitante;

import java.util.List;

public interface OrdenJardineriaDao {
    List<OrdenJardineria> listar() throws PersistenciaException;

    void Registrar(OrdenJardineria item)throws PersistenciaException;

    void Editar(OrdenJardineria item) throws PersistenciaException;

    void Eliminar(OrdenJardineria orden) throws PersistenciaException ;

    //Declaracion metodos de Solicitante

    void RegistrarSolicitante(Solicitante solicitante)throws PersistenciaException;

    List<Solicitante> listarSolicitante() throws PersistenciaException;

    void avanzarEstado(OrdenJardineria orden) throws PersistenciaException;
}
