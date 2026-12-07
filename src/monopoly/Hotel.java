package monopoly;

/**
 * Hotel construido en un solar. Solo puede haber uno por solar, si se han construido 4 casas, las cuales serán reemplazadas
 * por el hotel.
 */
public class Hotel extends Edificio {
    // El número diferenciador del último ID que se asignó a un hotel. Es importante que sea static para poder consultarlo a
    //      través de la clase.
    private static int ultimoId = 0;

    /**
     * Para cada hotel, su ID es "hotel-" y el próximo al último número usado en el ID, su solar es donde se construya, y el valor
     * y alquiler dependen de ese solar, así que se accede al array en Valor según la posición del solar.
     */
    public Hotel(Solar solar) {
        super("hotel-" + (++ultimoId),solar,
                Valor.SOLAR_PRECIOS_HOTEL[solar.getPosicion()],Valor.SOLAR_ALQUILERES_HOTEL[solar.getPosicion()]);
    }
    @Override
    public String getTipo() {
        return "hotel";
    }
}
