package monopoly;
import partida.*;
import java.util.ArrayList;
import static monopoly.Juego.consola;

public class Solar extends Propiedad{
    private float impuesto; //Cantidad a pagar por caer en la casilla: el alquiler en solares/servicios/transportes o impuestos.
    private float hipoteca; //Valor otorgado por hipotecar una casilla.
    private boolean hipotecada;



    // Listas con los IDs de los edificios (se crean vacías en todas las casillas)
    private ArrayList<String> casas = new ArrayList<>();
    private ArrayList<String> hotel = new ArrayList<>();
    private ArrayList<String> piscina = new ArrayList<>();
    private ArrayList<String> pistadeporte = new ArrayList<>();


    /**
     * Crea una casilla que se puede comprar guardando además su alquiler.
     * Se usa para los solares.
     *
     * @param nombre   Nombre de la casilla.
     * @param posicion Posición en el tablero, entre 1 y 40.
     * @param valor    Precio de compra.
     * @param duenho   Dueño inicial (la banca).
     * @param impuesto Alquiler que paga quien cae en la casilla.
     */
    public Solar(String nombre, int posicion, float valor, Jugador duenho, float impuesto) {
        super(nombre, posicion, valor, duenho);
        this.impuesto = impuesto;
        this.hipotecada = false;
        this.hipoteca = valor / 2.0f;
    }




    public boolean isHipotecada() {
        return this.hipotecada;
    }
    public void setHipoteca(float hipoteca) {
        this.hipoteca = hipoteca;
    }
    public float getHipoteca() {
        return hipoteca;
    }
    public void setHipotecada(boolean hipotecada) {
        this.hipotecada = hipotecada;
    }
    // Valor que recibe el jugador por hipotecarla
    public float getValorHipoteca() {
        return this.getValor() / 2.0f;
    }


    @Override
    public boolean alquiler(){
        //  o es suya: no paga nada; o está hipotecada
        Jugador actual = this.getAvatares().get(this.getAvatares().size() - 1).getJugador();

        if (getDuenho() == null || "Banca".equalsIgnoreCase(getDuenho().getNombre())
                || perteneceAJugador(actual) || this.isHipotecada()) {
            return true;
        }
        float alquiler = impuesto;
        if (this.getAvatares().isEmpty()) {
            return true;
        }
        alquiler = impuesto;
        if (getGrupo().esDuenhoGrupo(getDuenho()) && this.getNumEdificios() == 0) {
            alquiler = impuesto * 2;
        }
        // ¿Puede pagar?
        if (actual.getFortuna() < alquiler) {
            System.out.println(Valor.YELLOW + actual.getNombre() + " no puede pagar " + (long) alquiler
                    + "€. Debe hipotecar alguna propiedad o declararse en bancarrota." + Valor.RESET);

            return false;
        }
        //Paga
        actual.sumarFortuna(-alquiler);
        actual.sumarPagoDeAlquileres(alquiler);//Estadística
        actual.sumarGastos(alquiler);
        getDuenho().sumarFortuna(alquiler);
        getDuenho().sumarCobroDeAlquileres(alquiler);
        this.sumarDineroGenerado(alquiler);
        System.out.println("Se han pagado " + (long) alquiler + "€ de alquiler a "
                + getDuenho().getNombre() + ".");
        return true;
    }

    public void setCasa(String ID) {
        this.casas.add(ID);
    }

    public int getCasas() {

        return this.casas.size();
    }

    public void venderCasas(int i){
        if (i < 1)
            throw new IllegalArgumentException(Valor.RED + "venderCasas: i debe ser al menos 1 y es " + i + Valor.RESET);
        for (int j = 0; j < i && !this.casas.isEmpty(); j++)
            this.casas.remove(0);
    }

    public String getIDCasa(int i) {
        if (!this.casas.isEmpty())
            return this.casas.get(i);
        else
            return null;
    }

    public void setHotel(String ID) {
        this.casas.clear();  // Se cambian las 4 casas por el hotel.
        this.hotel.add(ID);
    }

    public void venderHotel(){
        if (!this.hotel.isEmpty())
            this.hotel.remove(0);
    }

    public int getHotel() {
        return this.hotel.size();
    }
    public String getIDHotel() {
        if (!this.hotel.isEmpty())
            return this.hotel.get(0);
        else
            return null;
    }

    public void setPiscina(String ID) {
        this.piscina.add(ID);
    }

    public void venderPiscina(){
        if (!this.piscina.isEmpty())
            this.piscina.remove(0);
    }

    public int getPiscina() {
        return this.piscina.size();
    }

    public String getIDpiscina() {
        if (!this.piscina.isEmpty())
            return this.piscina.get(0);
        else
            return null;
    }

    public void setPistadeporte(String ID) {
        this.pistadeporte.add(ID);
    }

    public void venderPistadeporte(){
        if (!this.pistadeporte.isEmpty())
            this.pistadeporte.remove(0);
    }

