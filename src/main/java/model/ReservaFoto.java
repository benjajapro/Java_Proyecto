package model;

public abstract class ReservaFoto implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantSesiones;
    private String estado;
    private Cliente cliente;

    public ReservaFoto(String codigo, String descripcion, int cantSesiones, String estado, Cliente cliente) {
        setCodigo(codigo);
        setDescripcion(descripcion);
        setCantSesiones(cantSesiones);
        setEstado(estado);
        setCliente(cliente); // validados
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("FOT-\\d{4}")){
            throw new IllegalArgumentException("Código debe tener formato FOT-XXXX");
        }
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()){
            throw new IllegalArgumentException("Descripcion no debe estar vacia");
        }
        this.descripcion = descripcion.trim(); // validación descripción
    }

    public int getCantSesiones() {
        return cantSesiones;
    }

    public void setCantSesiones(int cantSesiones) {
        if (cantSesiones < 1 || cantSesiones > 100){
            throw new IllegalArgumentException("Sesiones debe estar entre 1 y 100");
        }
        this.cantSesiones = cantSesiones; // validación sesiones
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Estado no puede venir vacio");
        }
        String limpio = estado.trim();
        if (limpio.equalsIgnoreCase("Pendiente")) {
            this.estado = "Pendiente";
        } else if (limpio.equalsIgnoreCase("En proceso")) {
            this.estado = "En proceso";
        } else if (limpio.equalsIgnoreCase("Finalizada")) {
            this.estado = "Finalizada";
        } else {
            throw new IllegalArgumentException("Estado debe ser Pendiente, En proceso o Finalizada");
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no puede estar vacio");
        }
        this.cliente = cliente; // validación cliente
    }

    public abstract int calcularValor();

    public abstract String getTipo();

}
