package monopoly;

/**
 * Piscina construida en un solar. Solo puede haber una por solar, si se construyó un hotel en el mismo.
 */
public class Piscina extends Edificio {
    // El número diferenciador del último ID que se asignó a una piscina. Es importante que sea static para poder consultarlo a
    //      través de la clase.
    private static int ultimoId = 0;

    /**
     * Para cada piscina, su ID es "piscina-" y el próximo al último número usado en el ID, su solar es donde se construya, y el valor
     * y alquiler dependen de ese solar, así que se accede al array en Valor según la posición del solar.
     */
    public Piscina(Solar solar) {
        super("piscina-" + (++ultimoId),solar,
                Valor.SOLAR_PRECIOS_PISCINA[solar.getPosicion()],Valor.SOLAR_ALQUILERES_PISCINA[solar.getPosicion()]);
    }
    @Override
    public String getTipo() {
        return "piscina";
    }
}
