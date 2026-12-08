package excepciones;

// Problemas de hipoteca: ya está hipotecada, no lo está, o una hipoteca impide edificar.
public class HipotecaExcepcion extends PropiedadExcepcion {

    public HipotecaExcepcion(String mensaje) {
        super(mensaje);
    }
}
