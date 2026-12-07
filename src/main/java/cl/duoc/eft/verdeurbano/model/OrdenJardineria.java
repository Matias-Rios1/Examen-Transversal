package cl.duoc.eft.verdeurbano.model;

public abstract class OrdenJardineria implements Resumible {
    // Tomamos los valores del enum y los transformamos a minusculas para poder ocuparlos sin problema en el codigo
    public static final String PENDIENTE = "pendiente";
    public static final String EN_PROCESO = "en proceso";
    public static final String FINALIZADA = "finalizada";

    // Creamos los atributos comunes entregados por el enunciado.
    // codigo, descripcion, cantidad de visitas, estado y referencia a Solicitante
    private final String codigo;
    private String descripcion;
    private int cantVisitas; // cantidad de visitas
    private Estado estado;
    private final Solicitante solicitante;

    public OrdenJardineria(String codigo, String descripcion, int cantVisitas, Solicitante solicitante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantVisitas = cantVisitas;
        this.solicitante = solicitante;
        this.estado = Estado.PENDIENTE;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantVisitas() {
        return cantVisitas;
    }

    public void setCantVisitas(int cantVisitas) {
        this.cantVisitas = cantVisitas;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public abstract double calcularValor();

    public abstract String getTipo();
}
