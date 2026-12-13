package monopoly;
import partida.*;
import java.util.ArrayList;
import static monopoly.Juego.consola;

public class Solar extends Propiedad {
    private float hipoteca; //Valor otorgado por hipotecar una casilla.
    private boolean hipotecada;
    private Grupo grupo;



    // Listas con los IDs de los edificios (se crean vacías en todas las casillas)
    private ArrayList<Casa> casas = new ArrayList<>();
    private ArrayList<Hotel> hotel = new ArrayList<>();
    private ArrayList<Piscina> piscina = new ArrayList<>();
    private ArrayList<PistaDeporte> pistadeporte = new ArrayList<>();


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
        super(nombre, posicion, valor, duenho, impuesto);
        this.hipotecada = false;
        this.hipoteca = valor / 2.0f;
    }



    @Override
    public String getTipo() {
        return "Solar";
    }
    @Override
    public String infoCasilla() {
        StringBuilder info = new StringBuilder("{\n" + "  nombre: " + this.getNombre() + "\n" + "  tipo: " + this.getTipo() + "\n");
        if (this.getDuenho() != null) {
            info.append("  propietario: ").append(this.getDuenho().getNombre()).append("\n").append("  valor: ").append(this.getValor()).
                    append("€\n");
        }
        info.append("  grupo: ").append(this.grupo.getNombreGrupo()).append("\n");
        info.append("  alquiler: ").append(Valor.SOLAR_ALQUILERES[this.getPosicion()]).append("€\n");
        info.append("  valor hotel: ").append(Valor.SOLAR_PRECIOS_HOTEL[this.getPosicion()]).append("€\n");
        info.append("  valor casa: ").append(Valor.SOLAR_PRECIOS_CASA[this.getPosicion()]).append("€\n");
        info.append("  valor piscina: ").append(Valor.SOLAR_PRECIOS_PISCINA[this.getPosicion()]).append("€\n");
        info.append("  valor pista de deporte: ").append(Valor.SOLAR_PRECIOS_PISTADEPORTE[this.getPosicion()]).append("€\n");
        info.append("  alquiler casa: ").append(Valor.SOLAR_ALQUILERES_CASA[this.getPosicion()]).append("€\n");
        info.append("  alquiler hotel: ").append((long) Valor.SOLAR_ALQUILERES_HOTEL[this.getPosicion()]).append("€\n");
        info.append("  alquiler piscina: ").append(Valor.SOLAR_ALQUILERES_PISCINA[this.getPosicion()]).append("€\n");
        info.append("  alquiler pista de deporte: ").append(Valor.SOLAR_ALQUILERES_PISTADEPORTE[this.getPosicion()])
                .append("€\n").append("}");
        return info.toString();
    }
    public boolean estaHipotecada() {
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
                || perteneceAJugador(actual) || this.estaHipotecada()) {
            return true;
        }
        if (this.getAvatares().isEmpty()) {
            return true;
        }
        float alquiler = getImpuesto();
        if (getGrupo().esDuenhoGrupo(getDuenho()) && this.getNumEdificios() == 0) {
            alquiler = alquiler * 2;
        }
        // ¿Puede pagar?
        if (actual.getFortuna() < alquiler) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) alquiler
                    + "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");

            return false;
        }
        //Paga
        actual.sumarFortuna(-alquiler);
        actual.sumarPagoDeAlquileres(alquiler);//Estadística
        actual.sumarGastos(alquiler);
        getDuenho().sumarFortuna(alquiler);
        getDuenho().sumarCobroDeAlquileres(alquiler);
        this.sumarDineroGenerado(alquiler);
        consola.imprimir("Se han pagado " + (long) alquiler + "€ de alquiler a "
                + getDuenho().getNombre() + ".");
        return true;
    }

//    public void setCasa(String ID) {
//        this.casas.add(new Casa(this));
//    }

    public Grupo getGrupo() {
        return this.grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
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
            return this.casas.get(i).getId();
        else
            return null;
    }

//    public void setHotel(String ID) {
//        this.casas.clear();  // Se cambian las 4 casas por el hotel.
//        this.hotel.add(new Hotel(this));
//    }

    public void venderHotel(){
        if (!this.hotel.isEmpty())
            this.hotel.remove(0);
    }

    public int getHotel() {
        return this.hotel.size();
    }
    public String getIDHotel() {
        if (!this.hotel.isEmpty())
            return this.hotel.get(0).getId();
        else
            return null;
    }

//    public void setPiscina(String ID) {
//        this.piscina.add(new Piscina(this));
//    }

    public void venderPiscina(){
        if (!this.piscina.isEmpty())
            this.piscina.remove(0);
    }

    public int getPiscina() {
        return this.piscina.size();
    }

    public String getIDpiscina() {
        if (!this.piscina.isEmpty())
            return this.piscina.get(0).getId();
        else
            return null;
    }

