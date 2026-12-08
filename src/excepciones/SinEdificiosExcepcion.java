package excepciones;

// No hay edificios de ese tipo que vender.
public class SinEdificiosExcepcion extends EdificioExcepcion {

    public SinEdificiosExcepcion(String mensaje) {
        super(mensaje);
    }
}
