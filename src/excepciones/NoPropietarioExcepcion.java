package excepciones;

// La propiedad no pertenece al jugador.
public class NoPropietarioExcepcion extends PropiedadExcepcion {

    public NoPropietarioExcepcion(String mensaje) {
        super(mensaje);
    }
}
