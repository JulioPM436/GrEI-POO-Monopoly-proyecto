package excepciones;

// Comando desconocido o mal escrito, número no válido, tipo de avatar o de edificio que no existe.
public class ComandoInvalidoExcepcion extends ComandoExcepcion {

    public ComandoInvalidoExcepcion(String mensaje) {
        super(mensaje);
    }
}
