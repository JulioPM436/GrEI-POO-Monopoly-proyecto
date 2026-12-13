package cartas;

import monopoly.Juego;
import monopoly.Casilla;
import monopoly.Propiedad;
import partida.Jugador;

import static monopoly.Juego.consola;

public class Suerte extends Carta {


    //constructor

    public Suerte(int n, String t, Juego j) {
        super(n, t, j);
    }

    // completar el metodo accion

    @Override
    public void accion() {
        Juego juego = getJuego();
        Jugador j = juego.getJugadorActual();   // las cartas las saca quien tiene el turno

        switch (getNumero()) {
            case 1: {
                // Viaje de placer: avanza hasta Solar19
                juego.moverHasta(j, "Solar19", true);
                break;
            }
            case 2: {
                // Acreedores: a la cárcel sin pasar por la Salida
                j.encarcelar(juego.getTablero().getPosiciones());
                break;
            }
            case 3: {
                // Lotería: cobra 1.000.000
                j.sumarFortuna(1000000);
                j.sumarPremiosInversionesOBote(1000000);
                break;
            }
            case 4: {
                // Presidente: paga 250.000 a cada uno de los demás
                int numJugadores = juego.getJugadores().size();
                float total = 250000 * (numJugadores - 1);
                if (j.getFortuna() < total) {
                    consola.warning("El jugador " + j.getNombre() + " no puede pagar los 250.000€ a " +
                            "cada jugador. Debe hipotecar alguna propiedad o declararse en bancarrota.");
                    for (Jugador otro : juego.getJugadores())
                        if (!j.equals(otro))
                            j.sumaDeuda(250000,otro,null);
                } else {
                    j.sumarFortuna(-total);
                    juego.setSolvente(true);
                    for (Jugador otro : juego.getJugadores()) {
                        if (otro != j) {
                            otro.sumarFortuna(250000);
                        }
                    }
                    j.sumarPagoTasasEImpuestos(total);
                }
                break;
            }
            case 5: {
                // Hora punta: retrocede tres casillas (desde una Suerte nunca baja de la 1)
                int posDestino = j.getAvatar().getLugar().getPosicion() - 3;
                String destino = juego.getTablero().getCasillaPorPosicion(posDestino).getNombre();
                juego.moverHasta(j, destino, false);
                break;
            }
            case 6: {
                // Multa por el móvil: paga 150.000
                boolean pagado = juego.pagar(j,150000,null,null);
                juego.setSolvente(pagado);
                if (pagado) {
                    j.sumarPagoTasasEImpuestos(150000);
                }
                break;
            }
            case 7: {
                // Transporte más cercano: si tiene dueño, paga el doble
                Propiedad trans = (Propiedad) juego.transporteMasCercano(j.getAvatar().getLugar());
                // Al llegar ya paga el alquiler normal si tiene dueño
                juego.moverHasta(j, trans.getNombre(), true);
                // Si tiene dueño, paga otra vez lo mismo para que sea el doble
                Jugador duenho = trans.getDuenho();
                if (juego.isSolvente() && duenho != juego.getBanca() && duenho != j) {
                    boolean pagado = juego.pagar(j, 250000,duenho,trans);
                    juego.setSolvente(pagado);
                    if (pagado) {
                        duenho.sumarFortuna(250000);
                        j.sumarPagoDeAlquileres(250000);
                        duenho.sumarCobroDeAlquileres(250000);
                        consola.imprimir("Por la carta, " + j.getNombre() + " paga otros 250000€ a "
                                + duenho.getNombre() + " (el doble del alquiler).");
                    }
                }
                break;
            }
            default: {
                consola.error("Carta de Suerte desconocida: " + getNumero());
                break;
            }
        }
    }



}