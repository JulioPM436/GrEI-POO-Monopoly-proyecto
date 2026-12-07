package monopoly;

import partida.*;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Tablero del Monopoly.
 * Contiene las 40 casillas organizadas por lados, los grupos de solares por
 * color y la banca. Se encarga de crear las casillas, de buscarlas y de dibujar
 * el tablero en modo texto.
 */
public class Tablero {
    //Atributos.
    private ArrayList<ArrayList<Casilla>> posiciones; //Posiciones del tablero: se define como un arraylist de arraylists de casillas (uno por cada lado del tablero).
    private HashMap<String, Grupo> grupos; //Grupos del tablero, almacenados como un HashMap con clave String (será el color del grupo).
    private Jugador banca; //Un jugador que será la banca.
    private int ultimoIdCasa, ultimoIdHotel, ultimoIdPiscina, ultimoIdPistadeporte; // El número de ID más alto creado.

    /**
     * Crea el tablero con todas sus casillas, que tienen a la banca como dueña
     * inicial.
     *
     * @param banca Jugador que hace de banca, creado desde el menú.
     */
    public Tablero(Jugador banca) {
        this.banca = banca;
        this.posiciones = new ArrayList<>();
        this.grupos = new HashMap<>();
        this.generarCasillas();
    }

    /**
     * Devuelve las casillas del tablero, organizadas en una lista por cada lado.
     *
     * @return Lista con las cuatro listas de casillas, una por lado.
     */
    public ArrayList<ArrayList<Casilla>> getPosiciones() {
        return posiciones;
    }

    /**
     * Devuelve los grupos s del tablero, organizadas en una lista por cada lado.
     *
     * @return Lista con las cuatro listas de casillas, una por lado.
     */
    public HashMap<String, Grupo> getGrupos() {
        return grupos;
    }

    /**
     * Crea todas las casillas del tablero y las guarda en {@code posiciones}, un
     * lado cada vez, mediante los cuatro métodos {@code insertarLado...}.
     */
    private void generarCasillas() {
        this.insertarLadoSur();
        this.insertarLadoOeste();
        this.insertarLadoNorte();
        this.insertarLadoEste();
    }

    /**
     * Crea las casillas del lado norte del tablero (la fila de arriba).
     */
    /**
     * Crea las casillas del lado norte del tablero (la fila de arriba).
     */
    private void insertarLadoNorte() {
        ArrayList<Casilla> norte = new ArrayList<>();

        norte.add(new Parking("Parking", 21));
        norte.add(new Solar("Solar12", 22, Valor.SOLAR_PRECIOS[22], this.banca, Valor.SOLAR_ALQUILERES[22]));
        norte.add(new Suerte("Suerte", 23));
        norte.add(new Solar("Solar13", 24, Valor.SOLAR_PRECIOS[24], this.banca, Valor.SOLAR_ALQUILERES[24]));
        norte.add(new Solar("Solar14", 25, Valor.SOLAR_PRECIOS[25], this.banca, Valor.SOLAR_ALQUILERES[25]));
        norte.add(new Transporte("Trans3", 26, Valor.TRANSPORTE_PRECIO, this.banca));
        norte.add(new Solar("Solar15", 27, Valor.SOLAR_PRECIOS[27], this.banca, Valor.SOLAR_ALQUILERES[27]));
        norte.add(new Solar("Solar16", 28, Valor.SOLAR_PRECIOS[28], this.banca, Valor.SOLAR_ALQUILERES[28]));
        norte.add(new Servicio("Serv2", 29, Valor.SERVICIO_PRECIO, this.banca));
        norte.add(new Solar("Solar17", 30, Valor.SOLAR_PRECIOS[30], this.banca, Valor.SOLAR_ALQUILERES[30]));

        this.posiciones.add(norte);
        this.grupos.put("Rojo", new Grupo((Propiedad) norte.get(1), (Propiedad) norte.get(3), (Propiedad) norte.get(4), Valor.RED));
        this.grupos.put("Blanco", new Grupo((Propiedad) norte.get(6), (Propiedad) norte.get(7), (Propiedad) norte.get(9), Valor.WHITE));
    }

