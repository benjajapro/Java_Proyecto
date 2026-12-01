package model;

public class Retrato extends ReservaFoto {
    private String locacion;
    private int cantPersona;

    public Retrato(String codigo, String descripcion, int cantSesiones, String estado, Cliente cliente, String locacion, int cantPersona){
        super(codigo,descripcion,cantSesiones,estado,cliente);
        setLocacion(locacion);
        setCantPersona(cantPersona); // validados
    }
    public String getLocacion(){
        return locacion;
    }
    public void setLocacion(String locacion){
        if (locacion == null || locacion.isBlank()){
           throw new IllegalArgumentException("Locación no puede estar vacia");
        }
        String limpio = locacion.trim();
        if (limpio.equalsIgnoreCase("Estudio")){
            this.locacion = "Estudio";
        } else if (limpio.equalsIgnoreCase("Exterior")){
            this.locacion = "Exterior";
        } else {
            throw new IllegalArgumentException("Locación debe ser Estudio o Exterior");
        }
    } // validación locación

    public int getCantPersona(){
        return cantPersona;
    }
    public void setCantPersona(int cantPersona){
        if (cantPersona < 1){
            throw new IllegalArgumentException("La cantidad de personas debe ser de almenos 1");
        }
        this.cantPersona = cantPersona; // validación cant personas
    }
    @Override
    public int calcularValor(){
        int basePorSesion = 45000;
        int extraPersona = (cantPersona > 2) ? (cantPersona - 2) * 5000 : 0;
        int extraExterior = "Exterior".equalsIgnoreCase(locacion)?15000 : 0;
        return (basePorSesion * getCantSesiones()) + extraPersona + extraExterior;
    }
    @Override
    public String getTipo() {
        return "Retrato";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " | Retrato (" + locacion + ", " + cantPersona + " pers.) - Estado: " + getEstado();
    }
}
