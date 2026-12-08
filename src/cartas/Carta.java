package cartas;

import monopoly.Juego;

public abstract class Carta {
    // atributos
    private int numero;      // número de la carta dentro de su mazo
    private String texto;    // lo que se lee al sacarla
    private Juego juego;     // el juego sobre el que actúa la carta

    // constructor
    public Carta(int n, String t, Juego j) {
        this.numero = n;
        this.texto = t;
        this.juego = j;
    }

    // getters
    public int getNumero() {
        return numero;
    }

    public String getTexto() {
        return texto;
    }

    public Juego getJuego() {
        return juego;
    }

    // métodos

    // Lo que hace la carta al sacarla. Cada tipo de carta tiene la suya.
    public abstract void accion();
}