package excepciones;

// Errores en lo que escribe el usuario: comandos mal escritos o cosas que no existen.
public abstract class ComandoExcepcion extends MonopolyExcepcion {

    public ComandoExcepcion(String mensaje) {
        super(mensaje);
    }
}
