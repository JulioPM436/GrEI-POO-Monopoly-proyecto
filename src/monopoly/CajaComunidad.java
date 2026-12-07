package monopoly;

import partida.*;

public class CajaComunidad extends Accion {
    public CajaComunidad(String nombre, int posicion) {
        super(nombre, posicion);
    }

    @Override
    public void accion(Jugador actual) {
        // Se conectará con CartaCajaComunidad en el Requisito 28
    }

    @Override
    public String infoCasilla() {
        return Valor.YELLOW + "No se puede describir la casilla " + this.getNombre() + "\n" + Valor.RESET;
    }
}