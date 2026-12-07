package monopoly;
import static monopoly.Juego.consola;

/**
 * Edificio construido en un solar.
 * Es la raíz de la jerarquía de edificios: guarda lo que tienen todos
 * (identificador, solar, coste y alquiler). Cada subclase pone los valores de su
 * tipo y lleva su propio contador de identificadores. El propietario, la casilla
 * y el grupo no se guardan: se sacan del solar, así que si el solar cambia de
 * dueño, sus edificios cambian con él.
 */
public abstract class Edificio {
    // El ID del edificio, es una string tipo: "casa-15", "hotel-7".
    private String id;
    // La casilla (solar) a la que pertenece.
    private Casilla solar;
    // El precio del edificio. Están definidos en la clase Valor.
    private float coste;
    // Al igual que el precio, definidos en la clase valor, según la posición de la casilla.
    private float alquiler;

    /**
     * Inicializa la parte común de un edificio. Lo llaman las subclases con
     * {@code super(...)}, pasando los valores de su tipo.
     *
     * @param id       Identificador del edificio, por ejemplo {@code casa-3}.
     * @param solar    Solar en el que se construye.
     * @param coste    Precio de construcción.
     * @param alquiler Cantidad que suma al alquiler del solar.
     */
    protected Edificio(String id, Solar solar, float coste, float alquiler) {
        this.id = id;
        this.solar = solar;
        this.coste = coste;
        this.alquiler = alquiler;
    }

    /**
     * Devuelve el tipo de edificio, para los mensajes: casa, hotel, piscina o
     * pista de deporte.
     *
     * @return Nombre del tipo de edificio.
     */
    public abstract String getTipo();

    /* Getters y métodos. No hay setters porque esta información se asigna al crear el objeto no debe modificarse. */
    public String getId() {
        return this.id;
    }
    public Casilla getSolar() {
        return this.solar;
    }
    public float getCoste() {
        return this.coste;
    }
    public float getAlquiler() {
        return this.alquiler;
    }

    /**
     * Devuelve la información del edificio para el comando
     * {@code listar edificios}: su identificador, el propietario, la casilla y el
     * grupo en los que está, y su coste.
     *
     * @return Texto con la información del edificio.
     */
    @Override
    public String toString() {
        String datos = "{\n";
        datos += "  id: " + this.id + ",\n";
        datos += "  propietario: " + this.solar.getDuenho() + ",\n";
        datos += "  solar: " + this.solar.getNombre() + ",\n";
        datos += "  coste: " + this.coste + ",\n";
        datos += "  alquiler: " + this.alquiler + "\n}\n";
        return datos;
    }
}
