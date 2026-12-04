package cl.duoc.eft.verdeurbano.model;

/*
Creamos la clase hija Riego como nos pide el enunciado, esta tambien extiende de OrdenJardineria
y tiene dos atributos propios: sistema y sector.
 */
public final class Riego extends OrdenJardineria{
    public static final String TIPO = "Riego";

    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantVisitas, Solicitante solicitante, String sistema, String sector) {
        super(codigo, descripcion, cantVisitas, solicitante);
        this.sistema = sistema;
        this.sector = sector;
    }

    public String getSistema() {
        return sistema;
    }

    public void setSistema(String sistema) {
        if (!sistema.equals("goteo") && !sistema.equals("aspersion")){
            throw new IllegalArgumentException("El sistema debe de ser goteo o aspersion"); // aplicamos las condiciones en los setter
        }
        this.sistema = sistema;
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        if (!sector.equals("interior") && !sector.equals("exterior")) {
            throw new IllegalArgumentException("El sector debe de ser interior o exterior");
        }
        this.sector = sector;
    }

    @Override
    public double calcularValor() {
        double tarifa;
        double recargo;

        if (sistema.equals("goteo")) {
            tarifa = 2000;
        } else {
            tarifa = 3500;
        }
        if (sector.equals("interior")) {
            recargo = 0;
        } else {
            recargo = 500;
        }

        return getCantVisitas() * (tarifa + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Riego: " + getCodigo() +
                "Sistema: " + sistema +
                "Sector: " + sector +
                getCantVisitas() + " Cantidad de visitas";
    }

    @Override
    public String getTipo() {
        return "Riego";
    }
}
