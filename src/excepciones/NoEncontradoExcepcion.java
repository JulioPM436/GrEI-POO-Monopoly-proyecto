package excepciones;

// No existe la casilla, el jugador, el avatar, el grupo o el fichero indicado.
public class NoEncontradoExcepcion extends ComandoExcepcion {

    public NoEncontradoExcepcion(String mensaje) {
        super(mensaje);
    }
}
