package excepciones;

// La casilla no se puede comprar: ya tiene dueño, no es una propiedad, no es un solar...
public class PropiedadNoDisponibleExcepcion extends PropiedadExcepcion {

    public PropiedadNoDisponibleExcepcion(String mensaje) {
        super(mensaje);
    }
}
