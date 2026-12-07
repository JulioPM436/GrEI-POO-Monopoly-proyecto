package monopoly;

import partida.*;
import java.util.ArrayList;
import static monopoly.Juego.consola;

/**
 * Grupo de solares del mismo color.
 * Guarda sus casillas y su color, y permite saber si un jugador posee el grupo
 * completo, que es el requisito para edificar en él.
 */
public class Grupo {

    //Atributos:
    private ArrayList<Propiedad> miembros; //Casillas miembros del grupo.
    private String colorGrupo; //Color del grupo
    private int numCasillas; //Número de casillas del grupo.ç

    /**
     * Crea un grupo vacío, sin casillas ni color.
     */
    public Grupo() {
        this.miembros = new ArrayList<>();
        this.colorGrupo = "";
        this.numCasillas = 0;
    }

    /**
     * Crea un grupo de dos casillas y enlaza cada una con el grupo.
     *
     * @param cas1       Primera casilla del grupo.
     * @param cas2       Segunda casilla del grupo.
     * @param colorGrupo Color del grupo.
     */
    public Grupo(Propiedad cas1, Propiedad cas2, String colorGrupo) {
        this.miembros = new ArrayList<>();
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        this.colorGrupo = colorGrupo;
        this.numCasillas = 2;
        cas1.setGrupo(this);
        cas2.setGrupo(this);
    }

    /**
     * Crea un grupo de tres casillas y enlaza cada una con el grupo.
     *
     * @param cas1       Primera casilla del grupo.
     * @param cas2       Segunda casilla del grupo.
     * @param cas3       Tercera casilla del grupo.
     * @param colorGrupo Color del grupo.
     */
    public Grupo(Propiedad cas1, Propiedad cas2, Propiedad cas3, String colorGrupo) {
        this.miembros = new ArrayList<>();
        this.miembros.add(cas1);
        this.miembros.add(cas2);
        this.miembros.add(cas3);
        this.colorGrupo = colorGrupo;
        this.numCasillas = 3;

        cas1.setGrupo(this);
        cas2.setGrupo(this);
        cas3.setGrupo(this);
    }

    /**
     * Añade una casilla al grupo y aumenta en uno su número de casillas.
     *
     * @param miembro Casilla que se añade al grupo.
     */
    public void anhadirCasilla(Propiedad miembro) {
        if (this.miembros == null) {
            this.miembros = new ArrayList<>();
        }
        this.miembros.add(miembro);
        this.numCasillas += 1;
    }

    /**
     * Comprueba si un jugador es dueño de todas las casillas del grupo, que es el
     * requisito para poder edificar en ellas.
     *
     * @param jugador Jugador que se quiere comprobar.
     * @return {@code true} si es dueño de todas las casillas del grupo;
     *         {@code false} en otro caso.
     */
    public boolean esDuenhoGrupo(Jugador jugador) {
        for (Propiedad p : miembros) {
            if (!p.perteneceAJugador(jugador)) {
                return false;
            }
        }
        return !miembros.isEmpty();
    }

    /**
     * Obtiene el nombre (string) de un grupo.
     *
     * @return        La string con el nombre del grupo, o NULL si no lo encuentra.
     */
    public String getNombreGrupo() {
        // Según el código de color, devuelve su string.
        switch(this.colorGrupo){
            case Valor.BLACK:
                return Valor.colores[0];
            case Valor.RED:
                return Valor.colores[1];
            case Valor.GREEN:
                return Valor.colores[2];
            case Valor.YELLOW:
                return Valor.colores[3];
            case Valor.BLUE:
                return Valor.colores[4];
            case Valor.PURPLE:
                return Valor.colores[5];
            case Valor.CYAN:
                return Valor.colores[6];
            case Valor.WHITE:
                return Valor.colores[7];
            default:
                return "Sin color";
        }
    }

    // Getters y setters.
    public String getColorGrupo() {
        return colorGrupo;
    }

    public void setColorGrupo(String colorGrupo) {
        this.colorGrupo = colorGrupo;
    }

    public ArrayList<Propiedad> getMiembros() {
        return miembros;
    }

    public int getNumCasillas() {
        return numCasillas;
    }

    public float getRentabilidadGrupo() {
        float total = 0.0f;
        for (Propiedad c : this.miembros) {
            if (c != null) {
                total += c.getDineroGenerado();
            }
        }
        return total;
    }
}