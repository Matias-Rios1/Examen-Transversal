package cl.duoc.eft.verdeurbano.model;

/*
Segun el enunciado, esta clase debe de extender de OrdenJardineria y tener dos atributos propios
plantas como int y altura como string.
 */
public final class Poda extends OrdenJardineria{
    public static final String TIPO = "Poda";
    private static final int MIN_PLANTAS = 1;
    private static final int MAX_PLANTAS = 500; // con esto podemos hacer mas facil los limites de plantas y podemos modificarlo en caso de que se use en varios parametros

    private int plantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantVisitas, Solicitante solicitante, int plantas, String altura) {
        super(codigo, descripcion, cantVisitas, solicitante);
        this.plantas = plantas;
        this.altura = altura;
    }

    public int getPlantas() {
        return plantas;
    }

    public void setPlantas(int plantas) {
        if (plantas < 1) {
            throw new IllegalArgumentException("La cantidad de plantas no puede ser menor a 1"); // Agregamos las RN dentro del setter
        }
        if (plantas > 500) {
            throw new IllegalArgumentException("La cantidad de plantas no puede ser mayor a 500");
        }
        this.plantas = plantas;
    }

    public String getAltura() {
        return altura;
    }

    public void setAltura(String altura) {
        if (!altura.equals("baja") && !altura.equals("alta")) {
            throw new IllegalArgumentException("La altura debe ser baja o alta");
        }
        this.altura = altura;
    }

    @Override
    public double calcularValor() {
        double tarifa;
        if (altura.equals("baja")) {
            tarifa = 50;
        } else {
            tarifa = 150;
        }
        return getCantVisitas() * plantas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Poda: " + getCodigo() +
                plantas + " Plantas" +
                "Altura: " + altura +
                getCantVisitas() + " Cantidad de visitas";
    }

    @Override
    public String getTipo() {
        return "Poda";
    }
}
