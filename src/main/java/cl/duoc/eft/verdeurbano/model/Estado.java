package cl.duoc.eft.verdeurbano.model;

// Se creo una clase tipo enum debido a que las opciones que tenia que tener estado eran especificas
// Una clase tipo enum justamente sirve para "achicar" la cantidad de lineas de codigo encerrando
// los datos especificos como dias de la semana, estados de maquinaria o distintos tipos de informacion
// que no cambia a lo largo del codigo, de la misma forma que es el estado en el OrdenJardineria.
public enum Estado {
    PENDIENTE, EN_PROCESO, FINALIZADA
}
