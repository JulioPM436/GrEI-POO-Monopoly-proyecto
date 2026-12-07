package monopoly;

/**
 * Casa construida en un solar. Se pueden tener hasta cuatro por solar, solo si se es propietario de todos los solares del grupo
 * al que pertenece ese solar.
 */
public class Casa extends Edificio {
    // El número diferenciador del último ID que se asignó a una casa. Es importante que sea static para poder consultarlo a
    //      través de la clase.
    private static int ultimoId = 0;

    /**
     * Para cada casa, su ID es "casa-" y el próximo al último número usado en el ID, su solar es donde se construya, y el valor
     * y alquiler dependen de ese solar, así que se accede al array en Valor según la posición del solar.
     */
    public Casa(Solar solar) {
        super("casa-" + (++ultimoId),solar,
                Valor.SOLAR_PRECIOS_CASA[solar.getPosicion()],Valor.SOLAR_ALQUILERES_CASA[solar.getPosicion()]);
    }
    @Override
    public String getTipo() {
        return "casa";
    }
}
