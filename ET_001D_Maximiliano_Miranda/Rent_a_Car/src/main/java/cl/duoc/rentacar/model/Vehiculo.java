package cl.duoc.rentacar.model;

public abstract class Vehiculo {
    private int id;
    private String patente;
    private int anioFabricacion;
    private boolean electrico;
    private boolean todoTerreno;
    private int diasArriendo;

    protected Vehiculo(String patente, int anioFabricacion, boolean electrico, boolean todoTerreno, int diasArriendo){
        setPatente(patente);
        setAnioFabricacion(anioFabricacion);
        this.electrico = electrico;
        this.todoTerreno = todoTerreno;
        setDiasArriendo(diasArriendo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id){
        if (id < 0) throw new IllegalArgumentException("EL ID no puede ser negativo.");
        this.id = id;
    }

    public String getPatente(){
        return patente;
    }

    public void setPatente(String patente){
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("La patente no puede estar vacía.");
        }
        this.patente = patente;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion){
        if (anioFabricacion < 2000 || anioFabricacion > 2026){
            throw new IllegalArgumentException("El año debe estar entre 2000 y 2026.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public boolean isElectrico(){
        return electrico;
    }

    public void setElectrico(boolean electrico){
        this.electrico = electrico;
    }

    public boolean isTodoTerreno(){
        return todoTerreno;
    }

    public void setTodoTerreno(boolean todoTerreno){
        this.todoTerreno = todoTerreno;
    }

    public int getDiasArriendo(){
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo){
        if (diasArriendo < 1 || diasArriendo > 30){
            throw new IllegalArgumentException("Los días de arriendo debe ser entre 1 a 30 días.");
        }
        this.diasArriendo = diasArriendo;
    }

    public abstract String getTipo();
    public abstract double calcularTotalArriendo();
}
