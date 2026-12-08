package excepciones;

// Errores con una propiedad: no está disponible, no es del jugador, problemas de hipoteca.
public abstract class PropiedadExcepcion extends MonopolyExcepcion {

    public PropiedadExcepcion(String mensaje) {
        super(mensaje);
    }
}
