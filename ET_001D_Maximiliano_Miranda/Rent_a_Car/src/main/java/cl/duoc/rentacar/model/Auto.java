package cl.duoc.rentacar.model;

public class Auto extends Vehiculo implements ConSeguroAdicional {

    public static final String TIPO = "Auto";
    private static final double VALOR_ELECTRICO = 30_000_000;
    private static final double VALOR_COMBUSTIBLE = 16_000_000;
    private static final double FACTOR_DIARIO = 0.002; // 0.2% diario del valor comercial

    private boolean seguroAdicional;

    public Auto(String patente, int anioFabricacion, boolean electrico, boolean todoTerreno, int diasArriendo, boolean seguroAdicional) {
        super(patente, anioFabricacion, electrico, todoTerreno, diasArriendo);
        this.seguroAdicional = seguroAdicional;
    }

    @Override
    public boolean isSeguroAdicional() { return seguroAdicional; }

    @Override
    public void setSeguroAdicional(boolean seguroAdicional) { this.seguroAdicional = seguroAdicional; }

    @Override
    public String getTipo() { return TIPO; }

    @Override
    public double calcularTotalArriendo() {
        double valorBase = isElectrico() ? VALOR_ELECTRICO : VALOR_COMBUSTIBLE;
        double descuento = isElectrico() ? 0.15 : 0.10;
        double tarifaDiaria = valorBase * FACTOR_DIARIO;
        return (tarifaDiaria * getDiasArriendo()) * (1.0 - descuento);
    }
}