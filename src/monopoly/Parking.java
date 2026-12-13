
package monopoly;

import partida.*;
import java.util.StringJoiner;

import static monopoly.Juego.consola;

public class Parking extends Accion{
    private float bote;

    public Parking(String nombre, int posicion) {
        super(nombre, posicion);
        this.bote = 0.0f;
    }

    @Override
    public String getTipo() {
        return "especial";
    }

    public float getBote() {
        return bote;
    }

    public void sumarBote(float cantidad) {
        this.bote += cantidad;
    }

    @Override
    public void accion(Jugador actual) {
        actual.sumarFortuna(this.bote);
        actual.sumarPremiosInversionesOBote(this.bote);
        consola.imprimir("El jugador " + actual.getNombre() + " recibe " + (long) this.bote + "€.");
        this.bote = 0.0f;
    }

    @Override
    public String infoCasilla() {
        StringBuilder info = new StringBuilder(("{\n"+"  bote: " + this.getBote() + "\n" + "  jugadores: "));
        StringJoiner nombres = new StringJoiner(",","[","]"); nombres.setEmptyValue("-");
        for (Avatar av : this.getAvatares()) {
            nombres.add(av.getJugador().getNombre());
        }
        info.append(nombres).append("\n").append("}");
        return info.toString();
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
        actual.sumarFortuna(bote);
        actual.sumarPremiosInversionesOBote(bote);
        consola.imprimir("El jugador " + actual.getNombre() + " recibe " + (long) bote + "€.");
        parking.bote = 0;
        return true;
    }
}
