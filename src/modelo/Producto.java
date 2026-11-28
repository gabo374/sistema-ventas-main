package modelo;

/**
 * Modelo de datos para un Producto del catálogo Live.
 * Migrado desde SistemaVentasEnVivio → paquete modelo
 */
public class Producto {

    private int idProducto;
    private String codigo;
    private String nombre;
    private double precio;
    private int stock;

    public Producto() {}

    public Producto(int idProducto, String codigo, String nombre,
                    double precio, int stock) {
        this.idProducto = idProducto;
        this.codigo     = codigo;
        this.nombre     = nombre;
        this.precio     = precio;
        this.stock      = stock;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────
    public int getIdProducto()          { return idProducto; }
    public void setIdProducto(int v)    { this.idProducto = v; }

    public String getCodigo()           { return codigo; }
    public void setCodigo(String v)     { this.codigo = v; }

    public String getNombre()           { return nombre; }
    public void setNombre(String v)     { this.nombre = v; }

    public double getPrecio()           { return precio; }
    public void setPrecio(double v)     { this.precio = v; }

    public int getStock()               { return stock; }
    public void setStock(int v)         { this.stock = v; }
}
