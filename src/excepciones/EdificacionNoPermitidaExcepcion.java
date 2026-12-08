package excepciones;

// No se puede edificar: ya hay 4 casas, falta el hotel, no es dueño del grupo...
public class EdificacionNoPermitidaExcepcion extends EdificioExcepcion {

    public EdificacionNoPermitidaExcepcion(String mensaje) {
        super(mensaje);
    }
}
