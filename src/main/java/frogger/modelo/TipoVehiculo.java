package frogger.modelo;

/** Clases de vehículo, con su longitud en píxeles lógicos. */
public enum TipoVehiculo {
    DEPORTIVO(66),
    BERLINA(70),
    TAXI(70),
    CAMION(122);

    static final int LARGO_MAXIMO = 122;

    private final int largo;

    TipoVehiculo(int largo) {
        this.largo = largo;
    }

    public int largo() {
        return largo;
    }
}