    /**
     * Crea las casillas del lado sur del tablero (la fila de abajo).
     */
    private void insertarLadoSur() {
        ArrayList<Casilla> sur = new ArrayList<>();

        sur.add(new Especial("Salida", 1));
        sur.add(new Solar("Solar1", 2, Valor.SOLAR_PRECIOS[2], this.banca, Valor.SOLAR_ALQUILERES[2]));
        sur.add(new CajaComunidad("Caja", 3));
        sur.add(new Solar("Solar2", 4, Valor.SOLAR_PRECIOS[4], this.banca, Valor.SOLAR_ALQUILERES[4]));
        sur.add(new Impuesto("Imp1", 5, Valor.IMPUESTOS));
        sur.add(new Transporte("Trans1", 6, Valor.TRANSPORTE_PRECIO, this.banca));
        sur.add(new Solar("Solar3", 7, Valor.SOLAR_PRECIOS[7], this.banca, Valor.SOLAR_ALQUILERES[7]));
        sur.add(new Suerte("Suerte", 8));
        sur.add(new Solar("Solar4", 9, Valor.SOLAR_PRECIOS[9], this.banca, Valor.SOLAR_ALQUILERES[9]));
        sur.add(new Solar("Solar5", 10, Valor.SOLAR_PRECIOS[10], this.banca, Valor.SOLAR_ALQUILERES[10]));

        this.posiciones.add(sur);
        this.grupos.put("Negro", new Grupo((Propiedad) sur.get(1), (Propiedad) sur.get(3), Valor.BLACK));
        this.grupos.put("Cian", new Grupo((Propiedad) sur.get(6), (Propiedad) sur.get(8), (Propiedad) sur.get(9), Valor.CYAN));
    }

    /**
     * Crea las casillas del lado oeste del tablero (la columna de la izquierda).
     */
    private void insertarLadoOeste() {
        ArrayList<Casilla> oeste = new ArrayList<>();

        oeste.add(new Especial("Carcel", 11));
        oeste.add(new Solar("Solar6", 12, Valor.SOLAR_PRECIOS[12], this.banca, Valor.SOLAR_ALQUILERES[12]));
        oeste.add(new Servicio("Serv1", 13, Valor.SERVICIO_PRECIO, this.banca));
        oeste.add(new Solar("Solar7", 14, Valor.SOLAR_PRECIOS[14], this.banca, Valor.SOLAR_ALQUILERES[14]));
        oeste.add(new Solar("Solar8", 15, Valor.SOLAR_PRECIOS[15], this.banca, Valor.SOLAR_ALQUILERES[15]));
        oeste.add(new Transporte("Trans2", 16, Valor.TRANSPORTE_PRECIO, this.banca));
        oeste.add(new Solar("Solar9", 17, Valor.SOLAR_PRECIOS[17], this.banca, Valor.SOLAR_ALQUILERES[17]));
        oeste.add(new CajaComunidad("Caja", 18));
        oeste.add(new Solar("Solar10", 19, Valor.SOLAR_PRECIOS[19], this.banca, Valor.SOLAR_ALQUILERES[19]));
        oeste.add(new Solar("Solar11", 20, Valor.SOLAR_PRECIOS[20], this.banca, Valor.SOLAR_ALQUILERES[20]));

        this.posiciones.add(oeste);
        this.grupos.put("Morado", new Grupo((Propiedad) oeste.get(1), (Propiedad) oeste.get(3), (Propiedad) oeste.get(4), Valor.PURPLE));
        this.grupos.put("Amarillo", new Grupo((Propiedad) oeste.get(6), (Propiedad) oeste.get(8), (Propiedad) oeste.get(9), Valor.YELLOW));
    }

    /**
     * Crea las casillas del lado este del tablero (la columna de la derecha).
     */
    private void insertarLadoEste() {
        ArrayList<Casilla> este = new ArrayList<>();

        este.add(new Especial("IrCarcel", 31));
        este.add(new Solar("Solar18", 32, Valor.SOLAR_PRECIOS[32], this.banca, Valor.SOLAR_ALQUILERES[32]));
        este.add(new Solar("Solar19", 33, Valor.SOLAR_PRECIOS[33], this.banca, Valor.SOLAR_ALQUILERES[33]));
        este.add(new CajaComunidad("Caja", 34));
        este.add(new Solar("Solar20", 35, Valor.SOLAR_PRECIOS[35], this.banca, Valor.SOLAR_ALQUILERES[35]));
        este.add(new Transporte("Trans4", 36, Valor.TRANSPORTE_PRECIO, this.banca));
        este.add(new Suerte("Suerte", 37));
        este.add(new Solar("Solar21", 38, Valor.SOLAR_PRECIOS[38], this.banca, Valor.SOLAR_ALQUILERES[38]));
        este.add(new Impuesto("Imp2", 39, Valor.IMPUESTOS));
        este.add(new Solar("Solar22", 40, Valor.SOLAR_PRECIOS[40], this.banca, Valor.SOLAR_ALQUILERES[40]));

        this.posiciones.add(este);
        this.grupos.put("Verde", new Grupo((Propiedad) este.get(1), (Propiedad) este.get(2), (Propiedad) este.get(4), Valor.GREEN));
        this.grupos.put("Azul", new Grupo((Propiedad) este.get(7), (Propiedad) este.get(9), Valor.BLUE));
    }

