package monopoly;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import partida.*;
import java.util.Objects;
import java.util.StringJoiner;
import cartas.*;
import excepciones.*;

/**
 * El menú contiene todo lo necesario para crear la partida.
 */
public class Juego implements Comando{

    //Atributos:
    private ArrayList<Jugador> jugadores; //Jugadores de la partida.
    private ArrayList<Avatar> avatares; //Avatares en la partida.
    private int turno = 0; //Índice correspondiente a la posición en el arrayList del jugador (y el avatar) que tienen el turno
    private int lanzamientos; //Variable para contar el número de lanzamientos de un jugador en un turno.
    private Tablero tablero; //Tablero en el que se juega.
    private Dado dado1; //Dos dados para lanzar y avanzar casillas.
    private Dado dado2;
    private static Jugador banca; //El jugador banca.
    private boolean tirado; //Booleano para comprobar si el jugador que tiene el turno ha tirado o no.
    private boolean solvente; //Booleano para comprobar si el jugador que tiene el turno ha pagado sus deudas.
    private int numCartaSuerte = 0; //Última carta de Suerte que ha salido (0 = ninguna todavía).
    private int numCartaComunidad = 0; //Última carta de Caja de Comunidad que ha salido.
    private int j_iniciales = 4; // Espacios para jugadores al principio de la partida. Regula la incorporación de jugadores.

    private ArrayList<Trato> tratos = new ArrayList<>();
    // Textos de las cartas (Apéndice A). La carta 1 está en la posición 0 del array.
    private static final String[] CARTAS_SUERTE = {
            "Decides hacer un viaje de placer. Avanza hasta Solar19. Si pasas por la casilla de Salida, cobra 2.000.000€.",
            "Los acreedores te persiguen por impago. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y sin" +
                    " cobrar los 2.000.000€.",
            "¡Has ganado el bote de la lotería! Recibe 1.000.000€.",
            "Has sido elegido presidente de la junta directiva. Paga a cada jugador 250.000€.",
            "¡Hora punta de tráfico! Retrocede tres casillas.",
            "Te multan por usar el móvil mientras conduces. Paga 150.000€.",
            "Avanza hasta la casilla de transporte más cercana. Si no tiene dueño, puedes comprarla. Si tiene dueño, paga al" +
                    " dueño el doble de la operación indicada."
    };
    private static final String[] CARTAS_COMUNIDAD = {
            "Paga 500.000€ por un fin de semana en un balneario de 5 estrellas.",
            "Te investigan por fraude de identidad. Ve a la Cárcel. Ve directamente sin pasar por la casilla de Salida y" +
                    " sin cobrar los 2.000.000€.",
            "Colócate en la casilla de Salida. Cobra 2.000.000€.",
            "Devolución de Hacienda. Cobra 500.000€.",
            "Retrocede hasta Solar1 para comprar antigüedades exóticas.",
            "Ve a Solar20 para disfrutar del San Fermín. Si pasas por la casilla de Salida, cobra 2.000.000€."
    };
    public static final ConsolaNormal consola = new ConsolaNormal();

    //atributos para cartas
    private ArrayList<Carta> cartasSuerte= new ArrayList<>();
    private ArrayList<Carta> cartasComunidad= new ArrayList<>();


    // Constructor del menú.
    public Juego(){
        banca = new Jugador();
        this.tablero = new Tablero(banca);
        this.dado1 = new Dado();
        this.dado2 = new Dado();
        this.lanzamientos = 0;
        this.tirado = false;
        this.solvente = true;
        this.jugadores = new ArrayList<>();
        this.avatares = new ArrayList<>();
        // Se crean los mazos de cartas: cada carta con su número, su texto y el juego
        for (int i = 0; i < CARTAS_SUERTE.length; i++) {
            cartasSuerte.add(new cartas.Suerte(i + 1, CARTAS_SUERTE[i], this));
        }
        for (int i = 0; i < CARTAS_COMUNIDAD.length; i++) {
            cartasComunidad.add(new cartas.CajaComunidad(i + 1, CARTAS_COMUNIDAD[i], this));
        }
        iniciarPartida();
    }

    /*
     * ÍNDICE:
     *  - PARTIDA Y COMANDOS
     *  - JUGADORES Y TURNOS
     *  - DADOS Y MOVIMIENTO
     *  - PROPIEDADES Y DINERO
     *  - CARTAS
     *  - LISTADOS Y DESCRIPCIONES
     *  - BÚSQUEDAS AUXILIARES
     */
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////// PARTIDA Y COMANDOS ////////////////////////////////////////////////////

    /**
     * Interpreta un comando y ejecuta la acción correspondiente.
     * Trocea el texto por espacios y, según la primera palabra (y la segunda cuando
     * hace falta), llama al método que se encarga de ese comando. Si el comando no
     * existe o no tiene el formato correcto, muestra un aviso.
     *
     * @param comando Línea de texto introducida por el usuario o leída de un fichero.
     */
    private void analizarComando(String comando) throws MonopolyExcepcion{
        // Se trocea el comando introducido usando los espacios como separador.
        String[] partes = comando.trim().split("\\s+");
        // El primer argumento decide la clase de comando que es.
        switch (partes[0]) {
            case "acabar":
                acabarTurno();
                break;

            case "bancarrota":
                bancarrota();
                break;

            case "comandos":
                procesarComandos(partes);
                break;

            case "comprar":
                if (partes.length != 2) {
                    consola.error("comprar <casilla>");
                    break;
                }
                comprar(partes[1]);
                break;

            case "crear":
                crearJugador(partes);
                break;

            case "describir":
                if (partes.length == 1) {
                    consola.error("describir <casilla> | describir jugador <nombre> | describir avatar <ID>");
                    break;
                }
                switch (partes[1]) {
                    case "jugador":
                        descJugador(partes);
                        break;
                    case "avatar":
                        if (partes.length < 3)
                            consola.error("describir <casilla> | describir jugador <nombre> | describir avatar <ID>");
                        else
                            descAvatar(partes[2]);
                        break;
                    default:
                        descCasilla(partes[1]);
                        break;
                }
                break;

            case "edificar":
                if (partes.length < 2 || partes.length > 3) {
                    consola.error("edificar casa|hotel|piscina|pistadeporte");
                    break;
                }
                construir(partes);
                break;

            case "hipotecar":
                if (partes.length > 1) {
                    hipotecarPropiedad(partes[1], getJugadorActual());
                } else {
                    consola.error("hipotecar <casilla>");
                }
                break;

            case "deshipotecar":
                if (partes.length == 2) {
                    deshipotecar(partes[1], getJugadorActual());
                } else {
                    consola.error("deshipotecar <casilla>");
                }
                break;

            case "jugador":
                turnoActual();
                break;

            case "lanzar":
                lanzarDados(partes);
                break;

            case "vender":
                if (partes.length != 4) {
                    consola.error("vender casas|hoteles|piscina|pistadeporte <solar> <cantidad>");
                    break;
                }
                vender(partes);
                break;

            case "listar":
                if (partes.length == 1) {
                    consola.error("listar jugadores|avatares|enventa|edificios [<color>]");
                    break;
                }
                // Algunos comandos tienen varias opciones distintas.
                switch (partes[1]) {
                    case "jugadores":
                        listarJugadores();
                        break;
                    case "avatares":
                        listarAvatares();
                        break;
                    case "enventa":
                        listarVenta();
                        break;
                    case "edificios":
                        listarEdificios(partes);
                        break;
                    default:
                        consola.error("listar jugadores|avatares|enventa|edificios [<color>]");
                }
                break;
            case "trato":
                proponerTrato(partes);
                break;
            case "tratos":
                listarTratos();
                break;
            case "aceptar":
                if (partes.length == 2) aceptarTrato(partes[1]);
                else consola.error("aceptar <idTrato>");
                break;
            case "eliminar":
                if (partes.length == 2) eliminarTrato(partes[1]);
                else consola.error("eliminar <idTrato>");
                break;
            case "salir":
                if (partes[1].equals("carcel")) {
                    salirCarcel();
                }
                break;

            case "estadisticas":
                if (partes.length == 1) {
                    mostrarEstadisticasJuego();
                } else if (partes.length == 2) {
                    mostrarEstadisticas(partes[1]);
                } else {
                    consola.error("estadisticas [<jugador>]");
                }
                break;

            case "ver":
                verTablero();
                break;
            // Comandos auxiliares. Valor.ERROR_USO +
            case "help":
                consola.imprimir("\tacabar turno");
                consola.imprimir("\taceptar <id_trato>");
                consola.imprimir("\tbancarrota");
                consola.imprimir("\tcomandos <fichero>");
                consola.imprimir("\tcomprar <casilla>");
                consola.imprimir("\tcrear jugador <nombre> <coche|esfinge|sombrero|pelota>");
                consola.imprimir("\tdescribir <casilla> | describir jugador <nombre> | describir avatar <ID>");
                consola.imprimir("\tdeshipotecar <casilla>");
                consola.imprimir("\tedificar casa|hotel|piscina|pistadeporte");
                consola.imprimir("\testadisticas [<jugador>]");
                consola.imprimir("\thipotecar <casilla>");
                consola.imprimir("\tjugador");
                consola.imprimir("\tlanzar dados [X+Y] (X e Y entre 1 y 6)");
                consola.imprimir("\tlistar jugadores|avatares|enventa|edificios [<color>]");
                consola.imprimir("\tsalir carcel");
                consola.imprimir("\ttrato <jugador>: cambiar (<lo que das>, <lo que pides>)");
                consola.imprimir("\t\tpor ejemplo: (Solar1, Solar14)  (Solar1, 2500000)  (2500000, Solar1)");
                consola.imprimir("\t\t             (Solar1, Solar14 y 300000)  (Solar1 y 300000, Solar14)");
                consola.imprimir("\ttratos (los que te han propuesto)");
                consola.imprimir("\tvender <tipo> <casilla> <cantidad>");
                consola.imprimir("\tver tablero");
                break;
            case "exit":
                System.exit(0);
                break;
            case "clear":
                consola.imprimirNoNewLine("\033[H\033[2J\033[3J");
                System.out.flush();
                break;
            // Opción por defecto, es decir, comando mal introducido.
            default:
                consola.error("Comando desconocido: " + comando + ". Escriba 'help' para ver opciones de comandos.");
        }
    }

    /**
     * Inicia la partida: crea la banca, el tablero y las listas de jugadores y
     * avatares, y entra en el bucle que lee y ejecuta los comandos de la consola.
     */
    private void iniciarPartida() {
        while (this.jugadores.size() > 1 || this.j_iniciales > 0) {
            String linea = consola.leer("Introduce un comando: ");
            ejecutarComando(linea);
        }
        consola.warning("############################################################################################");
        consola.warning("############################################################################################");
        consola.imprimir("Se han retirado todos los demás jugadores. Solo queda " +
                this.jugadores.get(0).getNombre() + ", que ha ganado la partida.");
        consola.warning("############################################################################################");
        consola.warning("############################################################################################");
    }

