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
    public String getTipo() {
        return "CajaComunidad";
    }

    /**
     * Aplica la acción de la casilla al jugador que ha caído en ella: pagar el
     * alquiler si es una propiedad de otro jugador, pagar el impuesto al bote del
     * Parking, cobrar el bote, ir a la Cárcel...
     *
     * @param actual  Jugador cuyo avatar ha caído en la casilla.
     * @param banca   La banca, para ciertas comprobaciones.
     * @param tirada  Valor de la tirada, para calcular el alquiler de los servicios.
     * @param parking Casilla del Parking, donde se deposita lo que se paga en
     *                impuestos.
     * @return {@code true} si el jugador es solvente (ha podido pagar sus deudas);
     *         {@code false} si no.
     */
    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Parking parking) {
        return true; //FIXME: Esto no está implementado o algo?????????
    }

    @Override
    public String infoCasilla() {
        return Valor.YELLOW + "No se puede describir la casilla " + this.getNombre() + "\n" + Valor.RESET;
    }
}