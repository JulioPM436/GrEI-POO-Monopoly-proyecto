package monopoly;

import partida.*;
import java.util.ArrayList;

/**
 * Casilla del tablero del Monopoly.
 * Guarda su nombre, posición, avatares que hay en ella y estadísticas de visita.
 */
public abstract class Casilla {
    private String nombre; //Nombre de la casilla
    private int posicion; //Posición que ocupa la casilla en el tablero (entero entre 1 y 40).

    private ArrayList<Avatar> avatares = new ArrayList<>(); //Avatares que están situados en la casilla
    private float dineroGenerado = 0.0f;
    private int vecesVisitada = 0;

    public Casilla(String nombre, int posicion) {
        this.nombre = nombre;
        this.posicion = posicion;
    }

///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
///////////////////////////////////////////////////// MÉTODOS //////////////////////////////////////////////////////////

    /**
     * Devuelve la descripción de la casilla para el comando {@code describir}, con
     * un formato distinto según su tipo.
     *
     * @return Texto con la información de la casilla.
     */
    public abstract String infoCasilla();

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
    public abstract boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Parking parking);

    /**
     * Devuelve una cadena con el tipo de casilla, según su clase.
     *
     * @return Texto con la información de la casilla.
     */
    public abstract String getTipo();

    public boolean estaAvatar(Avatar avatar) {
        return this.avatares.contains(avatar);
    }

    public int frecuenciaVisita() {
        return this.vecesVisitada;
    }

    /**
     * Devuelve la representación de la casilla como texto.
     *
     * @return Texto que representa la casilla.
     */
    @Override
    public String toString() {
        StringBuilder res = new StringBuilder(this.nombre);
        if (this.avatares != null && !this.avatares.isEmpty()) {
            res.append(" &");
            for (Avatar a : this.avatares) {
                res.append(a.getId());
            }
        }
        return res.toString();
    }

    // ===== Getters y setters =====

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getPosicion() {
        return posicion;
    }

    public void setPosicion(int posicion) {
        this.posicion = posicion;
    }

    public ArrayList<Avatar> getAvatares() {
        return avatares;
    }

    public void setAvatares(ArrayList<Avatar> avatares) {
        this.avatares = avatares;
    }

    public void anhadirAvatar(Avatar av) {
        avatares.add(av);
    }

    public void eliminarAvatar(Avatar av) {
        avatares.remove(av);
    }

    public void sumarDineroGenerado(float cantidad) {
        this.dineroGenerado += cantidad;
    }

    public float getDineroGenerado() {
        return this.dineroGenerado;
    }

    public void incrementarVecesVisitada() {
        this.vecesVisitada++;
    }

    public int getVecesVisitada() {
        return this.vecesVisitada;
    }

}