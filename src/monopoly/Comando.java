package monopoly;

import partida.Jugador;

public interface Comando {
    void procesarComandos(String[] partes);
    void acabarTurno();
    void crearJugador(String[] partes);
    void comprar(String nombre);
    void descJugador(String[] partes);
    void descAvatar(String ID);
    void descCasilla(String nombre);
    void edificar(String[] partes);
    void hipotecarPropiedad(String nombrecasilla, Jugador jugadoractual);
    void deshipotecar(String nombrecasilla, Jugador jugadorActual);
    void turnoActual();
    void lanzarDados(String[] partes);
    void vender(String[] partes);
    void listarJugadores();
    void listarAvatares();
    void listarVenta();
    void listarEdificios(String[] partes);
    void salirCarcel();
    void mostrarEstadisticasJuego();
    void mostrarEstadisticas(String nombreJugador);
    system.out.print-tablero;
    imprime-help;
    exit y clear;
}
