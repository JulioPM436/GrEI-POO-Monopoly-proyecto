package monopoly;

import partida.*;
import static monopoly.Juego.consola;

public class Servicio extends Propiedad {
    private int tirada;

    public Servicio(String nombre, int posicion, float valor, Jugador banca) {
        super(nombre, posicion, valor, banca);
        this.tirada = 0;
    }
    public void setTirada(int tirada) {
        this.tirada = tirada;
    }

    @Override
    public float valor() {
        return this.getValorBase();
    }
    @Override
    public boolean alquiler() {
        Jugador actual = this.getAvatares().get(this.getAvatares().size() - 1).getJugador();
        if ("Banca".equals(getDuenho().getNombre()) || perteneceAJugador((actual))) {
            return true;
        }
        int alquiler = 4 * tirada * 50000;

        if (actual.getFortuna() < alquiler) {
            System.out.println(Valor.YELLOW + actual.getNombre() + " no puede pagar " + (long) alquiler +
                    "€. Debe hipotecar alguna propiedad o declararse en bancarrota." + Valor.RESET);
            return false;
        }
        actual.sumarFortuna(-alquiler);
        this.sumarDineroGenerado(alquiler);
        actual.sumarPagoDeAlquileres(alquiler);
        getDuenho().sumarCobroDeAlquileres(alquiler);
        actual.sumarGastos(alquiler);
        getDuenho().sumarFortuna(alquiler);
        System.out.println("Se han pagado " + (long) alquiler + "€ de alquiler a " + actual.getNombre() + ".");
        return true;
    }
}
