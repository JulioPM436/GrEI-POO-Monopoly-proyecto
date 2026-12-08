package monopoly;

import partida.Jugador;

public class Trato {
    private static int contador = 1;
    private final String id;
    private final Jugador proponente;
    private final Jugador receptor;
    private final Propiedad propOfrecida;
    private final float dineroOfrecido;
    private final Propiedad propDeseada;
    private final float dineroDeseado;

    public Trato(Jugador proponente, Jugador receptor, Propiedad propOfrecida, float dineroOfrecido, Propiedad propDeseada, float dineroDeseado) {
        this.id = "trato" + contador++;
        this.proponente = proponente;
        this.receptor = receptor;
        this.propOfrecida = propOfrecida;
        this.dineroOfrecido = dineroOfrecido;
        this.propDeseada = propDeseada;
        this.dineroDeseado = dineroDeseado;
    }

    public String getId() { return id; }
    public Jugador getProponente() { return proponente; }
    public Jugador getReceptor() { return receptor; }
    public Propiedad getPropOfrecida() { return propOfrecida; }
    public float getDineroOfrecido() { return dineroOfrecido; }
    public Propiedad getPropDeseada() { return propDeseada; }
    public float getDineroDeseado() { return dineroDeseado; }

    public String resumenOferta() {
        String s = "";
        if (propOfrecida != null) s += propOfrecida.getNombre();
        if (dineroOfrecido > 0) s += (s.isEmpty() ? "" : " y ") + (long) dineroOfrecido;
        return s;
    }

    public String resumenDemanda() {
        String s = "";
        if (propDeseada != null) s += propDeseada.getNombre();
        if (dineroDeseado > 0) s += (s.isEmpty() ? "" : " y ") + (long) dineroDeseado + "€";
        return s;
    }

    @Override
    public String toString() {
        return "{\n" +
                "  id: " + id + ",\n" +
                "  jugadorPropone: " + proponente.getNombre() + ",\n" +
                "  trato: cambiar (" + resumenOferta() + ", " + resumenDemanda() + ")\n" +
                "}";
    }
}