    public int getPistadeporte() {
        return this.pistadeporte.size();
    }

    public String getIDpistadeporte() {
        return this.pistadeporte.get(0);
    }

    public int getNumEdificios() {
        return getCasas() + getHotel() + getPiscina() + getPistadeporte();
    }

    public boolean tieneEdificios() {
        return getNumEdificios() > 0;
    }


    public void actualizarAlquiler() {
        if (getNumEdificios() > 0)
            this.impuesto = getCasas()*Valor.SOLAR_ALQUILERES_CASA[this.getPosicion()]
                    +getHotel()*Valor.SOLAR_ALQUILERES_HOTEL[this.getPosicion()]+getPiscina()*Valor.SOLAR_ALQUILERES_PISCINA[this.getPosicion()]
                    +getPistadeporte()*Valor.SOLAR_ALQUILERES_PISTADEPORTE[this.getPosicion()];
        else
            this.impuesto = Valor.SOLAR_ALQUILERES[this.getPosicion()];
    }

    public float getValorEdificios(){
        float valor_total = 0;
        valor_total += this.getCasas()*Valor.SOLAR_PRECIOS_CASA[this.getPosicion()];
        valor_total += this.getHotel()*Valor.SOLAR_PRECIOS_HOTEL[this.getPosicion()];
        valor_total += this.getPiscina()*Valor.SOLAR_PRECIOS_PISCINA[this.getPosicion()];
        valor_total += this.getPistadeporte()*Valor.SOLAR_PRECIOS_PISTADEPORTE[this.getPosicion()];
        return valor_total;
    }
    public void hipotecar() {
        if (this.hipotecada) {
            // Lanzar excepción: ya está hipotecada
            return;
        }
        if (this.tieneEdificios()) {
            // Lanzar excepción: no se puede hipotecar con edificios
            return;
        }
        this.hipotecada = true;
        getDuenho().sumarFortuna(this.hipoteca);
        Juego.consola.imprimir(getDuenho().getNombre() + " recibe " + (long) this.hipoteca
                + "€ por la hipoteca de " + this.getNombre() + ".");
    }

    @Override
    public float valor() {
        return this.getValor() + this.getValorEdificios();
    }

