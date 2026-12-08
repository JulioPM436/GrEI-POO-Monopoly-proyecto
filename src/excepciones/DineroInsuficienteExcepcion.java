package excepciones;

// El jugador no tiene dinero para pagar, comprar, edificar, deshipotecar o salir de la cárcel.
public class DineroInsuficienteExcepcion extends JugadorExcepcion {

    public DineroInsuficienteExcepcion(String mensaje) {
        super(mensaje);
    }
}
