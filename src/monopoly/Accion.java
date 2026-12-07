package monopoly;

import partida.*;

public abstract class Accion extends Casilla {

    public Accion(String nombre, int posicion) {
        super(nombre, posicion);
    }

    public abstract void accion(Jugador actual);
}
