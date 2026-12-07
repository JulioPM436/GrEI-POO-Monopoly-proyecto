package monopoly;

/**
 * Pista de deporte construida en un solar. Solo puede haber una por solar, si se construyó un hotel y una piscina en el mismo.
 */
public class PistaDeporte extends Edificio {
    // El número diferenciador del último ID que se asignó a una pista de deporte. Es importante que sea static para poder consultarlo a
    //      través de la clase.
    private static int ultimoId = 0;

    /**
     * Para cada pista de deporte, su ID es "pistadeporte-" y el próximo al último número usado en el ID, su solar es donde se construya,
     * el valor y alquiler dependen de ese solar, así que se accede al array en Valor según la posición del solar.
     */
    public PistaDeporte(Solar solar) {
        super("pistadeporte-" + (++ultimoId),solar,
                Valor.SOLAR_PRECIOS_PISTADEPORTE[solar.getPosicion()],Valor.SOLAR_ALQUILERES_PISTADEPORTE[solar.getPosicion()]);
    }
    @Override
    public String getTipo() {
        return "pista de deporte";
    }
}
