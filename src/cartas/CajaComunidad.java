package cartas;

import monopoly.Juego;
import partida.Jugador;

import static monopoly.Juego.consola;

public class CajaComunidad extends Carta{

    //constructor

    public CajaComunidad(int n, String t, Juego j) {
        super(n, t, j);
    }

    @Override
    public void accion(){
        Juego juego = getJuego();
        Jugador j = juego.getJugadorActual();   // las cartas las saca quien tiene el turno

        switch (getNumero()) {
            case 1: {
                // Balneario: paga 500.000
                boolean pagado = juego.pagar(j,500000,null,null);
                juego.setSolvente(pagado);
                if (pagado) {
                    j.sumarPagoTasasEImpuestos(500000);
                }
                break;
            }
            case 2: {
                // Fraude: a la cárcel sin pasar por la Salida
                j.encarcelar(juego.getTablero().getPosiciones());
                break;
            }
            case 3: {
                // Ve a la Salida y cobra 2.000.000 (lo cobra moverHasta al llegar)
                juego.moverHasta(j, "Salida", true);
                break;
            }
            case 4: {
                // Devolución de Hacienda: cobra 500.000
                j.sumarFortuna(500000);
                j.sumarPremiosInversionesOBote(500000);
                break;
            }
            case 5: {
                // Antigüedades: retrocede hasta Solar1, sin cobrar la Salida
                juego.moverHasta(j, "Solar1", false);
                break;
            }
            case 6: {
                // San Fermín: avanza hasta Solar20
                juego.moverHasta(j, "Solar20", true);
                break;
            }
            default: {
                consola.error("Carta de Caja de CajaComunidad desconocida: " + getNumero());
                break;
            }
        }
    }
}
