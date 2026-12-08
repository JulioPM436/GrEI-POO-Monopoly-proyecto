package excepciones;

// Errores al proponer o aceptar tratos. No es abstracta porque, de momento, no tiene hijas y se lanza directamente.
public class TratoExcepcion extends MonopolyExcepcion {

    public TratoExcepcion(String mensaje) {
        super(mensaje);
    }
}
