package monopoly;

import partida.Jugador;
import excepciones.MonopolyExcepcion;

public interface Comando {

    /**
     * Ejecuta el comando {@code comandos <fichero>}: lee el fichero línea a línea y
     * ejecuta cada una como un comando, mostrándola antes precedida de
     * {@code $>}. Se saltan las líneas vacías y las que empiezan por {@code #}.
     *
     * @param partes Comando troceado por espacios: {@code partes[1]} es la ruta del
     *               fichero.
     */
    void procesarComandos(String[] partes);

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////// JUGADORES Y TURNOS ////////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code acabar turno}: pasa el turno al siguiente jugador,
     * siguiendo el orden en que se dieron de alta, y lo muestra por pantalla.
     */
    void acabarTurno();

    /**
     * Si el jugador tiene deudas y no las puede pagar, se declara en bancarrota y abandona la partida. Se elimina
     * su jugador y las propiedades que tengan pasan al acreedor (banca u otro jugador).
     */
    void bancarrota();

    /**
     * Ejecuta el comando {@code crear jugador <nombre> <avatar>}: da de alta un
     * jugador con su avatar, lo coloca en la Salida y repinta el tablero.
     * Los tipos de avatar válidos son coche, esfinge, sombrero y pelota, y la
     * partida admite como máximo cuatro jugadores.
     *
     * @param partes Comando troceado por espacios: {@code partes[2]} es el nombre
     *               y {@code partes[3]} el tipo de avatar.
     */
    void crearJugador(String[] partes);

    /**
     * Ejecuta el comando {@code jugador}: muestra el nombre y el avatar del jugador
     * que tiene el turno.
     */
    void turnoActual();

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////// DADOS Y MOVIMIENTO ////////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code lanzar dados}, con valores aleatorios, o
     * {@code lanzar dados X+Y}, con los valores forzados. Mueve el avatar, aplica la
     * acción de la casilla de destino y gestiona los dobles (los terceros seguidos
     * mandan a la Cárcel) y los intentos de salir de la Cárcel.
     *
     * @param partes Comando troceado por espacios. Si tiene tres elementos,
     *               {@code partes[2]} contiene los valores forzados con el formato
     *               {@code X+Y}.
     */
    void lanzarDados(String[] partes);

    /**
     * Ejecuta el comando {@code salir carcel}: el jugador con el turno paga la
     * fianza (500.000 €) y sale de la Cárcel, tras lo cual puede lanzar los dados.
     * Solo es posible si está en la Cárcel y tiene dinero suficiente.
     */
    void salirCarcel() throws MonopolyExcepcion;

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////// PROPIEDADES Y DINERO ///////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code comprar <casilla>}: el jugador con el turno compra
     * la casilla indicada. Solo es posible si su avatar está en ella, si todavía
     * pertenece a la banca y si el jugador tiene dinero suficiente.
     *
     * @param nombre Nombre de la casilla que se quiere comprar.
     */
    void comprar(String nombre) throws MonopolyExcepcion;

    /**
     * Ejecuta el comando {@code deshipotecar <casilla>}: el jugador paga la misma
     * cantidad que recibió al hipotecar la propiedad, que vuelve a cobrar alquileres
     * y permite edificar en su grupo. Solo es posible si la propiedad le pertenece,
     * está hipotecada y el jugador tiene dinero suficiente.
     *
     * @param nombrecasilla Nombre de la propiedad que se quiere deshipotecar.
     * @param jugadorActual Jugador que tiene el turno.
     */
    void deshipotecar(String nombrecasilla, Jugador jugadorActual);

    /**
     * Ejecuta el comando {@code hipotecar <casilla>}: el jugador recibe el valor de
     * hipoteca de la propiedad, que deja de cobrar alquileres y bloquea la
     * edificación en su grupo hasta que se deshipoteque. Solo es posible si la
     * propiedad le pertenece y no está ya hipotecada; si es un solar con edificios,
     * antes hay que venderlos.
     *
     * @param nombrecasilla Nombre de la propiedad que se quiere listar.
     * @param jugadoractual Jugador que tiene el turno.
     */
    void hipotecarPropiedad(String nombrecasilla, Jugador jugadoractual) throws MonopolyExcepcion;

    /**
     * Ejecuta el comando {@code edificar <tipo>}: construye un edificio (casa,
     * hotel, piscina o pista_deporte) en la casilla donde está el avatar del
     * jugador con el turno. Comprueba las reglas de edificación (grupo completo,
     * máximo de cuatro casas, hotel antes de piscina y pista...), genera el
     * identificador del edificio y descuenta su coste de la fortuna del jugador.
     *
     * @param partes Comando troceado por espacios: {@code partes[1]} es el tipo
     *               de edificio.
     */
    void construir(String[] partes);

    /**
     * Intenta cobrar una cantidad al jugador. Si no tiene dinero suficiente, se lo
     * indica y no le cobra nada.
     *
     * @param actual   Jugador que tiene que pagar.
     * @param cantidad Cantidad que se le quiere cobrar.
     * @param acreedor Jugador al que se tiene que pagar. Si va al bote o impuestos, es null.
     * @param deuda Si se debe pagar un alquiler, se pasa qué casilla es, para procesar la deuda si la hay.
     * @return {@code true} si se ha hecho el pago; {@code false} si no tenía dinero
     *         suficiente.
     */
    boolean pagar(Jugador actual, float cantidad, Jugador acreedor, Propiedad deuda);

