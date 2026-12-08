package excepciones;

// Errores al edificar o vender edificios.
public abstract class EdificioExcepcion extends MonopolyExcepcion {

    public EdificioExcepcion(String mensaje) {
        super(mensaje);
    }
}
