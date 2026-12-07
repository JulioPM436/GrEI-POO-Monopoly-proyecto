package monopoly;
import partida.*;
import static monopoly.Juego.consola;


public class Transporte extends Propiedad {
    public Transporte(String nombre, int posicion, float valor, Jugador banca) {
        super(nombre, posicion, valor, banca);
    }

    @Override
    public float valor() {
        return this.getValorBase();
    }

    @Override
    public boolean alquiler() {
        Jugador actual = this.getAvatares().get(this.getAvatares().size() - 1).getJugador();
        if (getDuenho().equals("Banca") || perteneceAJugador((actual))) {
            return true;
        }

        int alquiler = 250000;
        if (actual.getFortuna() < alquiler) {
            System.out.println(Valor.YELLOW + actual.getNombre() + " no puede pagar " + (long) alquiler +
                    "€. Debe hipotecar alguna propiedad o declararse en bancarrota." + Valor.RESET);
            return false;
        }
        actual.sumarFortuna(-alquiler);
        actual.sumarGastos(alquiler);
        getDuenho().sumarFortuna(alquiler);
        actual.sumarPagoDeAlquileres(alquiler);
        this.sumarDineroGenerado(alquiler);
        getDuenho().sumarCobroDeAlquileres(alquiler);
        System.out.println("Se han pagado " + (long) alquiler + "€ de alquiler a " + getDuenho().getNombre() + ".");
        return true;

    }
}