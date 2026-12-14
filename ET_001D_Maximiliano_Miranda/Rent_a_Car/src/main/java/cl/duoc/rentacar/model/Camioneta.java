package cl.duoc.rentacar.model;

public class Camioneta extends Vehiculo {

    public static final String TIPO = "Camioneta";
    private static final double VALOR_ELECTRICA = 48_000_000;
    private static final double VALOR_COMBUSTIBLE = 28_000_000;
    private static final double FACTOR_DIARIO = 0.002; // 0.2% diario del valor comercial

    private double capacidadCarga;

    public Camioneta(String patente, int anioFabricacion, boolean electrico, boolean todoTerreno, int diasArriendo, double capacidadCarga) {
        super(patente, anioFabricacion, electrico, todoTerreno, diasArriendo);
        setCapacidadCarga(capacidadCarga);
    }

    public double getCapacidadCarga() { return capacidadCarga; }
    public void setCapacidadCarga(double capacidadCarga) {
        if (capacidadCarga <= 0) {
            throw new IllegalArgumentException("La capacidad de carga debe ser mayor que cero.");
        }
        this.capacidadCarga = capacidadCarga;
    }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public double calcularTotalArriendo() {
        double valorBase = isElectrico() ? VALOR_ELECTRICA : VALOR_COMBUSTIBLE;
        double descuento = isElectrico() ? 0.10 : 0.20;
        double tarifaDiaria = valorBase * FACTOR_DIARIO;
        return (tarifaDiaria * getDiasArriendo()) * (1.0 - descuento);
    }
}