    /**
     * Vende edificios de una propiedad del jugador actual, que recibe por cada
     * uno su precio de compra. Corresponde al comando
     * {@code vender <tipo> <casilla> <cantidad>}, por ejemplo
     * {@code vender casas Solar5 3}.
     * Si se piden más edificios de los que hay, vende los que haya. Si la
     * casilla no es del jugador, no tiene edificios de ese tipo o la cantidad no
     * es válida, no se vende nada.
     *
     * @param partes Comando troceado por espacios: {@code partes[1]} es el tipo
     *               de edificio (casas, hoteles, piscinas o pistas de deporte),
     *               {@code partes[2]} el nombre de la casilla y {@code partes[3]}
     *               la cantidad.
     */
    void vender(String[] partes) throws MonopolyExcepcion;

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////// LISTADOS Y DESCRIPCIONES ////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code describir avatar <ID>}: muestra el identificador,
     * el tipo, la casilla en la que está y el jugador al que pertenece el avatar.
     *
     * @param ID Letra que identifica al avatar.
     */
    void descAvatar(String ID);

    /**
     * Ejecuta el comando {@code describir <casilla>}: muestra la información de la
     * casilla, con un formato distinto según su tipo. Las casillas de Suerte, Caja
     * de CajaComunidad e IrCarcel no se pueden describir.
     *
     * @param nombre Nombre de la casilla que se quiere describir.
     */
    void descCasilla(String nombre);

    /**
     * Ejecuta el comando {@code describir jugador <nombre>}: muestra el nombre, el
     * avatar, la fortuna, las propiedades, las hipotecas y los edificios del jugador.
     *
     * @param partes Comando troceado por espacios: {@code partes[2]} es el nombre
     *               del jugador.
     */
    void descJugador(String[] partes);

    /**
     * Ejecuta el comando {@code listar avatares}: muestra el identificador, el tipo,
     * la casilla y el jugador de cada avatar de la partida.
     */
    void listarAvatares();

    /**
     * Ejecuta el comando {@code listar edificios [<color>]}: muestra todos los datos de todos los edificios construidos. Si
     * se especificó un grupo (color), se imprimirán solo los edificios en casillas de ese grupo.
     */
    void listarEdificios(String[] partes);

    /**
     * Ejecuta el comando {@code listar jugadores}: muestra, para cada jugador, su
     * nombre, avatar, fortuna, propiedades, hipotecas y edificios.
     */
    void listarJugadores();

    /**
     * Ejecuta el comando {@code listar enventa}: muestra los solares, transportes y
     * servicios que todavía pertenecen a la banca.
     */
    void listarVenta();

    /**
     * Muestra las estadísticas de un jugador: el dinero invertido en propiedades
     * y edificios, lo pagado en tasas e impuestos y en alquileres, lo cobrado en
     * alquileres, lo recibido al pasar por la Salida y por premios, inversiones
     * o el bote del Parking, y las veces que ha caído en la Cárcel.
     * Corresponde al comando {@code estadisticas <jugador>}, por ejemplo
     * {@code estadisticas Maria}. Si no existe ningún jugador con ese nombre,
     * se informa del error.
     *
     * @param nombreJugador Nombre del jugador cuyas estadísticas se muestran.
     */
    void mostrarEstadisticas(String nombreJugador);

    /**
     * Muestra las estadísticas de la partida: la casilla más rentable, el grupo
     * más rentable, la casilla en la que más veces han caído los avatares, el
     * jugador que más vueltas ha dado al tablero y el jugador en cabeza, que es
     * el que tiene más fortuna sumando su dinero y el valor de sus propiedades y
     * edificios. Corresponde al comando {@code estadisticas}, sin indicar jugador.
     */
    void mostrarEstadisticasJuego();

    /**
     * Imprime el tablero en la consola, muestra los avatares en su posición.
     */
    void verTablero();

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////// CARTAS //////////////////////////////////////////////////////////

    /**
     * Saca la siguiente carta de Suerte o de Caja de CajaComunidad, muestra su
     * descripción y aplica su acción al jugador. Las cartas de cada mazo salen en
     * orden y, después de la última, se vuelve a empezar por la primera.
     *
     * @param j    Jugador que ha caído en la casilla.
     * @param tipo Tipo de la casilla en la que ha caído (Suerte o Caja de
     *             CajaComunidad), que indica de qué mazo se saca la carta.
     */
    void sacarCarta(Jugador j, String tipo);

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////////////// TRATOS //////////////////////////////////////////////////////////

    /**
     * Propone un trato a otro jugador. Corresponde al comando
     * {@code trato <jugador>: cambiar (<oferta>, <demanda>)}.
     *
     * @param partes Comando troceado por espacios.
     */
    void proponerTrato(String[] partes) throws MonopolyExcepcion;

    /**
     * Acepta un trato propuesto al jugador del turno. Corresponde al comando
     * {@code aceptar <idTrato>}.
     *
     * @param idTrato Identificador del trato.
     */
    void aceptarTrato(String idTrato) throws MonopolyExcepcion;

    /**
     * Elimina un trato. Corresponde al comando {@code eliminar <idTrato>}.
     *
     * @param idTrato Identificador del trato.
     */
    void eliminarTrato(String idTrato) throws MonopolyExcepcion;

    /**
     * Muestra los tratos propuestos al jugador del turno. Corresponde al comando {@code tratos}.
     */
    void listarTratos();

}
