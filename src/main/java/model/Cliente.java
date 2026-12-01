package model;

public class Cliente {
    private String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo); // validados
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || !codigo.matches("ENT-\\d{4}")){
            throw new IllegalArgumentException("Código debe tener formato ENT-XXXX");
        }
        this.codigo = codigo; // Validación código y cambio a private para evitar modificarlo
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("Nombre no puede estar vacio");
        }
        this.nombre = nombre.trim(); // Validación de nombre
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank() || !correo.contains("@") || !correo.contains(".")) {
            throw new IllegalArgumentException("El correo no puede estar vacío y debe contener '@' y '.'");
        }
        this.correo = correo.trim(); // Validación de correo
    }

    @Override
    public String toString() {
        return getCodigo() + " - " + getNombre();
    }
}
