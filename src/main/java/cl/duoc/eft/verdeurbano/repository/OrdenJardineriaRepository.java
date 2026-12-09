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

    public List<OrdenJardineria> listarOrdenes() throws PersistenciaException{
        return dao.listar();
    }

    public void registrarOrden(OrdenJardineria orden) throws PersistenciaException {
        if(orden !=null && buscar(orden.getCodigo()) !=null){
            throw new PersistenciaException("Ya existe una orden con el codigo "+orden.getCodigo());
        }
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

    public OrdenJardineria buscar(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        for (OrdenJardineria orden : dao.listar()) {
            if (orden.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return orden;
            }
        }
        return null;
    }

    public List<OrdenJardineria> buscar(String texto, String tipo) throws PersistenciaException {
        List<OrdenJardineria> filtradas = new ArrayList<>();
        String criterio = (texto == null) ? "" : texto.trim().toLowerCase();
        String tipoFiltro = (tipo == null) ? "Todos" : tipo.trim();

        for (OrdenJardineria orden : dao.listar()) {
            boolean coincideTipo = tipoFiltro.equalsIgnoreCase("Todos")
                    || (tipoFiltro.equalsIgnoreCase("Poda") && orden instanceof Poda)
                    || (tipoFiltro.equalsIgnoreCase("Riego") && orden instanceof Riego);

            String codOrden = (orden.getCodigo() != null) ? orden.getCodigo().toLowerCase() : "";
            String nomSol = (orden.getSolicitante() != null && orden.getSolicitante().getNombre() != null)
                    ? orden.getSolicitante().getNombre().toLowerCase() : "";

            boolean coincideTexto = criterio.isEmpty()
                    || codOrden.contains(criterio)
                    || nomSol.contains(criterio);
            if (coincideTipo && coincideTexto) {
                filtradas.add(orden);
            }
        }
        return filtradas;
    }

}
