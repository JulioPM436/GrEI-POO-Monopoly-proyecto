package excepciones;

public abstract class MonopolyExcepcion extends Exception{
    public MonopolyExcepcion(String mensaje) {
        super(mensaje);
    }
}