//    public void setPistadeporte(String ID) {
//        this.pistadeporte.add(new PistaDeporte(this));
//    }

    public void venderPistadeporte(){
        if (!this.pistadeporte.isEmpty())
            this.pistadeporte.remove(0);
    }

    public int getPistadeporte() {
        return this.pistadeporte.size();
    }

    public String getIDpistadeporte() {
        return this.pistadeporte.get(0).getId();
    }

    public int getNumEdificios() {
        return getCasas() + getHotel() + getPiscina() + getPistadeporte();
    }

    public boolean tieneEdificios() {
        return getNumEdificios() > 0;
    }

    public void actualizarAlquiler() {
        float imp;
        if (getNumEdificios() > 0) {
            imp = getCasas()*Valor.SOLAR_ALQUILERES_CASA[this.getPosicion()]
                    +getHotel()*Valor.SOLAR_ALQUILERES_HOTEL[this.getPosicion()]+getPiscina()
                    *Valor.SOLAR_ALQUILERES_PISCINA[this.getPosicion()]
                    +getPistadeporte()*Valor.SOLAR_ALQUILERES_PISTADEPORTE[this.getPosicion()];
            this.setImpuesto(imp);
        }
        else {
            imp = Valor.SOLAR_ALQUILERES[this.getPosicion()];
            this.setImpuesto(imp);
        }
    }

    public float getValorEdificios(){
        float valor_total = 0;
        valor_total += this.getCasas()*Valor.SOLAR_PRECIOS_CASA[this.getPosicion()];
        valor_total += this.getHotel()*Valor.SOLAR_PRECIOS_HOTEL[this.getPosicion()];
        valor_total += this.getPiscina()*Valor.SOLAR_PRECIOS_PISCINA[this.getPosicion()];
        valor_total += this.getPistadeporte()*Valor.SOLAR_PRECIOS_PISTADEPORTE[this.getPosicion()];
        return valor_total;
    }

    public void destruirEdificios() {
        this.casas.clear();
        this.hotel.clear();
        this.piscina.clear();
        this.pistadeporte.clear();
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
        consola.imprimir(getDuenho().getNombre() + " recibe " + (long) this.hipoteca
                + "€ por la hipoteca de " + this.getNombre() + ".");
    }

    @Override
    public float valor() {
        return this.getValor() + this.getValorEdificios();
    }

    public void edificar(String tipoEdificio) {
        if (tipoEdificio.equalsIgnoreCase("casa")) {
            this.casas.add(new Casa(this));;
        }
        else if (tipoEdificio.equalsIgnoreCase("hotel")) {
            this.casas.clear();  // Se cambian las 4 casas por el hotel.
            this.hotel.add(new Hotel(this));
        }
        else if (tipoEdificio.equalsIgnoreCase("piscina")) {
            this.piscina.add(new Piscina(this));
        }
        else if (tipoEdificio.equalsIgnoreCase("pista de deporte")) {
            this.pistadeporte.add(new PistaDeporte(this));
        } else {
            consola.error("Tipo de edificio incorrecto. No se edifica nada.");
        }
    }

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
    @Override
    public boolean evaluarCasilla(Jugador actual, Jugador banca, int tirada, Parking parking) {
        // Sin dueño (es de la banca) o es suya: no paga nada; o está hipotecada
        if (this.getDuenho() == banca || this.getDuenho() == actual || this.estaHipotecada()) {
            return true;
        }
        float alquiler = this.getImpuesto();
        if (grupo.esDuenhoGrupo(this.getDuenho()) && this.getNumEdificios() == 0) {
            alquiler = this.getImpuesto() * 2;
        }
        // ¿Puede pagar?
        if (actual.getFortuna() < alquiler) {
            consola.warning(actual.getNombre() + " no puede pagar " + (long) alquiler
                    + "€. Debe hipotecar alguna propiedad o declararse en bancarrota.");
            actual.sumaDeuda(alquiler,this.getDuenho(),this);
            return false;
        }
        //Paga
        actual.sumarFortuna(-alquiler);
        actual.sumarPagoDeAlquileres(alquiler);//Estadística
        actual.sumarGastos(alquiler);
        this.getDuenho().sumarFortuna(alquiler);
        this.getDuenho().sumarCobroDeAlquileres(alquiler);
        this.sumarDineroGenerado(alquiler);
        consola.imprimir("Se han pagado " + (long) alquiler + "€ de alquiler a " + this.getDuenho().getNombre() + ".");
        return true;
    }
}
