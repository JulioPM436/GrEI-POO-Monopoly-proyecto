package monopoly;

import partida.Jugador;
import excepciones.*;
import static monopoly.Juego.consola;

public abstract class Propiedad extends Casilla{
    private Jugador duenho; //Dueño de la casilla (por defecto sería la banca).
    private float valor; //Valor de esa casilla (será valor de compra.
    private float impuesto;

    public Propiedad(String nombre, int posicion, float valor, Jugador duenho, float impuesto) {
        super(nombre, posicion);
        this.valor = valor;
        this.duenho = duenho;
        this.impuesto = impuesto;
    }
    public boolean perteneceAJugador(Jugador jugador) {
        return this.duenho != null && this.duenho.equals(jugador);
    }

    /**
     * Vende la casilla al jugador que la solicita: le cobra su valor, la casilla
     * pasa a ser suya y se añade a sus propiedades. La casilla tiene que pertenecer
     * todavía a la banca.
     *
     * @param solicitante Jugador que compra la casilla.
     * @param banca       La banca, dueña de las casillas que aún no se han comprado.
     */
    public void comprarCasilla (Jugador solicitante, Jugador banca) throws MonopolyExcepcion {
        if (this.getDuenho() != banca) {
            throw new PropiedadNoDisponibleExcepcion("No puedes comprar esta casilla porque es de otro jugador");
        } else if (solicitante.getFortuna()<this.getValor()){
            throw new DineroInsuficienteExcepcion("No puedes comprar esta casilla porque no tienes saldo suficiente. |SALDO ACTUAL:"
                    + solicitante.getFortuna());
        }
        solicitante.sumarFortuna(-this.valor);
        solicitante.sumarGastos(this.valor);
        solicitante.sumarDineroInvertido(this.valor);
        banca.sumarFortuna(this.valor);

        this.duenho = solicitante;
        solicitante.anhadirPropiedad(this);

        consola.imprimir("El jugador " + solicitante.getNombre() + " compra la casilla " + this.getNombre() +
                " por " + this.valor + "€.");
    }

    public abstract boolean alquiler();
    public abstract float valor();

    public Jugador getDuenho() { return duenho; }
    public void setDuenho(Jugador duenho) { this.duenho = duenho; }
    public float getValor() { return valor; }


    public float getImpuesto() {
        return impuesto;
    }
    public void setImpuesto(float impuesto) {
        this.impuesto = impuesto;
    }
    /**
     * Devuelve la información de la casilla para el comando {@code listar enventa}:
     * su nombre, su tipo y su valor.
     *
     * @return Texto con la información de la casilla en venta.
     */
    public String casEnVenta () {
        String info = "{\n";
        info += "  nombre: " + this.getNombre() + ",\n";
        info += "  tipo: " + this.getTipo() + ",\n";
        info += "  valor: " + (long) this.valor + "\n";
        info += "}";
        return info;
    }


    public abstract boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Parking parking);
}



