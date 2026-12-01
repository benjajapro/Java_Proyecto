package model;

public class Producto extends ReservaFoto {
    private int cantProductos;
    private boolean requiereEdicion;

    public Producto(String codigo, String descripcion, int cantSesiones, String estado, Cliente cliente,
                    int cantProductos, boolean requiereEdicion) {
        super(codigo, descripcion, cantSesiones, estado, cliente);
        setCantProductos(cantProductos);
        setRequiereEdicion(requiereEdicion); // validados
    }

    public int getCantProductos(){
        return cantProductos;
    }
    public void setCantProductos(int cantProductos){
        if (cantProductos < 1){
            throw new IllegalArgumentException("Cantidad de productos debe ser almenos 1");
        }
        this.cantProductos = cantProductos; // validacion de cantProductos
    }
    public boolean isRequiereEdicion(){
        return requiereEdicion;
    }
    public void setRequiereEdicion(boolean requiereEdicion){
        this.requiereEdicion = requiereEdicion;
    }
    @Override
    public int calcularValor() {
        int basePorSesion = 40000;
        int costoProductos = cantProductos * 3500;
        int costoEdicion = requiereEdicion ? 20000 : 0;
        return (basePorSesion * getCantSesiones()) + costoProductos + costoEdicion;
    }
    @Override
    public String getTipo(){
        return "Producto";
    }
    @Override
    public String obtenerResumen(){
        String edicionTexto = requiereEdicion ? "Con Edicion" : "Sin edicion";
        return getCodigo() + " | Producto (" + cantProductos + " unid.," + edicionTexto + ") - Estado: " + getEstado();
    }
}
