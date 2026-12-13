package monopoly;

import partida.*;
import static monopoly.Juego.consola;

public class Servicio extends Propiedad {
    private int tirada;

    public Servicio(String nombre, int posicion, float valor, Jugador banca) {
        super(nombre, posicion, valor, banca, Valor.FACTOR_SERVICIO);
        this.tirada = 0;
    }
    public void setTirada(int tirada) {
        this.tirada = tirada;
    }

    @Override
    public float valor() {
        return this.getValor();
    }
    @Override
    public String getTipo() {
        return "Servicios";
    }
    /**
     * Devuelve la descripción de la casilla para el comando {@code describir}, con
     * un formato distinto según su tipo.
     *
     * @return Texto con la información de la casilla.
     */
    @Override
    public String infoCasilla() {
        return "{\n" + "  nombre: " + this.getNombre() + "\n" + "  tipo: " + this.getTipo() + "\n" +
                "  propietario: " + this.getDuenho().getNombre() + "\n" +
                "  valor: " + this.getValor() + "\n" + "  factor de servicio: " + Valor.FACTOR_SERVICIO + "\n}";
    }
    @Override
    public boolean alquiler() {
        Jugador actual = this.getAvatares().get(this.getAvatares().size() - 1).getJugador();
        if ("Banca".equals(getDuenho().getNombre()) || perteneceAJugador((actual))) {
            return true;
        }
        int alquiler = 4 * tirada * 50000;

        if (actual.getFortuna() < alquiler) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) alquiler +
                    "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");
            return false;
        }
        actual.sumarFortuna(-alquiler);
        this.sumarDineroGenerado(alquiler);
        actual.sumarPagoDeAlquileres(alquiler);
        getDuenho().sumarCobroDeAlquileres(alquiler);
        actual.sumarGastos(alquiler);
        getDuenho().sumarFortuna(alquiler);
        consola.imprimir("Se han pagado " + (long) alquiler + "€ de alquiler a " + actual.getNombre() + ".");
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
        if (this.getDuenho() == banca || this.getDuenho() == actual) {
            return true;
        }
        float alquiler = 4 * tirada * Valor.FACTOR_SERVICIO;
        if (actual.getFortuna() < alquiler) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) alquiler +
                    "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");
            actual.sumaDeuda(alquiler,this.getDuenho(),this);
            return false;
        }
        actual.sumarFortuna(-alquiler);
        this.sumarDineroGenerado(alquiler);
        actual.sumarPagoDeAlquileres(alquiler);
        this.getDuenho().sumarCobroDeAlquileres(alquiler);
        actual.sumarGastos(alquiler);
        this.getDuenho().sumarFortuna(alquiler);
        consola.imprimir("Se han pagado " + (long) alquiler + "€ de alquiler a " + this.getDuenho().getNombre() + ".");
        return true;
    }
}
