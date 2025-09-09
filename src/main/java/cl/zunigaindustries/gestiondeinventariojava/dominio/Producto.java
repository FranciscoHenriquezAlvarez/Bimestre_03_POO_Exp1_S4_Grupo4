package cl.zunigaindustries.gestiondeinventariojava.dominio;

public class Producto {
    private String codigo;
    private String nombre;
    private String descripcion;
    private double precio;
    private int cantidadStock;
    
    public Producto(String codigo, String nombre, String descripcion, double precio, int cantidadStock) {
        setCodigo(codigo);            // valida null/vacío
        setNombre(nombre);            // si luego quieres validar aquí, puedes
        setDescripcion(descripcion);  // idem
        setPrecio(precio);            // valida negativos
        setCantidadStock(cantidadStock); // valida negativos
    }
    
    // Getters y setters
    public String getCodigo() { return codigo; }
    
    public final void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código inválido");
        }
        this.codigo = codigo;
    }
    
    public String getNombre() { return nombre; }
    
    public final void setNombre(String nombre) { this.nombre = nombre; }
    
    public String getDescripcion() { return descripcion; }
    
    public final void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    
    public double getPrecio() { return precio; }
    
    public final void setPrecio(double precio) { 
        if (precio < 0) throw new IllegalArgumentException("El precio no puede ser negativo");
        this.precio = precio; }
    
    public int getCantidadStock() { return cantidadStock; }
    
    public final void setCantidadStock(int cantidadStock) { 
        if (cantidadStock < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        this.cantidadStock = cantidadStock; }
    
    public void actualizarPrecio(double nuevoPrecio) { setPrecio(nuevoPrecio); }
    
    public String obtenerDescripcionDetallada() {
        return "Código: " + codigo + 
               "\nNombre: " + nombre + 
               "\nDescripción: " + descripcion + 
               "\nPrecio: $" + precio + 
               "\nStock: " + cantidadStock;
    }
}