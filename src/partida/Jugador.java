package partida;

import java.util.ArrayList;
import java.util.Iterator;

import monopoly.*;

import static monopoly.Juego.consola;

/**
 * Jugador de la partida, con su avatar, su dinero y sus propiedades.
 * La banca también es un objeto de esta clase, creado con el constructor sin
 * parámetros.
 */
public class Jugador {

    //Atributos:
    private String nombre; //Nombre del jugador
    private Avatar avatar; //Avatar que tiene en la partida.
    private float fortuna; //Dinero que posee.
    private float gastos; //Gastos realizados a lo largo del juego.
    private boolean enCarcel; //Será true si el jugador está en la carcel
    private int tiradasCarcel; //Cuando está en la carcel, contará las tiradas sin éxito que ha hecho allí para intentar salir (se usa para limitar el numero de intentos).
    private int vueltas; //Cuenta las vueltas dadas al tablero.
    private ArrayList<Propiedad> propiedades; //Propiedades que posee el jugador.
    // Si en algún momento no puede pagar, se guarda la deuda y a quién la debe.
    private float deuda = 0;
    private ArrayList<Jugador> acreedores;
    // Si es null, es que la deuda no ocurre por un alquiler de casilla.
    private Propiedad casillaDeuda;
    // Se guarda una referencia a la casilla de párking para pagar deudas relacionadas con impuestos.
    private Parking parkingDeuda;


    //ESTADÍSITCAS (Atributos también):
    private float dineroInvertido = 0.0f;
    private float pagoTasasEImpuestos = 0.0f;
    private float pagoDeAlquileres = 0.0f;
    private float cobroDeAlquileres = 0.0f;
    private float pasarPorCasillaDeSalida = 0.0f;
    private float premiosInversionesOBote = 0.0f;
    private int vecesEnLaCarcel = 0;

    // Métodos para sumar a las estadísticas
    public void sumarDineroInvertido(float cantidad) {
        this.dineroInvertido += cantidad;
    }

    public void sumarPagoTasasEImpuestos(float cantidad) {
        this.pagoTasasEImpuestos += cantidad;
    }

    public void sumarPagoDeAlquileres(float cantidad) {
        this.pagoDeAlquileres += cantidad;
    }

    public void sumarCobroDeAlquileres(float cantidad) {
        this.cobroDeAlquileres += cantidad;
    }

    public void sumarPasarPorCasillaDeSalida(float cantidad) {
        this.pasarPorCasillaDeSalida += cantidad;
    }

    public void sumarPremiosInversionesOBote(float cantidad) {
        this.premiosInversionesOBote += cantidad;
    }

    public void incrementarVecesEnLaCarcel() {
        this.vecesEnLaCarcel++;
    }
    public void incrementarVueltas() {
        this.vueltas++;
    }
    /**
     * Crea la banca. No tiene avatar, empieza con {@code Valor.FORTUNA_BANCA} de
     * fortuna y con la lista de propiedades vacía.
     */
    public Jugador() {
        this.nombre = "Banca";
        this.fortuna = Valor.FORTUNA_BANCA;
        this.propiedades = new ArrayList<>();
    }

    /**
     * Crea un jugador con {@code Valor.FORTUNA_INICIAL} de fortuna, sin propiedades
     * y con un avatar nuevo del tipo indicado, colocado en la casilla de inicio.
     * No comprueba si ya existe otro jugador con ese nombre: hay que hacerlo antes
     * de crearlo.
     *
     * @param nombre     Nombre del jugador.
     * @param tipoAvatar Tipo de avatar: coche, esfinge, sombrero o pelota.
     * @param inicio     Casilla en la que empieza (la Salida).
     * @param avCreados  Avatares ya creados, para que el nuevo no repita
     *                   identificador.
     */
    public Jugador(String nombre, String tipoAvatar, Casilla inicio, ArrayList<Avatar> avCreados, Parking parking) {
        this.nombre = nombre;
        this.avatar = new Avatar(tipoAvatar,this,inicio,avCreados);
        this.fortuna = Valor.FORTUNA_INICIAL;
        this.parkingDeuda = parking;
        this.propiedades = new ArrayList<>();
        this.acreedores = new ArrayList<>();
        this.casillaDeuda = null;
    }

    // Solo puede haber una deuda con alguien a la vez. O la paga en su turno, o se declara en bancarrota.
    public void sumaDeuda(float deuda, Jugador acreedor, Propiedad casillaDeuda) {
        this.deuda += deuda;
        this.acreedores.add(acreedor);
        this.casillaDeuda = casillaDeuda;
    }
    // Si tiene dinero para pagar, se le saldan las cuentas y sigue en la partida.
    public void pagaDeuda() {
        if (this.fortuna < this.deuda)
            return;
        this.fortuna -= this.deuda;

        // Se le paga a los acreedores. Si hay que pagar a más de uno, toca de forma equitativa. Normalmente hay un solo
        //      acreedor.
        float pagar = this.deuda / this.acreedores.size();

        if (this.casillaDeuda != null) {
            this.casillaDeuda.sumarDineroGenerado(pagar);
            this.casillaDeuda = null;
        }

        Iterator<Jugador> it = this.acreedores.iterator();

        while (it.hasNext()) {
            Jugador acreedor = it.next();
            if (acreedor == null) {
                this.parkingDeuda.sumarBote(pagar);
                this.pagoTasasEImpuestos += pagar;
            }
            else {
                acreedor.sumarFortuna(pagar);
                acreedor.cobroDeAlquileres += pagar;
                this.pagoDeAlquileres += pagar;
            }
            it.remove();
        }

        // Se pone acreedor a null para no mantener ahí una referencia a otro jugador, pero eso significa que el acreedor
        //      es el bote del párking. Aún así, sólo se mira si el número de la deuda es mayor a cero.
        this.deuda = 0;
        consola.imprimir("El jugador " + this.nombre + " ha pagado sus deudas, puede continuar la partida.");
    }
    // Si la deuda es mayor a cero y hay un acreedor real, el jugador debe dinero.
    public boolean esDeudor() {
        return this.deuda > 0;
    }
    public ArrayList<Jugador> getAcreedores() {
        return this.acreedores;
    }

