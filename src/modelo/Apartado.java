package modelo;

import java.sql.Timestamp;

/**
 * Modelo de datos para un Apartado en Ventas en Vivo.
 * Migrado desde SistemaVentasEnVivio → paquete modelo
 */
public class Apartado {

    private int idApartado;
    private int idLive;
    private String idProducto;
    private String nombreCliente;
    private int cantidad;
    private String estado;
    private String metodoPago;
    private Timestamp fechaApartado;
    private double precio;

    public Apartado() {}

    public Apartado(int idApartado, int idLive, String idProducto,
                    String nombreCliente, int cantidad, String estado,
                    Timestamp fechaApartado) {
        this.idApartado    = idApartado;
        this.idLive        = idLive;
        this.idProducto    = idProducto;
        this.nombreCliente = nombreCliente;
        this.cantidad      = cantidad;
        this.estado        = estado;
        this.fechaApartado = fechaApartado;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────
    public int getIdApartado()              { return idApartado; }
    public void setIdApartado(int v)        { this.idApartado = v; }

    public int getIdLive()                  { return idLive; }
    public void setIdLive(int v)            { this.idLive = v; }

    public String getIdProducto()           { return idProducto; }
    public void setIdProducto(String v)     { this.idProducto = v; }

    public String getNombreCliente()        { return nombreCliente; }
    public void setNombreCliente(String v)  { this.nombreCliente = v; }

    public int getCantidad()                { return cantidad; }
    public void setCantidad(int v)          { this.cantidad = v; }

    public String getEstado()               { return estado; }
    public void setEstado(String v)         { this.estado = v; }

    public String getMetodoPago()           { return metodoPago; }
    public void setMetodoPago(String v)     { this.metodoPago = v; }

    public Timestamp getFechaApartado()     { return fechaApartado; }
    public void setFechaApartado(Timestamp v){ this.fechaApartado = v; }

    public double getPrecio()               { return precio; }
    public void setPrecio(double v)         { this.precio = v; }
}