    /**
     * Ejecuta un comando y, si falla, captura la excepción y la trata según su tipo.
     * Los catch van del más concreto al más general.
     */
    private void ejecutarComando(String linea) {
        try {
            analizarComando(linea);
        } catch (DineroInsuficienteExcepcion e) {
            consola.warning(e.getMessage());
            consola.imprimir("Puedes hipotecar alguna propiedad o declararte en bancarrota.");
        } catch (AccionNoPermitidaExcepcion e) {
            consola.warning(e.getMessage());
            consola.imprimir("Escribe 'jugador' para ver a quién le toca.");
        } catch (PropiedadExcepcion e) {
            consola.warning(e.getMessage());
            consola.imprimir("Escribe 'describir <casilla>' para ver su información.");
        } catch (EdificioExcepcion e) {
            consola.warning(e.getMessage());
            consola.imprimir("Escribe 'listar edificios' para ver lo construido.");
        } catch (ComandoExcepcion e) {
            consola.error(e.getMessage());
            consola.imprimir("Escribe 'help' para ver los comandos.");
        } catch (TratoExcepcion e) {
            consola.warning(e.getMessage());
            consola.imprimir("El trato no se ha realizado.");
        } catch (MonopolyExcepcion e) {
            // Cualquier otro error del juego
            consola.warning(e.getMessage());
        }
    }

