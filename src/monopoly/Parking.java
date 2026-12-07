
package monopoly;

import partida.*;
import java.util.StringJoiner;

public class Parking extends Accion{
    private float bote;

    public Parking(String nombre, int posicion) {
        super(nombre, posicion);
        this.bote = 0.0f;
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
        Juego.consola.imprimir("El jugador " + actual.getNombre() + " recibe " + (long) this.bote + "€.");
        this.bote = 0.0f;
    }
}