    public void edificar(String tipoEdificio) {
        // Lógicamente deben haber dos jugadores para empezar la partida.
        Jugador duenho = this.getDuenho();
        Grupo grupo = this.getGrupo();

        float precio;

        // No se puede edificar si alguna propiedad del grupo está hipotecada
        for (Casilla c : grupo.getMiembros()) {
            if (c.isHipotecada()) {
                System.out.println(Valor.YELLOW + "No se puede edificar: " + c.getNombre()
                        + " está hipotecada." + Valor.RESET);
                return;
            }
        }

        // Si es dueño de todas las casillas del grupo, puede edificar.
        if (grupo.esDuenhoGrupo(duenho)) {
            // Si es dueño del grupo, puede empezar a construir.
            switch (tipoEdificio) {
                case "casa":
                    // Si hay 4 casas edificadas o si hay un hotel, no se pueden construir más casas.
                    if (this.getCasas() >= 4){
                        System.out.println(Valor.YELLOW + "Ya hay 4 casas construidas." + Valor.RESET);
                        return;
                    }
                    if (getHotel() == 1) {
                        System.out.println(Valor.YELLOW + "No se pueden edificar más casas si ya hay un hotel." + Valor.RESET);
                        return;
                    }
                    // Se guardará como INT la cantidad de casas a comprar.
                    int cantidad = 1;
                    // Se revisa el número introducido. No pueden construirse más de 4 casas o pasar un número negativo.
                        // Se calculan la cantidad de casas disponibles para construir restando las casas que pretendemos
                        //      construir al máximo de cuatro. No podemos edificar más casas de las que hay disponibles.
                    int disponibles = 4-getCasas();
                    if (disponibles < cantidad) {
                        System.out.println(Valor.YELLOW + "No puedes construir más de 4 casas en una casilla. Quedan " +
                                disponibles + " espacios para construir casas en este solar." + Valor.RESET);
                    } else {
                        // El precio de las casas es el precio de la casa por la cantidad que compre.
                        precio = (cantidad * Valor.SOLAR_PRECIOS_CASA[getPosicion()]);
                        // Pero primero debe poder pagarlas.
                        if (duenho.getFortuna() >= precio) {
                            // Se le resta el valor de la casa en esa casilla, tantas veces como casas compre.
                            duenho.sumarFortuna(-precio);
                            duenho.sumarDineroInvertido(precio);
                            // Se actualiza el número de casas.
                            for (int i = 0; i < cantidad; i++){
                                this.setCasa("casa-" + (this.getCasas() + 1));
                            }
                            // Una vez se añade la casa, se recalcula el alquiler.
                            this.actualizarAlquiler();
                            // Por cosmética, se imprime un mensaje dependiendo de si se compra una casa o varias.
                            System.out.println("Se ha edificado una casa en " + this.getNombre() + ". La " +
                                    "fortuna de " + duenho.getNombre() + " se reduce en " + precio + "€.");

                        } else {
                            System.out.println(Valor.YELLOW + "Dinero insuficiente." + Valor.RESET);
                        }
                    }
                    break;
                case "hotel":

                    // Si ya hay hotel, o si no hay 4 casas, no se puede construir un hotel.
                    if (getHotel() == 1){
                        System.out.println(Valor.YELLOW + "Ya se ha construido un hotel en esta casilla." + Valor.RESET);
                        return;
                    }
                    if (getCasas() != 4){
                        System.out.println(Valor.YELLOW + "Debes tener 4 casas para construir un hotel." + Valor.RESET);
                        return;
                    }
                    // El precio de las casas es el precio de la casa por la cantidad que compre.
                    precio = (Valor.SOLAR_PRECIOS_HOTEL[getPosicion()]);
                    // Pero primero debe poder pagarlas.
                    if (duenho.getFortuna() >= precio) {
                        // Se le resta el valor del hotel a la fortuna del jugador.
                        duenho.sumarFortuna(-precio);
                        duenho.sumarDineroInvertido(precio);
                        // Se actualiza la cantidad de hoteles.
                        this.setHotel("hotel-1");
                        // Una vez se añade el hotel, se recalcula el alquiler.
                        this.actualizarAlquiler();
                        // Se imprime el aviso de la compra.
                        System.out.println("Se ha edificado un hotel en " + this.getNombre() + ". La " +
                                "fortuna de " + duenho.getNombre() + " se reduce en " + precio + "€.");
                    } else {
                        System.out.println(Valor.YELLOW + "Dinero insuficiente." + Valor.RESET);
                    }
                    break;
                case "piscina":
                    if (getHotel() == 0) {
                        System.out.println(Valor.YELLOW + "No se puede edificar una piscina, ya que no se dispone de un hotel."
                                + Valor.RESET);
                        return;
                    }
                    if (getPiscina() == 1) {
                        System.out.println(Valor.YELLOW + "Ya se dispone de una piscina." + Valor.RESET);
                        return;
                    }
                    // El precio de las casas es el precio de la casa por la cantidad que compre.
                    precio = (Valor.SOLAR_PRECIOS_PISCINA[getPosicion()]);
                    // Pero primero debe poder pagarlas.
                    if (duenho.getFortuna() >= precio) {
                        // Se le resta el valor de la casa en esa casilla, tantas veces como casas compre.
                        duenho.sumarFortuna(-precio);
                        duenho.sumarDineroInvertido(precio);
                        // Se actualiza el número de casas.
                        this.setPiscina("Piscina - 1");
                        // Una vez se añade la piscina, se recalcula el alquiler.
                        this.actualizarAlquiler();
                        // Se imprime el aviso de la compra.
                        System.out.println("Se ha edificado una piscina en " + this.getNombre() + ". La " +
                                "fortuna de " + duenho.getNombre() + " se reduce en " + precio + "€.");
                    }
                    break;
                case "pistadeporte":

                    if (getHotel() == 0) {
                        System.out.println(Valor.YELLOW + "No se puede edificar una pista de deporte, ya que no se dispone de un hotel."
                                + Valor.RESET);
                        return;
                    }
                    if (getPiscina() == 0) {
                        System.out.println(Valor.YELLOW + "No se puede edificar una pista de deporte, ya que no " +
                                "se dispone de una piscina." + Valor.RESET);
                        return;
                    }
                    if (getPistadeporte() == 1) {
                        System.out.println(Valor.YELLOW + "Ya se dispone de una pista de deporte." + Valor.RESET);
                        return;
                    }
                    // El precio de las casas es el precio de la casa por la cantidad que compre.
                    precio = (Valor.SOLAR_PRECIOS_PISTADEPORTE[getPosicion()]);
                    // Pero primero debe poder pagarlas.
                    if (duenho.getFortuna() >= precio) {
                        // Se le resta el valor de la casa en esa casilla, tantas veces como casas compre.
                        duenho.sumarFortuna(-precio);
                        duenho.sumarDineroInvertido(precio);
                        // Se actualiza el número de casas.
                        this.setPistadeporte("Pista_deporte");
                        // Una vez se añade la pista de deporte, se recalcula el alquiler.
                        this.actualizarAlquiler();
                        // Se imprime el aviso de la compra.
                        System.out.println("Se ha edificado una pista de deporte en " + this.getNombre() + ". La " +
                                "fortuna de " + duenho.getNombre() + " se reduce en " + precio + "€.");
                    }
                    break;
                default:
                    System.out.println(Valor.ERROR_USO + "edificar casa [<cantidad>]|hotel|piscina|pistadeporte");
                    break;
            }
        } else {
            System.out.println(Valor.YELLOW + "Debes ser dueño de todo el grupo para poder construir." + Valor.RESET);
        }
    }
}

