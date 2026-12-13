package monopoly;

import partida.Avatar;
import partida.Jugador;

import java.util.StringJoiner;

public class Especial extends Casilla {
    public Especial(String nombre, int posicion){
        super(nombre,posicion);
    }

    @Override
    public String infoCasilla() {
        if (this.getNombre().equalsIgnoreCase("Salida")) {
            StringBuilder info = new StringBuilder("{\n"+"  cobro: " + Valor.SUMA_VUELTA + "\n" + "  jugadores: ");
            StringJoiner nombres = new StringJoiner(",","[","]"); nombres.setEmptyValue("-");
            for (Avatar av : this.getAvatares()) {
                nombres.add(av.getJugador().getNombre());
            }
            info.append(nombres).append("\n").append("}\n");
            return info.toString();
        }
        if (this.getNombre().equalsIgnoreCase("Carcel")) {
            StringBuilder info = new StringBuilder("{\n" + "  salir: " + Valor.CARCEL_SALIR + "\n" + "  jugadores: ");
            StringJoiner nombres = new StringJoiner(",","[","]"); nombres.setEmptyValue("-");
            for (Avatar av : this.getAvatares()) {
                Jugador j = av.getJugador();
                nombres.add("[" + j.getNombre() + "," + j.getTiradasCarcel() + "]");
            }
            info.append(nombres).append("\n").append("}\n");
            return info.toString();
        }
        if (this.getNombre().equalsIgnoreCase("IrCarcel")) {
            return Valor.YELLOW + "No se puede describir la casilla " + this.getNombre() + "\n" + Valor.RESET;
        }
        return Valor.YELLOW + "No se puede describir la casilla " + this.getNombre() + "\n" + Valor.RESET;
    }

    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Parking parking) {
        return true;
    }

    @Override
    public String getTipo() {
        return "especial";
    }
}
