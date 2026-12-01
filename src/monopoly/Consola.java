package monopoly;

public interface Consola {










    /// TODO: Añadir los prints para objetos imprimibles que no sean string, como tablero y stringjoiners.











    /**
     * Imprime un mensaje por pantalla de forma normal, acaba con cambio de línea.
     * @param mensaje Mensaje a imprimir.
     */
    void imprimir(String mensaje);

    /**
     * Imprime un mensaje por pantalla sin acabar con un '\n'.
     * @param mensaje Mensaje a imprimir.
     */
    void imprimirNoNewLine(String mensaje);

    /**
     * Imprime un mensaje diciendo lo que se pide, y lee el input del usuario.
     * @param descripcion Mensaje al usuario pidiendo el input.
     * @return Lo que haya escrito el usuario.
     */
    String leer(String descripcion);

    /**
     * Imprime un mensaje por pantalla en amarillo y acabado en '\n'. Se usará para advertencias que no supongan errores,
     * como un aviso al usuario por intentar hacer algo no permitido.
     * @param mensaje Advertencia a imprimir.
     */
    void warning(String mensaje);

    /**
     * Imprime un mensaje por pantalla en rojo y acabado en '\n', precedido de "ERROR: ". Se usará para errores que no supongan
     * la terminación del programa, como un comando erróneo.
     * @param mensaje Error a imprimir.
     */
    void error(String mensaje);

    /**
     * Imprime el tablero completo, muestra posición de avatares.
     * @param tablero
     */
    void tablero(Tablero tablero);
}
