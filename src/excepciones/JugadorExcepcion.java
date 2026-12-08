package excepciones;

// Errores del jugador o de su turno: no tiene dinero, ya ha tirado, no está en la cárcel...
public abstract class JugadorExcepcion extends MonopolyExcepcion {

    public JugadorExcepcion(String mensaje) {
        super(mensaje);
    }
}