    /**
     * Añade una casilla a las propiedades del jugador.
     *
     * @param casilla Casilla que se añade.
     */
    public void anhadirPropiedad(Propiedad casilla) {
        if (casilla == null) {
            return;
        }
        if (!this.propiedades.contains(casilla)) {
            this.propiedades.add(casilla);
        }
    }

    /**
     * Quita una casilla de las propiedades del jugador.
     *
     * @param casilla Casilla que se quita.
     */
    public void eliminarPropiedad(Propiedad casilla) {
        if (casilla == null) {
            return;
        }
        this.propiedades.remove(casilla);
    }

    /**
     * Suma una cantidad a la fortuna del jugador. Para quitarle dinero, se pasa una
     * cantidad negativa.
     *
     * @param valor Cantidad que se suma (negativa para restar).
     */
    public void sumarFortuna(float valor){
        this.fortuna += valor;
        if (this.deuda > 0 && this.fortuna >= this.deuda)
            this.pagaDeuda();
    }

    /**
     * Suma una cantidad a los gastos del jugador, como el precio de una casilla que
     * compra o un impuesto que paga. Solo lleva la cuenta: el dinero se le quita
     * aparte, con {@code sumarFortuna}.
     *
     * @param valor Cantidad que se añade a los gastos.
     */
    public void sumarGastos(float valor) {
        if (valor > 0) {
            this.gastos += valor;
        }
    }

    /**
     * Envía al jugador a la Cárcel: coloca su avatar en la casilla de la Cárcel y
     * lo marca como encarcelado. Va directamente, sin pasar por la Salida, así que
     * no cobra.
     *
     * @param pos Casillas del tablero, en una lista por cada lado, para encontrar
     *            la de la Cárcel.
     */
    public void encarcelar(ArrayList<ArrayList<Casilla>> pos) {
        if (this.avatar != null) {
            this.avatar.getLugar().eliminarAvatar(this.avatar);
        }
        Casilla carcel = pos.get(1).get(0);
        if (this.avatar != null) {
            this.avatar.setLugar(carcel);
            carcel.anhadirAvatar(this.avatar);
        }
        this.enCarcel = true;
        this.tiradasCarcel = 0;
        this.vecesEnLaCarcel++;
    }

    // Getters y setters:
    public String getNombre() {
        return nombre;
    }

    public Avatar getAvatar() {
        return avatar;
    }

    public float getFortuna() {
        return fortuna;
    }

    public boolean isEnCarcel() {
        return enCarcel;
    }

    public void setEnCarcel(boolean enCarcel) {
        this.enCarcel = enCarcel;
    }

    public void sumaTiradasCarcel() {
        this.tiradasCarcel = this.tiradasCarcel + 1;
    }

    public int getTiradasCarcel() {
        return tiradasCarcel;
    }

    public int getVueltas(){
        return vueltas;
    }

    public void setTiradasCarcel(int tiradasCarcel) {
        this.tiradasCarcel = tiradasCarcel;
    }

    public ArrayList<Propiedad> getPropiedades() {
        return propiedades;
    }

    public String obtenerEstadisticas() {
        return "{\n" +
                "  dineroInvertido: " + (long) this.dineroInvertido + ",\n" +
                "  pagoTasasEImpuestos: " + (long) this.pagoTasasEImpuestos + ",\n" +
                "  pagoDeAlquileres: " + (long) this.pagoDeAlquileres + ",\n" +
                "  cobroDeAlquileres: " + (long) this.cobroDeAlquileres + ",\n" +
                "  pasarPorCasillaDeSalida: " + (long) this.pasarPorCasillaDeSalida + ",\n" +
                "  premiosInversionesOBote: " + (long) this.premiosInversionesOBote + ",\n" +
                "  vecesEnLaCarcel: " + this.vecesEnLaCarcel + "\n" +
                "}";
    }

    public float getFortunaTotal() {
        float fortuna_total = 0;
        fortuna_total += this.fortuna;
        for (Propiedad c : this.getPropiedades()) {
            if (c != null) {
                if (c.getTipo().equalsIgnoreCase("Solar")) {
                    Solar c1 = (Solar) c;
                    fortuna_total += c1.getValorEdificios();
                    fortuna_total += c1.getValor();
                } else {
                    fortuna_total += c.getValor();
                }
            }
        }
        return fortuna_total;
    }
}
