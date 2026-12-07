package monopoly;

import partida.*;

public class Impuesto extends Casilla {
    private float impuesto;

    public Impuesto(String nombre, int posicion, float impuesto) {
        super(nombre, posicion);
        this.impuesto = impuesto;
    }

    public float getImpuesto() {
        return impuesto;
    }
    public boolean pagarImpuesto(Jugador actual, Parking parking) {
        if (actual.getFortuna() < impuesto) {
            System.out.println();
            System.out.println(Valor.YELLOW + actual.getNombre() + " no puede pagar el impuesto. " +
                    "Debe hipotecar alguna propiedad o declararse en bancarrota." + Valor.RESET);
            return false;
        }
        actual.sumarFortuna(-impuesto);
        actual.sumarPagoTasasEImpuestos(impuesto);
        actual.sumarGastos(impuesto);
        parking.sumarValor(impuesto);
        this.sumarDineroGenerado(impuesto);
        System.out.println("El jugador paga " + (long) impuesto + "€ que se depositan en el Parking.");
        return true;
    }

}
