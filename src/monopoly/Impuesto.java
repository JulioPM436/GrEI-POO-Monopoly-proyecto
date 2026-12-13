package monopoly;

import partida.*;

import static monopoly.Juego.consola;

public class Impuesto extends Casilla {
    private float impuesto;

    public Impuesto(String nombre, int posicion, float impuesto) {
        super(nombre, posicion);
        this.impuesto = impuesto;
    }

    @Override
    public String getTipo() {
        return "Impuesto";
    }

    public float getImpuesto() {
        return impuesto;
    }
    public boolean pagarImpuesto(Jugador actual, Parking parking) {
        if (actual.getFortuna() < impuesto) {
            consola.imprimir("");
            consola.warning(actual.getNombre() + " no puede pagar el impuesto. " +
                    "Debe hipotecar alguna propiedad o declararse en bancarrota.");
            return false;
        }
        actual.sumarFortuna(-impuesto);
        actual.sumarPagoTasasEImpuestos(impuesto);
        actual.sumarGastos(impuesto);
        parking.sumarBote(impuesto);
        this.sumarDineroGenerado(impuesto);
        consola.imprimir("El jugador paga " + (long) impuesto + "€ que se depositan en el Parking.");
        return true;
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
        if (actual.getFortuna() < impuesto) {
            consola.imprimir("");
            consola.warning(actual.getNombre() + " no puede pagar el impuesto. " +
                    "Debe hipotecar alguna propiedad o declararse en bancarrota.");
            actual.sumaDeuda(impuesto,null,null);
            return false;
        }
        actual.sumarFortuna(-impuesto);
        actual.sumarPagoTasasEImpuestos(impuesto);
        actual.sumarGastos(impuesto);
        parking.sumarBote(impuesto);
        this.sumarDineroGenerado(impuesto);
        consola.imprimir("El jugador paga " + (long) impuesto + "€ que se depositan en el Parking.");
        return true;
    }

    @Override
    public String infoCasilla() {
        return "{\n" + "  tipo: " + this.getTipo() + "\n" + "  a pagar: " + Valor.IMPUESTOS + "\n" + "}";
    }

}
