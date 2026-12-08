package excepciones;

// La acción no se puede hacer ahora: no hay jugadores, ya ha tirado, no está en la cárcel...
public class AccionNoPermitidaExcepcion extends JugadorExcepcion {

    public AccionNoPermitidaExcepcion(String mensaje) {
        super(mensaje);
    }
}
