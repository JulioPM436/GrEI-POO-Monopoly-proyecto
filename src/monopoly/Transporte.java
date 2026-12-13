package monopoly;
import partida.*;
import static monopoly.Juego.consola;

public class Transporte extends Propiedad {
    public Transporte(String nombre, int posicion, float valor, Jugador banca) {
        super(nombre, posicion, valor, banca, Valor.TRANSPORTE_ALQUILER);
    }

    @Override
    public float valor() {
        return this.getValor();
    }

    @Override
    public boolean alquiler() {
        Jugador actual = this.getAvatares().get(this.getAvatares().size() - 1).getJugador();
        if (getDuenho().getNombre().equals("Banca") || perteneceAJugador((actual))) {
            return true;
        }

        int alquiler = 250000;
        if (actual.getFortuna() < alquiler) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) alquiler +
                    "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");
            return false;
        }
        actual.sumarFortuna(-alquiler);
        actual.sumarGastos(alquiler);
        getDuenho().sumarFortuna(alquiler);
        actual.sumarPagoDeAlquileres(alquiler);
        this.sumarDineroGenerado(alquiler);
        getDuenho().sumarCobroDeAlquileres(alquiler);
        consola.imprimir("Se han pagado " + (long) alquiler + "€ de alquiler a " + getDuenho().getNombre() + ".");
        return true;

    }

    @Override
    public String getTipo() {
        return "Transporte";
    }

    /**
     * Devuelve la descripción de la casilla para el comando {@code describir}, con
     * un formato distinto según su tipo.
     *
     * @return Texto con la información de la casilla.
     */
    @Override
    public String infoCasilla() {
        StringBuilder info = new StringBuilder("{\n" + "  nombre: " + this.getNombre() + "\n" + "  tipo: " + this.getTipo() + "\n");
        if (this.getDuenho() != null) {
            info.append("  propietario: ").append(this.getDuenho().getNombre()).append("\n").append("  valor: ").append(this.getValor()).
                    append("€\n");
        }
        info.append("  alquiler: ").append(Valor.TRANSPORTE_ALQUILER).append("\n");
        info.append("}\n");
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
        if (this.getDuenho() == banca || this.getDuenho() == actual) {
            return true;
        }
        float alquiler = Valor.TRANSPORTE_ALQUILER;
        if (actual.getFortuna() < alquiler) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) alquiler +
                    "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");
            actual.sumaDeuda(alquiler,this.getDuenho(),this);
            return false;
        }
        actual.sumarFortuna(-alquiler);
        actual.sumarGastos(alquiler);
        this.getDuenho().sumarFortuna(alquiler);
        actual.sumarPagoDeAlquileres(alquiler);
        this.sumarDineroGenerado(alquiler);
        this.getDuenho().sumarCobroDeAlquileres(alquiler);
        consola.imprimir("Se han pagado " + (long) alquiler + "€ de alquiler a " + this.getDuenho().getNombre() + ".");
        return true;
    }
}