    /**
     * Ejecuta el comando {@code comandos <fichero>}: lee el fichero línea a línea y
     * ejecuta cada una como un comando, mostrándola antes precedida de
     * {@code $>}. Se saltan las líneas vacías y las que empiezan por {@code #}.
     *
     * @param partes Comando troceado por espacios: {@code partes[1]} es la ruta del
     *               fichero.
     */
    public void procesarComandos(String[] partes){
        if (partes.length != 2) {
            consola.error("comandos <fichero>");
            return;
        }
        // En un try-catch, la parte try es un bloque de código que puede fallar, como por ejemplo abrir
        //      un archivo y leerlo. "partes[1]" es la ruta al archivo. "new FileReader" abre ese archivo y crea
        //      un objeto que puede leerlo. "new BufferedReader" recibe ese objeto y lo envuelve, añadiendo un búfer
        //      para agilizar las lecturas, y el método readLine(), que junta caracteres hasta encontrar un cambio
        //      de línea, entonces devuelve la línea entera.
        // "BufferedReader lector" es la variable en la que se guarda el resultado, y así se puede usar "lector" para no
        //      interactuar con FileReader directamente.
        try (BufferedReader lector = new BufferedReader(new FileReader(partes[1]))) {
            String linea;
            // Mientras que lea líneas (no haya llegado al final del archivo),
            while ((linea = lector.readLine()) != null) {
                // a cada línea le saca los espacios en blanco que hayan al principio y al final,
                //      dejando los del medio.
                linea = linea.trim();
                // Si es una línea vacía, empieza por # o por //, la salta, porque o la línea no tiene nada o
                //      son comentarios.
                if (linea.isEmpty() || linea.startsWith("#") || linea.startsWith("//")) {
                    continue;
                }
                // Si es un posible comando, lo imprime en pantalla para saber de qué es la salida.
                consola.imprimir("$> " + linea);
                // Ejecuta la línea; si falla, se avisa y se sigue con la siguiente.
                ejecutarComando(linea);
                if (this.jugadores.size() == 1 && this.j_iniciales == 0)
                    break;
            } // Como se asume que lo de try puede fallar, se tiene el catch; un código que se lanza cuando falle
            //      el try. Si el archivo no pudiera leerse, saltaría esa excepción y dejaría de ejecutar más código.
            //   Imprime un mensaje de error.
        } catch (IOException e) {
            consola.error("No se pudo leer el archivo: " + partes[1]);
        }
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////// JUGADORES Y TURNOS ////////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code acabar turno}: pasa el turno al siguiente jugador,
     * siguiendo el orden en que se dieron de alta, y lo muestra por pantalla.
     */
    public void acabarTurno() {
        if (jugadores.isEmpty()) {
            consola.warning("Aún no hay jugadores en la partida.");
            return;
        }
        if (getJugadorActual().esDeudor()) {
            consola.warning("El jugador debe dinero, debe pagar la deuda o declararse en bancarrota.");
            return;
        }
        if(!tirado){
            consola.warning("Aún tiene que tirar los dados.");
            return;
        }
        turno = (turno + 1)% jugadores.size();
        tirado = false;
        lanzamientos = 0; //Ya está hecho en lanzarDados() pero bueno
        consola.imprimir("Le toca a " + Objects.requireNonNull(getJugadorActual()).getNombre());
        listarTratos();
    }

    /**
     * Si el jugador tiene deudas y no las puede pagar, se declara en bancarrota y abandona la partida. Se elimina
     * su jugador y las propiedades que tengan pasan al acreedor (banca u otro jugador).
     */
    public void bancarrota() {
        // Se guarda el jugador actual que se declara en bancarrota
        Jugador j = getJugadorActual();
        // Para poder darse en bancarrota, tiene que deber dinero.
        if (j.esDeudor()) {
            Jugador acreedor;
            consola.imprimir("El jugador " + j.getNombre() + " se declara en bancarrota y abandona la partida.");
            // Si solo hay un acreedor, como será la mayoría de veces, se pasan las propiedades a ese acreedor.
            if (j.getAcreedores().size() == 1) {
                // Si el acreedor es null, la deuda se paga al bote del párking pero el acreedor al que pasan las
                //      propiedades es la banca.
                if (j.getAcreedores().get(0) == null || j.getAcreedores().get(0).equals(Juego.banca)) {
                    acreedor = Juego.banca;
                    consola.imprimir("Sus propiedades pasan a ser de la banca y vuelven a estar a la venta.");
                    // Una vez se define el acreedor, se añaden a la lista de propiedades del acreedor y para cada una se le
                    //      define como dueño.
                    for (Propiedad p : j.getPropiedades()) {
                        acreedor.getPropiedades().add(p);
                        p.setDuenho(acreedor);
                        if (p instanceof Solar s) {
                            s.setHipotecada(false);
                            if (s.getNumEdificios() > 0) {
                                s.destruirEdificios();
                            }
                        }
                    }
                // Si es otro, se pasarán a ese.
                } else {
                    acreedor = j.getAcreedores().get(0);
                    consola.imprimir("Sus propiedades pasan a ser de su acreedor: " + acreedor.getNombre() + ".");
                    // Una vez se define el acreedor, se añaden a la lista de propiedades del acreedor y para cada una se le
                    //      define como dueño.
                    for (Propiedad p : j.getPropiedades()) {
                        acreedor.getPropiedades().add(p);
                        p.setDuenho(acreedor);
                        if (p instanceof Solar s) {
                            if (s.getNumEdificios() > 0) {
                                acreedor.sumarFortuna(s.getValorEdificios());
                                s.destruirEdificios();
                            }
                        }
                    }
                }

            // Si el jugador tiene menos propiedades que acreedores, no se pueden repartir de forma equitativa, todo a la banca.
            } else if (j.getPropiedades().size() < j.getAcreedores().size()) {
                consola.imprimir("No tiene suficientes propiedades para todos, así que pasan a la banca.");
                for (Propiedad p : j.getPropiedades()) {
                    banca.getPropiedades().add(p);
                    p.setDuenho(banca);
                    if (p instanceof Solar s) {
                        s.setHipotecada(false);
                        s.destruirEdificios();
                    }
                }
            // Si hay más de un acreedor y suficientes propiedades para que toque a una para cada uno, se reparten de igual
            //      forma, por orden, entre los acreedores, si sobra alguna va a la banca.
            } else {
                int nAcreedores = j.getAcreedores().size();
                int nPropiedades = j.getPropiedades().size();
                // Por seguridad, se evita una división por cero, pero para ser deudor debes tener al menos un acreedor, así que
                //      ese caso no se dará realmente, pero por buenas prácticas.
                int pAj = (nAcreedores == 0) ? 0 : nPropiedades / nAcreedores;
                // Repartiendo, a cada acreedor le toca desde i * pAj + k, donde pAj es la cantidad de propiedades que tocan
                //      a cada uno.
                for (int i = 0; i < nAcreedores; i++) {
                    for (int k = 0; k < pAj; k++) {
                        Propiedad p = j.getPropiedades().get(i * pAj + k);
                        Jugador ac = j.getAcreedores().get(i);
                        // Realmente este caso solo se da en una de las cartas de suerte, donde toca pagar a los demás
                        //      250.000€, la banca no debería ser acreedor, pero por si acaso, no se pierde nada en evitar
                        //      un NullPointerException.
                        if (ac == null) {
                            banca.anhadirPropiedad(p);
                            p.setDuenho(banca);
                            if (p instanceof Solar s) {
                                s.setHipotecada(false);
                                s.destruirEdificios();
                            }
                        } else {
                            ac.anhadirPropiedad(p);
                            p.setDuenho(ac);
                            if (p instanceof Solar s) {
                                if (s.getNumEdificios() > 0) {
                                    ac.sumarFortuna(s.getValorEdificios());
                                    s.destruirEdificios();
                                }
                            }
                        }
                    }
                }
                // Se calculan la cantidad de propiedades que sobran, y se asignan a la banca.
                for (int w = nAcreedores * pAj; w < nPropiedades; w++) {
                    Propiedad p = j.getPropiedades().get(w);
                    banca.anhadirPropiedad(p);
                    p.setDuenho(banca);
                    if (p instanceof Solar s) {
                        s.setHipotecada(false);
                        s.destruirEdificios();
                    }
                }
            }
            // Una vez se reparten sus propiedades, se sacan sus propiedades elimina al jugador de la partida. Se limpian
            //      sus propiedades, se elimina el avatar de la casilla y la lista, y se elimina al jugador.
            j.getPropiedades().clear();
            j.getAvatar().getLugar().eliminarAvatar(j.getAvatar());
            this.avatares.remove(j.getAvatar());
            this.jugadores.remove(j);
            // Cambia de turno, sin tener que evaluar ese jugador.
            turno = turno % jugadores.size();
            tirado = false;
            lanzamientos = 0; //Ya está hecho en lanzarDados() pero bueno
            if (this.jugadores.size() == 1 && this.j_iniciales == 0)
                return;
            consola.imprimir("Le toca a " + Objects.requireNonNull(getJugadorActual()).getNombre());
        } else {
            consola.warning("El jugador no tiene deudas y puede seguir en la partida.");
        }
    }

    /**
     * Ejecuta el comando {@code crear jugador <nombre> <avatar>}: da de alta un
     * jugador con su avatar, lo coloca en la Salida y repinta el tablero.
     * Los tipos de avatar válidos son coche, esfinge, sombrero y pelota, y la
     * partida admite como máximo cuatro jugadores.
     *
     * @param partes Comando troceado por espacios: {@code partes[2]} es el nombre
     *               y {@code partes[3]} el tipo de avatar.
     */
    public void crearJugador(String[] partes) {
        // Se comprueba que el formato del comando sea correcto, esto es, tiene 4 argumentos.
        if (partes.length == 4){
            // Se impide crear más jugadores si ya hay 4.
            if (!partes[3].equalsIgnoreCase("Coche") &&!partes[3].equalsIgnoreCase("Esfinge")
                    &&!partes[3].equalsIgnoreCase("Sombrero") && !partes[3].equalsIgnoreCase("Pelota")) {
                consola.warning("Tipo de avatar no admitido. Permitidos: Coche, Esfinge, Sombrero, Pelota." +
                        Valor.RESET);
                return;
            }
            if (jugadores.size() < 4) {
                if (this.j_iniciales == 0) {
                    consola.warning("Ya han habido más jugadores que abandonaron la partida, no pueden unirse más.");
                }
                // Se trocea el comando para tomar cada argumento
                String nombre = partes[2];
                String tipo = partes[3];
                if (!tipo.equals("coche") && !tipo.equals("esfinge") && !tipo.equals("sombrero") && !tipo.equals("pelota")) {
                    consola.warning("El avatar debe ser coche, esfinge, sombrero o pelota.");
                    return;  //comprueba que sea uno de los 4 posibles avatares
                }
                if (buscarjugador(nombre) != null) {
                    consola.warning("Ya existe un jugador llamado " + nombre + ".");
                    return;
                }
                // Se busca cuál es la casilla de salida, todos los jugadores empiezan ahí.
                Casilla salida = tablero.encontrar_casilla("Salida");
                Casilla p = tablero.encontrar_casilla("Parking");
                Parking parking = (Parking) p;
                // Se crea el jugador como tal.
                Jugador j = new Jugador(partes[2], partes[3], salida, avatares,parking);
                this.j_iniciales -= 1;

                // se colocan los avatares en la casilla de salida
                salida.anhadirAvatar(j.getAvatar());
                // Se guardan sus datos y su avatar en un arraylist para no perder su referencia.
                jugadores.add(j);
                avatares.add(j.getAvatar());
                consola.imprimir("{");
                consola.imprimir("  nombre: " + j.getNombre() + ",");
                consola.imprimir("  avatar: " + j.getAvatar().getId());
                consola.imprimir("}");
                consola.tablero(tablero);
            } else {
                consola.warning("No se pueden crear más de 4 jugadores.");
            }
        }
        else {
            // Si no, se asume que el comando era erróneo y no hace nada.
            consola.error("crear jugador <nombre> <coche|esfinge|sombrero|pelota>");
        }
    }

    /**
     * Devuelve el jugador que tiene el turno.
     *
     * @return El jugador al que le toca jugar, o {@code null} si todavía no hay
     *         jugadores en la partida.
     */
    public Jugador getJugadorActual() {
        if (jugadores == null || jugadores.isEmpty()) {
            return null;
        }
        return jugadores.get(turno);
    }

    /**
     * Ejecuta el comando {@code jugador}: muestra el nombre y el avatar del jugador
     * que tiene el turno.
     */
    public void turnoActual() {
        if (this.jugadores.isEmpty()) {
            consola.warning("Aún no hay jugadores en la partida.");
            return;
        }
        consola.imprimir("{");
        consola.imprimir("  nombre: " + jugadores.get(turno).getNombre() + ",");
        consola.imprimir("  avatar: " + jugadores.get(turno).getAvatar().getId());
        consola.imprimir("}");
    }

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
    public void lanzarDados(String[] partes) {
        if (jugadores.isEmpty()) {
            consola.warning("Aún no hay jugadores en la partida.");
            return;
        }
        if (jugadores.size() < 2) {
            consola.warning("Se necesitan al menos 2 jugadores para empezar la partida.");
            return;
        }
        Jugador actual = getJugadorActual();
        if (actual.esDeudor()) {
            consola.warning("El jugador debe dinero, debe pagar la deuda o declararse en bancarrota.");
            return;
        }
        // Aunque no hayan 4 jugadores, si se lanzan los dados antes de que lleguen, la partida se da por iniciada.
        if (this.j_iniciales > 0)
            this.j_iniciales = 0;
        if (tirado) {
            consola.warning("El jugador ya ha tirado los dados");
            return;
        }
        int tirada1;
        int tirada2;
        if (partes.length==3) {
            tirada1 = partes[2].charAt(0) - '0';
            tirada2 = partes[2].charAt(2) - '0';
            if ((tirada1 > 6 || tirada1 < 1) || (tirada2 > 6 || tirada2 < 1)) {
                consola.warning("Las tiradas solo pueden ser del 1 al 6 cada dado.");
                return;
            }
        } else {
            tirada1 = dado1.hacerTirada();
            tirada2 = dado2.hacerTirada();
        }
        boolean sonDobles;
        int suma = tirada1 + tirada2;
        consola.imprimir("Tirada: " + tirada1 + " y " + tirada2 + " (Total: " + suma + ")");
        sonDobles = (tirada1 == tirada2);

        assert actual != null;
        String nombre = actual.getAvatar().getLugar().getNombre();
        int actualPos = actual.getAvatar().getLugar().getPosicion();
        int destinoPos = (actualPos - 1 + suma) % 40 + 1;

        //PRIMERA PARTE: SI EL JUGADOR ESTÁ EN LA CÁRCEL
        if (actual.isEnCarcel()) {
            if (sonDobles) {
                consola.imprimir("Son dobles, sales de la cárcel.");
                actual.setEnCarcel(false);
                actual.setTiradasCarcel(0);
            } else {
                actual.sumaTiradasCarcel(); //se usa esta función para sumar 1;
                // Primer o segundo intento fallido: se queda en la cárcel.
                if (actual.getTiradasCarcel() < 3) {
                    consola.imprimir("No son dobles, lamentablemente te quedas en la cárcel");
                    tirado = true;
                    return;
                }
                // Tercer intento fallido: está obligado a pagar para salir.
                if (actual.getFortuna() < Valor.CARCEL_SALIR) {
                    consola.imprimir(actual.getNombre() + " no puede pagar " + (long) Valor.CARCEL_SALIR
                            + "€ para salir de la cárcel. Debe declararse en bancarrota.");
                    tirado = true;
                    return;
                }
                actual.sumarFortuna(-Valor.CARCEL_SALIR);
                actual.sumarPagoTasasEImpuestos(Valor.CARCEL_SALIR);
                actual.sumarGastos(Valor.CARCEL_SALIR);
                actual.setEnCarcel(false);
                actual.setTiradasCarcel(0);
                consola.imprimir("Tercer intento sin dobles: " + actual.getNombre() + " paga "
                        + (long) Valor.CARCEL_SALIR + "€ y sale de la cárcel.");
            }
            // Al salir de la cárcel avanza con esta tirada, pero no vuelve a tirar aunque sean dobles.
            tirado = true;
            Casilla destinoCas = tablero.getCasillaPorPosicion(destinoPos);
            String nombre2 = destinoCas.getNombre();
            consola.imprimir("El avatar " + actual.getAvatar().getId() + " avanza " + suma +  " posiciones, desde " +
                    nombre + " hasta " + nombre2 + ".");
            moverYEvaluar(actual, suma);
            consola.tablero(tablero);
            return;
        }
        //SEGUNDA PARTE: TIRO NORMALITO

        if (sonDobles) {
            lanzamientos++;
            if (lanzamientos == 3) {
                consola.imprimir("Vas a la Cárcel.");
                getJugadorActual().encarcelar(tablero.getPosiciones());
                lanzamientos = 0;
                tirado = true;
                return;
            }
            tirado = false;
        } else {
            lanzamientos = 0;
            tirado = true;
        }
        Casilla destinoCas = tablero.getCasillaPorPosicion(destinoPos);
        String nombre2 = destinoCas.getNombre();
        consola.imprimir("El avatar " + actual.getAvatar().getId() + " avanza " + suma +  " posiciones, desde " +
                nombre + " hasta " + nombre2 + ".");
        moverYEvaluar(getJugadorActual(), suma);

        // Si ha caído en IrCarcel ya no puede volver a tirar, aunque hubiera sacado dobles.
        if (getJugadorActual().isEnCarcel()) {
            tirado = true;
            lanzamientos = 0;
        }
        consola.tablero(tablero);
    }

    /**
     * Lleva el avatar del jugador hasta una casilla concreta, avanzando por el
     * tablero. Si por el camino pasa por la Salida, cobra lo que le corresponde
     * (de eso se encarga {@code moverAvatar}). Pensado para las cartas que mandan
     * a una casilla determinada.
     *
     * @param j  Jugador cuyo avatar se mueve.
     * @param nombreDestino Casilla a la que tiene que llegar.
     * @param puedeCobrarSalida aaaaaa
     */
    public void moverHasta(Jugador j, String nombreDestino, boolean puedeCobrarSalida) {
        Avatar av = j.getAvatar();
        Casilla origen = av.getLugar();
        Casilla destino = tablero.encontrar_casilla(nombreDestino);

        if (puedeCobrarSalida) {
            if (destino.getPosicion() < origen.getPosicion()) {
                j.sumarFortuna(2000000);
                j.sumarPasarPorCasillaDeSalida(2000000);
                j.incrementarVueltas();
                consola.imprimir(j.getNombre() + " pasa por Salida y cobra "
                        + (long) 2000000 + "€.");
            }
        }

        // Movemos el avatar

        av.colocarEn(destino);
        destino.incrementarVecesVisitada();
        //consola.tablero(tablero);

        if (destino.getTipo().equals("Suerte") || destino.getTipo().equals("CajaComunidad")) {
            sacarCarta(j, destino.getTipo());
        } else {
            solvente = destino.evaluarCasilla(j, banca, 0, (Parking) tablero.getCasillaPorPosicion(21));
        }
    }

    /**
     * Mueve el avatar del jugador las casillas indicadas y aplica la acción de la
     * casilla en la que cae: alquiler, impuesto, Parking, IrCarcel, cartas...
     * Muestra el movimiento por pantalla y repinta el tablero.
     *
     * @param actual Jugador cuyo avatar se mueve.
     * @param suma   Número de casillas que avanza (la suma de los dados).
     */
    private void moverYEvaluar(Jugador actual, int suma) {
        actual.getAvatar().moverAvatar(tablero.getPosiciones(), suma);
        Casilla casilla = actual.getAvatar().getLugar();
        casilla.incrementarVecesVisitada();
        if (casilla.getNombre().equals("IrCarcel")) {
            consola.imprimir("Has caído en IrCarcel: el avatar se coloca en la casilla de Cárcel.");
            actual.encarcelar(tablero.getPosiciones());
        } else if (casilla.getTipo().equals("Suerte") || casilla.getTipo().equals("CajaComunidad")) {
            sacarCarta(actual, casilla.getTipo());
        }

        else {
            casilla.evaluarCasilla(actual, banca, suma, (Parking) tablero.encontrar_casilla("Parking"));
        }
    }

    /**
     * Ejecuta el comando {@code salir carcel}: el jugador con el turno paga la
     * fianza (500.000 €) y sale de la Cárcel, tras lo cual puede lanzar los dados.
     * Solo es posible si está en la Cárcel y tiene dinero suficiente.
     */
    public void salirCarcel() throws MonopolyExcepcion{
        if (jugadores.isEmpty()) {
            throw new AccionNoPermitidaExcepcion("Aún no hay jugadores en la partida.");
        }

        if (!Objects.requireNonNull(getJugadorActual()).isEnCarcel()) {
            throw new AccionNoPermitidaExcepcion("El jugador actual no está en la cárcel");
        }
        float fianza = Valor.CARCEL_SALIR;
        if (getJugadorActual().getFortuna() < fianza) {
            throw new DineroInsuficienteExcepcion("El jugador no tiene dinero suficiente para salir de la cárcel");
        }
        getJugadorActual().sumarFortuna(-fianza);
        getJugadorActual().sumarPagoTasasEImpuestos(fianza);
        getJugadorActual().sumarGastos(fianza);

        getJugadorActual().setEnCarcel(false);
        getJugadorActual().setTiradasCarcel(0);

        consola.imprimir(getJugadorActual().getNombre() + " paga " + fianza +
                "€ y sale de la cárcel. Ya puede lanzar los dados.");
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////// PROPIEDADES Y DINERO ///////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code comprar <casilla>}: el jugador con el turno compra
     * la casilla indicada. Solo es posible si su avatar está en ella, si todavía
     * pertenece a la banca y si el jugador tiene dinero suficiente.
     *
     * @param nombre Nombre de la casilla que se quiere comprar.
     */
    public void comprar(String nombre) throws MonopolyExcepcion {

        if (jugadores.isEmpty()) {
            throw new AccionNoPermitidaExcepcion("Aún no hay jugadores en la partida.");
        }

        if (!Objects.requireNonNull(getJugadorActual()).getAvatar().getLugar().getNombre().equalsIgnoreCase(nombre)) {
            throw new PropiedadNoDisponibleExcepcion("No se puede comprar esta casilla.");
        }

        if (getJugadorActual().getAvatar().getLugar() instanceof Propiedad c) {
            c.comprarCasilla(getJugadorActual(), banca);
            consola.imprimir("Su fortuna actual es de " + (long) getJugadorActual().getFortuna() + "€.");
        } else {
            throw new PropiedadNoDisponibleExcepcion("No se puede comprar esta casilla.");
        }
    }

    /**
     * Ejecuta el comando {@code deshipotecar <casilla>}: el jugador paga la misma
     * cantidad que recibió al hipotecar la propiedad, que vuelve a cobrar alquileres
     * y permite edificar en su grupo. Solo es posible si la propiedad le pertenece,
     * está hipotecada y el jugador tiene dinero suficiente.
     *
     * @param nombrecasilla Nombre de la propiedad que se quiere deshipotecar.
     * @param jugadorActual Jugador que tiene el turno.
     */
    public void deshipotecar(String nombrecasilla, Jugador jugadorActual){
        Casilla cas = this.tablero.encontrar_casilla(nombrecasilla);
        if (cas == null) {
            consola.warning("No existe ninguna casilla con el nombre: " + nombrecasilla);
            return;
        }

        if (!(cas instanceof Solar casilla)){
            consola.warning("No es una propiedad o no es hipotecable.");
            return;
        }

        if (casilla.getDuenho() == null || casilla.getDuenho() != jugadorActual) {
            consola.warning(jugadorActual.getNombre() + " no puede deshipotecar " + casilla.getNombre() +
                    ". No es una propiedad que le pertenece.");
            return;
        }
        if (!casilla.estaHipotecada()) {
            consola.warning(jugadorActual.getNombre() + " no puede deshipotecar " + casilla.getNombre() +
                    ". No está hipotecada.");
            return;
        }
        float sumaHipoteca = casilla.getValorHipoteca();
        if(jugadorActual.getFortuna() < sumaHipoteca){
            consola.warning("No puede deshipotecar porque no tiene saldo suficiente");
            return;
        }

        jugadorActual.sumarFortuna(-sumaHipoteca);
        casilla.setHipotecada(false);
        if (casilla.getTipo().equalsIgnoreCase("Solar")) {
            Solar solar = (Solar) casilla;
            String grupo = solar.getGrupo().getNombreGrupo();
            consola.imprimir(jugadorActual.getNombre() + " paga " + sumaHipoteca + "€ para deshipotecar " +
                    solar.getNombre() + ". Ahora puede cobrar alquileres y edificar en el grupo " + grupo + ".");
        } else {
            consola.imprimir(jugadorActual.getNombre() + " paga " + sumaHipoteca + "€ para deshipotecar " +
                    casilla.getNombre() + ". Ahora puede cobrar alquileres de esta casilla.");
        }
    }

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
    public void construir(String[] partes) {
        // Lógicamente deben haber dos jugadores para empezar la partida.
        if (this.jugadores.isEmpty()) {
            consola.warning("Aún no hay jugadores en la partida.");
            return;
        }
        // Obtenemos los datos del jugador,casilla en la que está y el grupo.
        Jugador actual = getJugadorActual();
        assert actual != null;
        int actualCasillaPos = actual.getAvatar().getLugar().getPosicion();
        Casilla actualCasilla = actual.getAvatar().getLugar();
        String actualCasillaTipo = actualCasilla.getTipo();
        // Sólo se puede edificar en los solares.
        if (!actualCasillaTipo.equals("Solar")){
            consola.warning("Sólo se puede edificar en los solares.");
            return;
        }
        Solar solar = (Solar) actualCasilla;

        Grupo actualGrupo = solar.getGrupo();
        // No se puede edificar si alguna propiedad del grupo está hipotecada
        for (Solar c : actualGrupo.getMiembros()) {
            if (c.estaHipotecada()) {
                consola.warning("No se puede edificar: " + c.getNombre() + " está hipotecada.");
                return;
            }
        }

        int numeroCasas = solar.getCasas(), hayHotel = solar.getHotel(), hayPiscina = solar.getPiscina(),
                hayPistadeporte = solar.getPistadeporte(); float precio;

        // Si es dueño de todas las casillas del grupo, puede edificar.
        if (actualGrupo.esDuenhoGrupo(actual)) {
            // Si es dueño del grupo, puede empezar a construir.
            switch (partes[1]) {
                case "casa":
                    // Si hay 4 casas edificadas o si hay un hotel, no se pueden construir más casas.
                    if (numeroCasas >= 4){
                        consola.warning("Ya hay 4 casas construidas.");
                        return;
                    }
                    if (hayHotel == 1) {
                        consola.warning("No se pueden edificar más casas si ya hay un hotel.");
                        return;
                    }
                    // Se guardará como INT la cantidad de casas a comprar.
                    int cantidad = 0;
                    // Si se introdujeron 3 argumentos en el comando,
                    if (partes.length == 3) {
                        // El tercero será el número de casas. Con un catch se prepara el mensaje de error por si no
                        //      se introdujo un número. Con parseInt se convierte de String a Int.
                        try {
                            cantidad = Integer.parseInt(partes[2]);
                        } catch (NumberFormatException e) {
                            consola.warning("La cantidad debe ser un número entero entre 1 y 4.");
                        }
                        // Si no se especifica cantidad, se asume que se compra una sola casa.
                    } else if (partes.length == 2) {
                        cantidad = 1;
                    }
                    // Se revisa el número introducido. No pueden construirse más de 4 casas o pasar un número negativo.
                    if (partes.length == 3 || cantidad == 1) {
                        if (cantidad > 4 || cantidad <= 0) {
                            consola.warning("No puedes construir más de 4 casas en una casilla.");
                        } else {
                            // Se calculan la cantidad de casas disponibles para construir restando las casas que pretendemos
                            //      construir al máximo de cuatro. No podemos edificar más casas de las que hay disponibles.
                            int disponibles = 4-numeroCasas;
                            if (disponibles < cantidad) {
                                consola.warning("No puedes construir más de 4 casas en una casilla. Quedan " +
                                        disponibles + " espacios para construir casas en este solar.");
                            } else {
                                // El precio de las casas es el precio de la casa por la cantidad que compre.
                                precio = (cantidad * Valor.SOLAR_PRECIOS_CASA[actualCasillaPos]);
                                // Pero primero debe poder pagarlas.
                                if (actual.getFortuna() >= precio) {
                                    // Se le resta el valor de la casa en esa casilla, tantas veces como casas compre.
                                    actual.sumarFortuna(-precio);
                                    actual.sumarDineroInvertido(precio);
                                    // Se actualiza el número de casas.
                                    for (int i = 0; i < cantidad; i++){
                                        solar.edificar("Casa");
                                    }
                                    // Una vez se añade la casa, se recalcula el alquiler.
                                    solar.actualizarAlquiler();
                                    // Por cosmética, se imprime un mensaje dependiendo de si se compra una casa o varias.
                                    if (cantidad == 1) {
                                        consola.imprimir("Se ha edificado una casa en " + actualCasilla.getNombre() +
                                                ". La " + "fortuna de " + actual.getNombre() + " se reduce en " + precio + "€.");
                                    } else {
                                        consola.imprimir("Se han edificado " + cantidad + " casas en " +
                                                actualCasilla.getNombre() + ". La fortuna de " + actual.getNombre() +
                                                " se reduce en " + precio + "€.");
                                    }
                                } else {
                                    consola.warning("Dinero insuficiente.");
                                }
                            }
                        }
                    }
                    break;
                case "hotel":
                    // Aquí no puede admitir una cantidad (no serviría de nada).
                    if (partes.length > 2){
                        consola.error("edificar casa [<cantidad>]|hotel|piscina|pistadeporte");
                        return;
                    }
                    // Si ya hay hotel, o si no hay 4 casas, no se puede construir un hotel.
                    if (hayHotel == 1){
                        consola.warning("Ya se ha construido un hotel en esta casilla.");
                        return;
                    }
                    if (numeroCasas != 4){
                        consola.warning("Debes tener 4 casas para construir un hotel.");
                        return;
                    }
                    // El precio de las casas es el precio de la casa por la cantidad que compre.
                    precio = (Valor.SOLAR_PRECIOS_HOTEL[actualCasillaPos]);
                    // Pero primero debe poder pagarlas.
                    if (actual.getFortuna() >= precio) {
                        // Se le resta el valor del hotel a la fortuna del jugador.
                        actual.sumarFortuna(-precio);
                        actual.sumarDineroInvertido(precio);
                        // Se actualiza la cantidad de hoteles.
                        solar.edificar("Hotel");
                        // Una vez se añade el hotel, se recalcula el alquiler.
                        solar.actualizarAlquiler();
                        // Se imprime el aviso de la compra.
                        consola.imprimir("Se ha edificado un hotel en " + actualCasilla.getNombre() + ". La " +
                                "fortuna de " + actual.getNombre() + " se reduce en " + precio + "€.");
                    } else {
                        consola.warning("Dinero insuficiente.");
                    }
                    break;
                case "piscina":
                    // Aquí no puede admitir una cantidad (no serviría de nada).
                    if (partes.length > 2) {
                        consola.error("edificar casa [<cantidad>]|hotel|piscina|pistadeporte");
                        return;
                    }
                    if (hayHotel == 0) {
                        consola.warning("No se puede edificar una piscina, ya que no se dispone de un hotel."
                               );
                        return;
                    }
                    if (hayPiscina == 1) {
                        consola.warning("Ya se dispone de una piscina.");
                        return;
                    }
                    // El precio de las casas es el precio de la casa por la cantidad que compre.
                    precio = (Valor.SOLAR_PRECIOS_PISCINA[actualCasillaPos]);
                    // Pero primero debe poder pagarlas.
                    if (actual.getFortuna() >= precio) {
                        // Se le resta el valor de la casa en esa casilla, tantas veces como casas compre.
                        actual.sumarFortuna(-precio);
                        actual.sumarDineroInvertido(precio);
                        // Se actualiza el número de casas.
                        solar.edificar("piscina");
                        // Una vez se añade la piscina, se recalcula el alquiler.
                        solar.actualizarAlquiler();
                        // Se imprime el aviso de la compra.
                        consola.imprimir("Se ha edificado una piscina en " + actualCasilla.getNombre() + ". La " +
                                "fortuna de " + actual.getNombre() + " se reduce en " + precio + "€.");
                    }
                    break;
                case "pistadeporte":
                    // Aquí no puede admitir una cantidad (no serviría de nada).
                    if (partes.length > 2) {
                        consola.error("edificar casa [<cantidad>]|hotel|piscina|pistadeporte");
                        return;
                    }
                    if (hayHotel == 0) {
                        consola.warning("No se puede edificar una pista de deporte, ya que no se dispone de un hotel."
                               );
                        return;
                    }
                    if (hayPiscina == 0) {
                        consola.warning("No se puede edificar una pista de deporte, ya que no " +
                                "se dispone de una piscina.");
                        return;
                    }
                    if (hayPistadeporte == 1) {
                        consola.warning("Ya se dispone de una pista de deporte.");
                        return;
                    }
                    // El precio de las casas es el precio de la casa por la cantidad que compre.
                    precio = (Valor.SOLAR_PRECIOS_PISTADEPORTE[actualCasillaPos]);
                    // Pero primero debe poder pagarlas.
                    if (actual.getFortuna() >= precio) {
                        // Se le resta el valor de la casa en esa casilla, tantas veces como casas compre.
                        actual.sumarFortuna(-precio);
                        actual.sumarDineroInvertido(precio);
                        // Se actualiza el número de casas.
                        solar.edificar("pista de deporte");
                        // Una vez se añade la pista de deporte, se recalcula el alquiler.
                        solar.actualizarAlquiler();
                        // Se imprime el aviso de la compra.
                        consola.imprimir("Se ha edificado una pista de deporte en " + actualCasilla.getNombre() + ". La " +
                                "fortuna de " + actual.getNombre() + " se reduce en " + precio + "€.");
                    }
                    break;
                default:
                    consola.error("edificar casa [<cantidad>]|hotel|piscina|pistadeporte");
                    break;
            }
        } else {
            consola.warning("Debes ser dueño de todo el grupo para poder construir.");
        }
    }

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
    public void vender(String[] partes) throws MonopolyExcepcion{
        if (this.jugadores.isEmpty()) {
            consola.warning("Aún no hay jugadores en la partida.");
            return;
        }
        Jugador actual = getJugadorActual();

        String tipo = partes[1].toLowerCase();

        if (!tipo.equals("casa") && !tipo.equals("hotel")
                && !tipo.equals("piscina") && !tipo.equals("pistadeporte")) {
            consola.error("Tipo de edificio no válido: " + partes[1]);
            return;
        }

        // Casilla donde se vende
        String nombreCasilla = partes[2];
        Casilla cas = tablero.encontrar_casilla(nombreCasilla);

        // ¿Existe la casilla?
        if (cas == null) {
            consola.error("No existe la casilla " + nombreCasilla + ".");
            return;
        }
        // ¿Es un solar?
        if (!cas.getTipo().equals("Solar")) {
            consola.warning("Solo se pueden vender edificios en los solares.");
            return;
        }
        Solar casilla = (Solar) cas;
        if (casilla.getDuenho() != actual) {
            throw new NoPropietarioExcepcion("No se pueden vender " + tipo + "s en " + casilla.getNombre()
                    + ". Esta propiedad no pertenece a " + actual.getNombre() + ".");
        }
        int cantidad;
        try {
            cantidad = Integer.parseInt(partes[3]);
        } catch (NumberFormatException e) {
            consola.error("La cantidad debe ser un número: " + partes[3]);
            return;
        }

        // ¿La cantidad es mayor que 0?
        if (cantidad <= 0) {
            consola.warning("La cantidad debe ser mayor que 0.");
            return;
        }
        int disponibles = 0;     // cuántos hay en la casilla
        float precio = 0;        // precio de un edificio

        switch (tipo) {
            case "casa":
                disponibles = casilla.getCasas();
                precio = Valor.SOLAR_PRECIOS_CASA[casilla.getPosicion()];
                // 2. Los tres casos
                if (disponibles == 0) {
                    // no hay ninguna: avisar y salir
                    throw new SinEdificiosExcepcion("No hay casas en " + casilla.getNombre() + ".");

                } else if (cantidad <= disponibles) {
                    // hay suficientes: se venden las que pide
                    casilla.venderCasas(cantidad);
                    assert actual != null;
                    actual.sumarFortuna(precio * cantidad);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir(actual.getNombre() + " ha vendido " + cantidad + " casas en "
                            + casilla.getNombre() + ", recibiendo " + (long) (precio * cantidad)
                            + "€. En la propiedad quedan " + casilla.getCasas() + " casas.");


                } else {
                    // hay alguna, pero menos de las que pide: se venden las que hay
                    casilla.venderCasas(disponibles);
                    assert actual != null;
                    actual.sumarFortuna(precio * disponibles);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir("Solamente se puede vender " + disponibles + " casas, recibiendo "
                            + (long) (precio * disponibles) + "€.");

                }

                break;

            case "hotel":
                disponibles = casilla.getHotel();
                precio = Valor.SOLAR_PRECIOS_HOTEL[casilla.getPosicion()];

                if (casilla.getPiscina() > 0){
                    consola.warning("Hay piscinas en " + casilla.getNombre() + "por lo que no puedes vender.");
                    return;
                }

                if (disponibles == 0) {
                    // No hay hotel: avisar y salir
                    throw new SinEdificiosExcepcion("No hay hoteles en " + casilla.getNombre() + ".");

                } else if (cantidad <= disponibles) {
                    // Pide 1 y hay 1: se vende
                    casilla.venderHotel();
                    assert actual != null;
                    actual.sumarFortuna(precio);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir(actual.getNombre() + " ha vendido 1 hotel en "
                            + casilla.getNombre() + ", recibiendo " + (long) precio
                            + "€. En la propiedad quedan " + casilla.getHotel() + " hoteles.");

                } else {
                    // Pide más de 1, pero solo hay 1: se vende ese
                    casilla.venderHotel();
                    assert actual != null;
                    actual.sumarFortuna(precio);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir("Solamente se puede vender 1 hotel, recibiendo "
                            + (long) precio + "€.");
                }
                break;

            case "piscina":
                disponibles = casilla.getPiscina();
                precio = Valor.SOLAR_PRECIOS_PISCINA[casilla.getPosicion()];
                if (casilla.getPistadeporte() > 0){
                    consola.warning("Hay pistas de deporte en " + casilla.getNombre() + "por lo que no puedes vender.");
                    return;
                }

                if (disponibles == 0) {
                    // No hay piscina: avisar y salir
                    throw new SinEdificiosExcepcion("No hay piscinas en " + casilla.getNombre() + ".");

                } else if (cantidad <= disponibles) {
                    // Pide 1 y hay 1: se vende
                    casilla.venderPiscina();
                    assert actual != null;
                    actual.sumarFortuna(precio);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir(actual.getNombre() + " ha vendido 1 piscina en "
                            + casilla.getNombre() + ", recibiendo " + (long) precio + "€.");

                } else {
                    // Pide más de 1, pero solo hay 1: se vende esa
                    casilla.venderPiscina();
                    assert actual != null;
                    actual.sumarFortuna(precio);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir("Solamente se puede vender 1 piscina, recibiendo "
                            + (long) precio + "€.");
                }
                break;

            case "pistadeporte":
                disponibles = casilla.getPistadeporte();
                precio = Valor.SOLAR_PRECIOS_PISTADEPORTE[casilla.getPosicion()];

                if (disponibles == 0) {
                    // No hay pista de deporte: avisar y salir
                    throw new SinEdificiosExcepcion("No hay pistas de deporte en " + casilla.getNombre() + ".");

                } else if (cantidad <= disponibles) {
                    // Pide 1 y hay 1: se vende
                    casilla.venderPistadeporte();
                    assert actual != null;
                    actual.sumarFortuna(precio);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir(actual.getNombre() + " ha vendido 1 pista de deporte en "
                            + casilla.getNombre() + ", recibiendo " + (long) precio + "€.");

                } else {
                    // Pide más de 1, pero solo hay 1: se vende esa
                    casilla.venderPistadeporte();
                    assert actual != null;
                    actual.sumarFortuna(precio);
                    // Se recalcula el alquiler tras la venta.
                    casilla.actualizarAlquiler();
                    consola.imprimir("Solamente se puede vender 1 pista de deporte, recibiendo "
                            + (long) precio + "€.");
                }
                break;
        }

    }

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
    public void hipotecarPropiedad(String nombrecasilla, Jugador jugadoractual) {
        Casilla cas = this.tablero.encontrar_casilla(nombrecasilla);

        if(cas == null) {
            consola.warning("No existe dicha casilla.");
            return;
        }
        if (!(cas instanceof Solar casilla)) {
            consola.warning("No es una propiedad o no es hipotecable.");
            return;
        }
        if(casilla.getDuenho() != jugadoractual){
            consola.warning(jugadoractual.getNombre() + " no puede hipotecar " + casilla.getNombre() + ". " +
                    "Esta casilla no pertenece al jugador actual.");
            return;
        }
        if(casilla.estaHipotecada()){
            consola.warning("Esta casilla ya está hipotecada.");
            return;
        }
        if (casilla.tieneEdificios()) {
            consola.warning(jugadoractual.getNombre() + " no puede hipotecar " + casilla.getNombre() +
                    ". Se deben vender todos los edificios antes.");
            return;
        }
        casilla.setHipotecada(true);
        float sumaHipoteca = casilla.getValorHipoteca();

        if (casilla.getGrupo() != null) {
            String grupo = casilla.getGrupo().getNombreGrupo();
            consola.imprimir(jugadoractual.getNombre() + " recibe " + sumaHipoteca + "€ por la hipoteca de " +
                    casilla.getNombre() + ". No puede recibir alquileres ni edificar en el grupo " + grupo + ".");
        } else {
            consola.imprimir(jugadoractual.getNombre() + " recibe " + sumaHipoteca + "€ por la hipoteca de " +
                    casilla.getNombre() + ". No puede recibir alquileres de esta casilla.");
        }
        jugadoractual.sumarFortuna(sumaHipoteca);

    }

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
    public void mostrarEstadisticas(String nombreJugador) {
        Jugador j = buscarjugador(nombreJugador);
        if (j == null) {
            consola.warning("No existe ningún jugador con el nombre: " + nombreJugador);
            return;
        }
        consola.imprimir(j.obtenerEstadisticas());
    }
    /**
     * Intenta cobrar una cantidad al jugador. Si no tiene dinero suficiente, se lo
     * indica y no le cobra nada.
     *
     * @param actual   Jugador que tiene que pagar.
     * @param cantidad Cantidad que se le quiere cobrar.
     * @return {@code true} si se ha hecho el pago; {@code false} si no tenía dinero
     *         suficiente.
     */
    public boolean pagar(Jugador actual, float cantidad, Jugador acreedor, Propiedad deuda) {
        Casilla p = tablero.encontrar_casilla("Parking");
        Parking parking = (Parking) p;
        if (actual.getFortuna() < cantidad) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) cantidad
                    + "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");
            actual.sumaDeuda(cantidad,acreedor,deuda);
            return false;
        }
        actual.sumarFortuna(-cantidad);
        if (acreedor == null) {
            parking.sumarBote(cantidad);
        }
        else {
            acreedor.sumarFortuna(cantidad);
        }
        actual.sumarGastos(cantidad);
        return true;
    }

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
    //metodo para seleccionar la carta
    public void sacarCarta(Jugador j, String tipo){
        Carta carta;
        if (tipo.equals("Suerte")){
            // Siguiente carta del mazo de Suerte; después de la 7 vuelve a la 1
            if (numCartaSuerte == 7){
                numCartaSuerte = 0;
            }
            numCartaSuerte ++;
            carta = cartasSuerte.get(numCartaSuerte - 1);
        }
        else{
            // Siguiente carta del mazo de Comunidad; después de la 6 vuelve a la 1
            if (numCartaComunidad == 6){
                numCartaComunidad = 0;
            }
            numCartaComunidad ++;
            carta = cartasComunidad.get(numCartaComunidad - 1);
        }

        consola.imprimir(carta.getTexto());   // se muestra la carta
        carta.accion();
    }

    /**
     * Busca la primera casilla de transporte avanzando desde una casilla dada, y
     * da la vuelta al tablero si hace falta. Se usa en la carta de Suerte que manda
     * al transporte más cercano.
     *
     * @param desde Casilla desde la que se empieza a buscar.
     * @return La primera casilla de transporte que se encuentra.
     */
    public Casilla transporteMasCercano(Casilla desde) {
        int indice = desde.getPosicion() - 1;
        for (int i = 1; i <= 40; i++) {
            Casilla c = casillaEnIndice((indice + i) % 40);
            if (c.getTipo().equals("Transporte")) {
                return c;
            }
        }
        return desde;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    ////////////////////////////////////////// LISTADOS Y DESCRIPCIONES ////////////////////////////////////////////////

    /**
     * Ejecuta el comando {@code describir avatar <ID>}: muestra el identificador,
     * el tipo, la casilla en la que está y el jugador al que pertenece el avatar.
     *
     * @param ID Letra que identifica al avatar.
     */
    public void descAvatar(String ID) {
        Avatar a = buscarAvatar(ID);
        if (a == null) {
            consola.warning("No existe el avatar.");
            return;
        }
        consola.imprimir("{");
        consola.imprimir("  tipo: "+ a.getTipo());
        consola.imprimir("  lugar: "+ a.getLugar().getNombre());
        consola.imprimir("  jugador: "+ a.getJugador().getNombre());
        consola.imprimir("}");

    }

    /**
     * Ejecuta el comando {@code describir <casilla>}: muestra la información de la
     * casilla, con un formato distinto según su tipo. Las casillas de Suerte, Caja
     * de CajaComunidad e IrCarcel no se pueden describir.
     *
     * @param nombre Nombre de la casilla que se quiere describir.
     */
    public void descCasilla(String nombre) {
        Casilla c = tablero.encontrar_casilla(nombre);
        if (c == null) {
            consola.warning("No existe ninguna casilla con el nombre: " + nombre);
            return;
        }
        consola.imprimir(c.infoCasilla());
    }

    /**
     * Ejecuta el comando {@code describir jugador <nombre>}: muestra el nombre, el
     * avatar, la fortuna, las propiedades, las hipotecas y los edificios del jugador.
     *
     * @param partes Comando troceado por espacios: {@code partes[2]} es el nombre
     *               del jugador.
     */
    public void descJugador(String[] partes) {
        // Si la cantidad de parámetros introducidos es menor que 2, el comando no se introdujo correctamente.
        if (partes.length <= 2){
            consola.warning("No ha introducido el nombre del jugador.");
            return;
        }
        // De otro modo, se busca al jugador que tenga ese nombre.
        Jugador j = buscarjugador(partes[2]);
        // Si la función devuelve nulo, no hay jugador con ese nombre.
        if (j == null) {
            consola.warning("No existe el jugador.");
            return;
        }
        // Si existe, se imprimen por pantalla los atributos del jugador.
        consola.imprimir("{");
        consola.imprimir("  nombre: " + j.getNombre() + ",");
        consola.imprimir("  avatar: " + j.getAvatar().getId() + ",");
        consola.imprimir("  fortuna: " + (long) j.getFortuna() + ",");
        // Se itera sobre las casillas que tiene el jugador y se imprime su nombre.
        consola.imprimirNoNewLine("  propiedades: ");
        StringJoiner casillas = new StringJoiner(", ", "[", "]"); casillas.setEmptyValue("[ - ]");
        for (Casilla c : j.getPropiedades()) {
            casillas.add(c.getNombre());
        }
        consola.imprimir(casillas + ",");
        // Se itera sobre las propiedades del jugador, y si están hipotecadas, salen aquí.
        consola.imprimirNoNewLine("  hipotecas: ");
        StringJoiner hipotecas = new StringJoiner(", ", "[", "]"); hipotecas.setEmptyValue("[ - ]");
        for (Propiedad c : j.getPropiedades()) {
            if (c instanceof Solar s && s.estaHipotecada())
                hipotecas.add(c.getNombre());
        }
        consola.imprimir(hipotecas + ",");
        consola.imprimirNoNewLine("  edificios: ");
        // Hay que re-visitar las casillas que tiene el jugador, y para cada una imprimir los IDs de los edificios.
        StringJoiner edificios = new StringJoiner(", ", "[", "]"); edificios.setEmptyValue("[ - ]");
        for (Casilla c : j.getPropiedades()) {
            if (c instanceof Solar s){
                if (s.getCasas() > 0){
                    for (int i = 0; i < s.getCasas(); i++){
                        edificios.add(s.getIDCasa(i));
                    }
                }
                if (s.getHotel() > 0)
                    edificios.add(s.getIDHotel());
                if (s.getPiscina() > 0)
                    edificios.add(s.getIDpiscina());
                if (s.getPistadeporte() > 0)
                    edificios.add(s.getIDpistadeporte());
            }
        }
        consola.imprimir(String.valueOf(edificios));
        consola.imprimir("}");
    }

    /**
     * Ejecuta el comando {@code listar avatares}: muestra el identificador, el tipo,
     * la casilla y el jugador de cada avatar de la partida.
     */
    public void listarAvatares() {
        // Si no hay avatares, no hay nada que listar.
        if (avatares.isEmpty()) {
            consola.warning("No hay avatares en la partida.");
            return;
        }
        // Se recorre la lista de avatares imprimiendo los datos de cada uno.
        for (Avatar a : avatares) {
            consola.imprimir("{");
            consola.imprimir("  id: " + a.getId() + ",");
            consola.imprimir("  tipo: " + a.getTipo() + ",");
            consola.imprimir("  casilla: " + a.getLugar().getNombre() + ",");
            consola.imprimir("  jugador: " + a.getJugador().getNombre());
            consola.imprimir("}");
        }
    }

    /**
     * Ejecuta el comando {@code listar edificios [<color>]}: muestra todos los datos de todos los edificios construidos. Si
     * se especificó un grupo (color), se imprimirán solo los edificios en casillas de ese grupo.
     */
    public void listarEdificios(String[] partes) {
        // Si el comando tiene más de 3 argumentos, está mal.
        if (partes.length > 3){
            consola.error("listar jugadores|avatares|enventa|edificios [<color>]");
            return;
        }
        // En esta variable irá el nombre del color del grupo, si no se introdujo un argumento con color, será null.
        String color = null;
        // Si el color coincide con alguno, se asigna a otra variable y se sale del bucle. Si no
        if (partes.length == 3) {
            // Se recorren los posibles nombres de grupo, si coincide, se asigna ese nombre.
            for (int i = 0; i < Valor.colores.length; i++)
                if (partes[2].equalsIgnoreCase(Valor.colores[i])) {
                    color = partes[2];
                    break;
                }
            // Si tras esto, el color sigue siendo NULL (cuando, al ser 3 argumentos se supone que debería coincidir
            //      con algún color), se avisa de que el color es erróneo y se sale.
            if (color == null){
                consola.warning("No existe un grupo con ese color.");
            } else {
                int casasLibres = 0, hotelesLibres = 0, piscinasLibres = 0, pistadeportesLibres = 0;
                // Se recorren los cuatro lados del tablero.
                for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
                    // Para cada lado del tablero, se recorren sus casillas.
                    for (Casilla cas : lado) {
                        if (cas instanceof Solar c && c.getNumEdificios() == 0
                                && c.getGrupo().getNombreGrupo().equalsIgnoreCase(color)) {
                            consola.imprimir(c.getNombre() + ": Sin edificios.");
                            casasLibres += 4;
                            hotelesLibres += 1;
                            piscinasLibres += 1;
                            pistadeportesLibres += 1;
                        }
                        if (cas instanceof Solar c && c.getNumEdificios() > 0
                                && c.getGrupo().getNombreGrupo().equalsIgnoreCase(color)) {
                            consola.imprimir("{");
                            consola.imprimir("  propiedad: " + c.getNombre() + ",");
                            consola.imprimirNoNewLine("  hoteles: ");
                            if (c.getHotel() == 1)
                                consola.imprimir("[" + c.getIDHotel() + "],");
                            else
                                consola.imprimir("[ - ],");
                            consola.imprimirNoNewLine("  casas: ");
                            StringJoiner casas = new StringJoiner(", ", "[", "]");
                            casas.setEmptyValue("[ - ]");
                            for (int i = 0; i < c.getCasas(); i++) {
                                casas.add(c.getIDCasa(i));
                            }
                            consola.imprimir(String.valueOf(casas));
                            //
                            consola.imprimirNoNewLine("  piscinas: ");
                            if (c.getPiscina() == 1)
                                consola.imprimir("[" + c.getIDpiscina() + "],");
                            else
                                consola.imprimir("[ - ],");
                            consola.imprimirNoNewLine("  pistasDeDeporte: ");
                            //
                            if (c.getPistadeporte() == 1)
                                consola.imprimir("[" + c.getIDpistadeporte() + "],");
                            else
                                consola.imprimir("[ - ],");
                            consola.imprimir("  alquiler: " + c.getImpuesto());
                            consola.imprimir("},");
                            // Se evalúa la cantidad de sitios libres para edificaciones.
                            if (c.getCasas() >= 0 && c.getHotel() == 0){
                                casasLibres += 4 - c.getCasas();
                                hotelesLibres += 1;
                                piscinasLibres += 1;
                                pistadeportesLibres += 1;
                            }
                            else if (c.getHotel() == 1 && c.getPiscina() == 0 && c.getPistadeporte() == 0) {
                                piscinasLibres += 1;
                                pistadeportesLibres += 1;
                            }
                            else if (c.getHotel() == 1 && c.getPiscina() == 1 && c.getPistadeporte() == 0)
                                pistadeportesLibres += 1;
                        }
                    }
                }
                int libres = casasLibres+hotelesLibres+piscinasLibres+pistadeportesLibres;
                if (libres == 0)
                    consola.imprimir("No se pueden construir más edificios en este grupo.");
                else if (casasLibres > 0 && hotelesLibres > 0 && piscinasLibres > 0 && pistadeportesLibres > 0)
                    consola.imprimir("Se pueden construir " + casasLibres + " casa(s), " + hotelesLibres + " hotel(es), "
                            + piscinasLibres + " piscina(s) y " + pistadeportesLibres + " pista(s) de deporte.");
                else if (casasLibres == 0 && hotelesLibres > 0 && piscinasLibres > 0 && pistadeportesLibres > 0)
                    consola.imprimir("No se pueden construir más casas. Se pueden construir " + hotelesLibres + " hotel(es), "
                            + piscinasLibres + " piscina(s) y " + pistadeportesLibres + " pista(s) de deporte.");
                else if (casasLibres == 0 && hotelesLibres == 0 && piscinasLibres > 0 && pistadeportesLibres > 0)
                    consola.imprimir("No se pueden construir más casas ni hoteles. Se pueden construir " + piscinasLibres +
                            " piscina(s) y " + pistadeportesLibres + " pista(s) de deporte");
                else if (casasLibres == 0 && hotelesLibres == 0 && piscinasLibres == 0 && pistadeportesLibres > 0)
                    consola.imprimir("No se pueden construir más casas, hoteles ni piscinas. Se pueden construir "
                            + pistadeportesLibres + " pista(s) de deporte.");
                else
                    consola.error("Error al contabilizar edificios libres.");
            }
        // Si no se especifica color, el comando es listar edificios en general.
        } else {
            // Se recorren los cuatro lados del tablero.
            for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
                // Para cada lado del tablero, se recorren sus casillas.
                for (Casilla cas : lado) {
                    // Si la casilla es un solar, se imprimen sus edificios. Si se especifica un grupo, su color debe coincidir.
                    if (cas instanceof Solar c) {
                        // Se imprimen las casas de la casilla.
                        for (int i = 0; i < c.getCasas(); i++) {
                            consola.imprimir("{");
                            consola.imprimir("  id: " + c.getIDCasa(i) + ",");
                            consola.imprimir("  propietario: " + c.getDuenho().getNombre() + ",");
                            consola.imprimir("  casilla: " + c.getNombre() + ",");
                            consola.imprimir("  grupo: " + c.getGrupo().getNombreGrupo() + ",");
                            consola.imprimir("  coste: " + Valor.SOLAR_PRECIOS_CASA[c.getPosicion()]);
                            consola.imprimir("},");
                        }
                        // Se imprime el hotel.
                        for (int i = 0; i < c.getHotel(); i++) {
                            consola.imprimir("{");
                            consola.imprimir("  id: " + c.getIDHotel() + ",");
                            consola.imprimir("  propietario: " + c.getDuenho().getNombre() + ",");
                            consola.imprimir("  casilla: " + c.getNombre() + ",");
                            consola.imprimir("  grupo: " + c.getGrupo().getNombreGrupo() + ",");
                            consola.imprimir("  coste: " + Valor.SOLAR_PRECIOS_HOTEL[c.getPosicion()]);
                            consola.imprimir("},");
                        }
                        // Se imprime la piscina.
                        for (int i = 0; i < c.getPiscina(); i++) {
                            consola.imprimir("{");
                            consola.imprimir("  id: " + c.getIDpiscina() + ",");
                            consola.imprimir("  propietario: " + c.getDuenho().getNombre() + ",");
                            consola.imprimir("  casilla: " + c.getNombre() + ",");
                            consola.imprimir("  grupo: " + c.getGrupo().getNombreGrupo() + ",");
                            consola.imprimir("  coste: " + Valor.SOLAR_PRECIOS_PISCINA[c.getPosicion()]);
                            consola.imprimir("},");
                        }
                        // Se imprime la pista de deportes.
                        for (int i = 0; i < c.getPistadeporte(); i++) {
                            consola.imprimir("{");
                            consola.imprimir("  id: " + c.getIDpistadeporte() + ",");
                            consola.imprimir("  propietario: " + c.getDuenho().getNombre() + ",");
                            consola.imprimir("  casilla: " + c.getNombre() + ",");
                            consola.imprimir("  grupo: " + c.getGrupo().getNombreGrupo() + ",");
                            consola.imprimir("  coste: " + Valor.SOLAR_PRECIOS_PISTADEPORTE[c.getPosicion()]);
                            consola.imprimir("},");
                        }
                    }
                }
            }
        }
    }

    /**
     * Ejecuta el comando {@code listar jugadores}: muestra, para cada jugador, su
     * nombre, avatar, fortuna, propiedades, hipotecas y edificios.
     */
    public void listarJugadores() {
        if (jugadores.isEmpty()){
            consola.warning("No hay jugadores en la partida.");
            return;
        }
        for (int i = 0; i < jugadores.size(); i++){
            Jugador j = jugadores.get(i);

            consola.imprimir("{");
            consola.imprimir("  nombre: " + j.getNombre() + ",");
            consola.imprimir("  avatar: " + j.getAvatar().getId() + ",");
            consola.imprimir("  fortuna: " + (long) j.getFortuna() + ",");
            // Se itera sobre las casillas que tiene el jugador y se imprime su nombre.
            consola.imprimirNoNewLine("  propiedades: ");
            StringJoiner casillas = new StringJoiner(", ", "[", "]"); casillas.setEmptyValue("[ - ]");
            for (Casilla c : j.getPropiedades()) {
                casillas.add(c.getNombre());
            }
            consola.imprimir(casillas + ",");
            // Se itera sobre las propiedades del jugador, y si están hipotecadas, salen aquí.
            consola.imprimirNoNewLine("  hipotecas: ");
            StringJoiner hipotecas = new StringJoiner(", ", "[", "]"); hipotecas.setEmptyValue("[ - ]");
            for (Propiedad c : j.getPropiedades()) {
                if (c instanceof Solar s && s.estaHipotecada())
                    hipotecas.add(c.getNombre());
            }
            consola.imprimir(hipotecas + ",");
            consola.imprimirNoNewLine("  edificios: ");
            // Hay que re-visitar las casillas que tiene el jugador, y para cada una imprimir los IDs de los edificios.
            StringJoiner edificios = new StringJoiner(", ", "[", "]"); edificios.setEmptyValue("[ - ]");
            for (Casilla cas : j.getPropiedades()) {
                if (cas instanceof Solar c) {
                    if (c.getCasas() > 0) {
                        for (int w = 0; w < c.getCasas(); w++) {
                            edificios.add(c.getIDCasa(w));
                        }
                    }
                    if (c.getHotel() > 0)
                        edificios.add(c.getIDHotel());
                    if (c.getPiscina() > 0)
                        edificios.add(c.getIDpiscina());
                    if (c.getPistadeporte() > 0)
                        edificios.add(c.getIDpistadeporte());
                }
            }
            consola.imprimir(String.valueOf(edificios));
            if (jugadores.size()-1 == i){
                consola.imprimir("}");
            } else {
                consola.imprimir("},");
            }

        }
    }

    /**
     * Ejecuta el comando {@code listar enventa}: muestra los solares, transportes y
     * servicios que todavía pertenecen a la banca.
     */
    public void listarVenta() {
        boolean hayEnVenta = false;
        // Se recorren los cuatro lados del tablero y, dentro de cada uno, sus casillas.
        for (ArrayList<Casilla> lado : tablero.getPosiciones()) {
            for (Casilla cas : lado) {
                if (cas instanceof Propiedad c) {
                    // Solo se pueden comprar solares, transportes y servicios.
                    String tipo = c.getTipo();
                    boolean comprable = tipo.equals("Solar") || tipo.equals("Transporte") || tipo.equals("Servicios");
                    // Está en venta si es comprable y todavía es de la banca.
                    if (comprable && c.getDuenho() == banca) {
                        consola.imprimir(c.casEnVenta());
                        hayEnVenta = true;
                    }
                }
            }
        }
        if (!hayEnVenta) {
            consola.warning("No hay casillas en venta.");
        }
    }

    /**
     * Muestra las estadísticas de la partida: la casilla más rentable, el grupo
     * más rentable, la casilla en la que más veces han caído los avatares, el
     * jugador que más vueltas ha dado al tablero y el jugador en cabeza, que es
     * el que tiene más fortuna sumando su dinero y el valor de sus propiedades y
     * edificios. Corresponde al comando {@code estadisticas}, sin indicar jugador.
     */
    public void mostrarEstadisticasJuego() {
        String txtRentables = "";
        float maxRentable = -1;

        String txtFrecuentadas = "";
        int maxFrecuentada = -1;

        // 1 y 2. Casillas más rentables y más frecuentadas
        for (ArrayList<Casilla> paso : this.tablero.getPosiciones()) {
            for (Casilla cas : paso) {
                // Rentabilidad
                if (cas.getDineroGenerado() > maxRentable) {
                    maxRentable = cas.getDineroGenerado();
                    txtRentables = cas.getNombre();
                } else if (cas.getDineroGenerado() == maxRentable && maxRentable > 0) {
                    txtRentables += ", " + cas.getNombre();
                }

                // Frecuencia
                if (cas.getVecesVisitada() > maxFrecuentada) {
                    maxFrecuentada = cas.getVecesVisitada();
                    txtFrecuentadas = cas.getNombre();
                } else if (cas.getVecesVisitada() == maxFrecuentada && maxFrecuentada > 0) {
                    txtFrecuentadas += ", " + cas.getNombre();
                }
            }
        }

        // 3. Grupo más rentable (con empates)
        String txtGrupos = "";
        float maxGrupo = -1;
        for (Grupo g : this.tablero.getGrupos().values()) {
            if (g.getRentabilidadGrupo() > maxGrupo) {
                maxGrupo = g.getRentabilidadGrupo();
                txtGrupos = g.getNombreGrupo();
            } else if (g.getRentabilidadGrupo() == maxGrupo && maxGrupo > 0) {
                txtGrupos += ", " + g.getNombreGrupo();
            }
        }

        // 4. Jugador con más vueltas (con empates)
        String txtVueltas = "";
        int maxVueltas = -1;
        for (Jugador j : this.jugadores) {
            if (j.getVueltas() > maxVueltas) {
                maxVueltas = j.getVueltas();
                txtVueltas = j.getNombre();
            } else if (j.getVueltas() == maxVueltas) {
                txtVueltas += ", " + j.getNombre();
            }
        }

        // 5. Jugador en cabeza (uno solo)
        Jugador jugador_cabeza = null;
        for (Jugador j : this.jugadores) {
            if (jugador_cabeza == null || j.getFortunaTotal() > jugador_cabeza.getFortunaTotal()) {
                jugador_cabeza = j;
            }
        }

        // Formato de salida
        consola.imprimir("{");
        consola.imprimir("  casilla mas rentable: " + txtRentables);
        consola.imprimir("  grupo mas rentable: " + txtGrupos);
        consola.imprimir("  casilla mas frecuentada: " + txtFrecuentadas);
        consola.imprimir("  jugador mas vueltas: " + txtVueltas);
        assert jugador_cabeza != null;
        consola.imprimir("  jugador en cabeza: " + jugador_cabeza.getNombre());
        consola.imprimir("}");
    }

    /**
     * Propone un trato a otro jugador. Corresponde al comando
     * {@code trato <jugador>: cambiar (<oferta>, <demanda>)}.
     *
     * @param partes Comando troceado por espacios.
     */
    public void proponerTrato(String partes[]) throws MonopolyExcepcion {
        Jugador actual = getJugadorActual();


        String nombreReceptor = partes[1].substring(0, partes[1].length() - 1);
        Jugador receptor = buscarjugador(nombreReceptor);
        if (receptor == null || receptor == actual) {
            throw new TratoExcepcion("Jugador receptor no válido.");
        }

        // Juntar desde partes[3] en adelante
        String texto = "";
        for (int i = 3; i < partes.length; i++) {
            texto += partes[i] + " ";
        }

        // Quitar paréntesis y separar por la coma
        String[] mitades = texto.replace("(", "").replace(")", "").split(",");
        if (mitades.length != 2) {
            throw new ComandoInvalidoExcepcion("trato <jugador>: cambiar (<oferta>, <demanda>)");
        }

        String ladoOferta = mitades[0].trim(); //La funcion trim sirve para eliminar los espacios delante y detrás
        String ladoDemanda = mitades[1].trim();

        Propiedad propOfrecida = extraerPropiedad(ladoOferta);
        float dineroOfrecido = extraerDinero(ladoOferta);

        Propiedad propDeseada = extraerPropiedad(ladoDemanda);
        float dineroDeseado = extraerDinero(ladoDemanda);

        if (propOfrecida == null && propDeseada == null) {
            throw new TratoExcepcion("El trato debe incluir al menos una propiedad.");
        }

        // 3. Validar dueños, edificios y saldo (si algo falla, lanza la excepción)
        validarTrato(actual, receptor, propOfrecida, dineroOfrecido, propDeseada);

        // 4. Crear, guardar e imprimir el trato
        Trato nuevo = new Trato(actual, receptor, propOfrecida, dineroOfrecido, propDeseada, dineroDeseado);
        tratos.add(nuevo);
        consola.imprimir(receptor.getNombre() + ", ¿te doy " + nuevo.resumenOferta() + " y tú me das " + nuevo.resumenDemanda() + "?");
    }

    /**
     * Acepta un trato propuesto al jugador del turno. Corresponde al comando
     * {@code aceptar <idTrato>}.
     *
     * @param idTrato Identificador del trato.
     */
    public void aceptarTrato(String idTrato) throws MonopolyExcepcion {
        Jugador actual = getJugadorActual();
        Trato t = buscarTrato(idTrato);
        if (t == null || t.getReceptor() != actual) {
            throw new TratoExcepcion("Trato no encontrado o no dirigido a ti.");
        }

        Jugador proponente = t.getProponente();
        // Se vuelve a validar, por si algo ha cambiado desde que se propuso
        validarTrato(proponente, actual, t.getPropOfrecida(), t.getDineroOfrecido(), t.getPropDeseada());
        if (actual.getFortuna() < t.getDineroDeseado()) {
            throw new TratoExcepcion(actual.getNombre() + " no tiene suficiente dinero.");
        }

        if (t.getPropOfrecida() != null) {
            proponente.eliminarPropiedad(t.getPropOfrecida());
            actual.anhadirPropiedad(t.getPropOfrecida());
            t.getPropOfrecida().setDuenho(actual);
        }
        if (t.getPropDeseada() != null) {
            actual.eliminarPropiedad(t.getPropDeseada());
            proponente.anhadirPropiedad(t.getPropDeseada());
            t.getPropDeseada().setDuenho(proponente);
        }
        proponente.sumarFortuna(t.getDineroDeseado() - t.getDineroOfrecido());
        actual.sumarFortuna(t.getDineroOfrecido() - t.getDineroDeseado());

        tratos.remove(t);
        consola.imprimir("Se ha aceptado el " + t.getId() + ".");
    }

    /**
     * Elimina un trato. Corresponde al comando {@code eliminar <idTrato>}.
     *
     * @param idTrato Identificador del trato.
     */
    public void eliminarTrato(String idTrato) throws MonopolyExcepcion {
        Jugador actual = getJugadorActual();
        Trato t = buscarTrato(idTrato);
        if (t == null || (t.getProponente() != actual)) {
            throw new TratoExcepcion("No puedes eliminar este trato.");
        }
        tratos.remove(t);
        consola.imprimir("Se ha eliminado el " + t.getId() + ".");
    }

    /**
     * Muestra los tratos propuestos al jugador del turno. Corresponde al comando {@code tratos}.
     */
    public void listarTratos() {
        Jugador actual = getJugadorActual();
        for (Trato t : tratos) {
            if (t.getProponente() != actual && t.getReceptor() == actual) consola.imprimir(t.toString());
        }
    }

    /**
     * Busca un trato.
     *
     * @param idTrato Identificador del trato.
     */
    private Trato buscarTrato(String idTrato) {
        for (Trato t : tratos) {
            if (t.getId().equalsIgnoreCase(idTrato)) return t;
        }
        return null;
    }

    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
    //////////////////////////////////////////// BÚSQUEDAS AUXILIARES //////////////////////////////////////////////////

    /**
     * Busca un avatar de la partida a partir de su identificador.
     *
     * @param ID Letra que identifica al avatar.
     * @return El avatar con ese identificador, o {@code null} si no existe.
     */
    private Avatar buscarAvatar(String ID) {
        for(Avatar avatar: avatares){
            if(avatar.getId().equals(ID)){
                return avatar;
            }
        }
        return null;
    }

    /**
     * Busca un jugador de la partida a partir de su nombre.
     *
     * @param nombre_jugador Nombre del jugador, tal como se dio de alta.
     * @return El jugador con ese nombre, o {@code null} si no existe.
     */
    private Jugador buscarjugador(String nombre_jugador) {
        // Se itera sobre la lista de jugadores.
        for(Jugador jugador: jugadores){
            // Si la string coincide con el nombre de alguno, devuelve ese objeto.
            if(jugador.getNombre().equals(nombre_jugador)){
                return jugador;
            }
        }
        // Si no hay jugador con ese nombre, devuelve NULL.
        return null;
    }

    /**
     * Devuelve la casilla que ocupa un índice del tablero.
     * El índice empieza en 0, así que equivale a la posición de la casilla menos 1:
     * la Salida es el 0 y Solar22 el 39. Supone que cada lado del tablero está
     * guardado en orden de juego, empezando por su esquina.
     *
     * @param indice Índice de la casilla, entre 0 y 39.
     * @return La casilla que ocupa ese índice.
     */
    private Casilla casillaEnIndice(int indice) {
        return tablero.getPosiciones().get(indice / 10).get(indice % 10);
    }

    private int getEdificiosTotal(Jugador j) {
        int resultado = 0;
        for (ArrayList<Casilla> lado : tablero.getPosiciones())
            // Para cada lado del tablero, se recorren sus casillas.
            for (Casilla cas : lado)
                if (cas instanceof Solar c)
                    if (c.getDuenho().equals(j))
                        resultado += c.getNumEdificios();
        return resultado;
    }

    // ===== Getters y setters =====
    // Los usan las cartas para actuar sobre la partida.

    public Tablero getTablero() {
        return tablero;
    }

    public ArrayList<Jugador> getJugadores() {
        return jugadores;
    }

    public Jugador getBanca() {
        return banca;
    }

    public boolean isSolvente() {
        return solvente;
    }

    public void setSolvente(boolean solvente) {
        this.solvente = solvente;
    }


    private Propiedad extraerPropiedad(String lado) {
        String[] elementos = lado.split(" y ");
        for (String elem : elementos) {
            elem = elem.trim();
            Casilla c = tablero.encontrar_casilla(elem);
            if (c instanceof Propiedad p) {
                return p;
            }
        }
        return null;
    }

    private float extraerDinero(String lado) {
        String[] elementos = lado.split(" y ");
        for (String elem : elementos) {
            elem = elem.trim();
            try {
                return Float.parseFloat(elem);
            } catch (NumberFormatException ignored) {
            }
        }
        return 0f;
    }

    // Comprueba que el trato se puede hacer; si no, lanza una TratoExcepcion
    private void validarTrato(Jugador proponente, Jugador receptor, Propiedad pOfrecida, float dOfrecido, Propiedad pDeseada) throws MonopolyExcepcion {
        if (pOfrecida != null && (pOfrecida.getDuenho() != proponente || (pOfrecida instanceof Solar s && s.tieneEdificios()))) {
            throw new TratoExcepcion("No se puede realizar el trato: " + pOfrecida.getNombre() + " no pertenece a " + proponente.getNombre() + " o tiene edificios.");
        }
        if (pDeseada != null && (pDeseada.getDuenho() != receptor || (pDeseada instanceof Solar s && s.tieneEdificios()))) {
            throw new TratoExcepcion("No se puede realizar el trato: " + pDeseada.getNombre() + " no pertenece a " + receptor.getNombre() + " o tiene edificios.");
        }
        if (proponente.getFortuna() < dOfrecido) {
            throw new TratoExcepcion("No se puede realizar el trato: " + proponente.getNombre() + " no tiene suficiente dinero.");
        }
    }


    // Comando "ver tablero": imprime el tablero
    public void verTablero() {
        consola.tablero(tablero);
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
}