    /**
     * Devuelve el dibujo del tablero en modo texto, con cada grupo de solares en su
     * color y los avatares en la casilla en la que están.
     *
     * @return Texto con el tablero listo para imprimir.
     */
    @Override
    public String toString() {
        String taboleiro = "";
        ArrayList<Casilla> sur = this.posiciones.get(0);
        ArrayList<Casilla> oeste = this.posiciones.get(1);
        ArrayList<Casilla> norte = this.posiciones.get(2);
        ArrayList<Casilla> este = this.posiciones.get(3);

        String bordeCasilla = "|-----------";
        String lineaCompleta = "";
        for (int i = 0; i < 11; i++) {
            lineaCompleta += bordeCasilla;
        }
        lineaCompleta += "|\n";

        String huecoCentral = "";
        for (int i = 0; i < 8; i++) {
            huecoCentral += "            ";
            // 12 espacios por cada casilla intermedia
        }huecoCentral += "          ";


        // LADO NORTE (Fila superior)
        taboleiro += lineaCompleta;
        for (int i = 0; i < norte.size(); i++) {
            taboleiro += "| " + casillaespacio(norte.get(i));
        }
        taboleiro += "| " + casillaespacio(este.get(0)) + "|\n";
        taboleiro += lineaCompleta;


        // FILAS INTERMEDIAS (Laterales Oeste y Este)
        for (int i = 1; i < 10; i++) {
            taboleiro += "| " + casillaespacio(oeste.get(10 - i)) + "| " + huecoCentral+ "| " + casillaespacio(este.get(i)) + "|\n";
            if(i!=9){
                taboleiro += "|-----------| " + huecoCentral + "|-----------|\n";
            }
        }

        // LADO SUR (Fila inferior)
        taboleiro += lineaCompleta;

        taboleiro += "| " + casillaespacio(oeste.get(0)) ;

        for (int i = sur.size() - 1; i >= 0; i--) {
            taboleiro += "| " + casillaespacio(sur.get(i));
        }
        taboleiro += "|\n";
        taboleiro += lineaCompleta;

        return taboleiro;
    }

    /**
     * Devuelve el texto de una celda del tablero (el nombre de la casilla y los
     * avatares que hay en ella) rellenado con espacios hasta ocupar 10 caracteres,
     * para que todas las celdas tengan el mismo ancho.
     *
     * @param c Casilla que se va a dibujar.
     * @return Texto de la celda con el ancho fijo.
     */
    private String casillaespacio (Casilla c) {
        String texto = c.toString();
        while (texto.length() < 10) {
            texto += " ";
        }
        if (c.getGrupo() != null) {
            return c.getGrupo().getColorGrupo() + texto + Valor.RESET;
        }
        return texto;

    }

    /**
     * Busca una casilla del tablero por su nombre. Si hay varias con el mismo
     * nombre, como las de Suerte o Caja, devuelve la primera.
     *
     * @param nombre Nombre de la casilla.
     * @return La casilla con ese nombre, o {@code null} si no existe.
     */
    public Casilla encontrar_casilla(String nombre){

        // Para encontrar la casilla buscada, iteramos primero sobre cada lado (posición): norte, sur, este y oeste.
        //      las casillas creadas se guardan cada una en su lado, que es un ArrayList, y cada lado se guarda en
        for (ArrayList<Casilla> lado : posiciones) {
            // Y dentro de cada lado, sobre sus casillas.
            for (Casilla c : lado) {
                // Si coincide el nombre
                if (c.getNombre().equals(nombre)) {
                    return c;
                }
            }
        }
        return null;
    }

    /**
     * Busca una casilla del tablero por su posición.
     *
     * @param posicion Posición de la casilla, entre 1 y 40.
     * @return La casilla que ocupa esa posición, o {@code null} si no hay ninguna.
     */
    public Casilla getCasillaPorPosicion(int posicion) {
        for (ArrayList<Casilla> lado : posiciones) {
            for (Casilla c : lado) {
                if (c.getPosicion() == posicion) {
                    return c;
                }
            }
        }
        return null;
    }

    // Estos generan el ID para un edificio, e incrementa el registro de ID más alto.
    public String generarIDcasa() {
        String ID = "casa-" + (ultimoIdCasa+1);
        ultimoIdCasa += 1;
        return ID;
    }
    public String generarIDhotel() {
        String ID = "hotel-" + (ultimoIdHotel+1);
        ultimoIdHotel += 1;
        return ID;
    }
    public String generarIDpiscina() {
        String ID = "piscina-" + (ultimoIdPiscina+1);
        ultimoIdPiscina += 1;
        return ID;
    }
    public String generarIDpistadeporte() {
        String ID = "pistadeporte-" + (ultimoIdPistadeporte+1);
        ultimoIdPistadeporte += 1;
        return ID;
    }
}
