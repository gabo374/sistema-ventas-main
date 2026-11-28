package modelo;

import java.sql.Timestamp;

/**
 * Modelo de datos para una transmisión en vivo.
 * Migrado desde SistemaVentasEnVivio → paquete modelo
 */
public class Live {

    private int idLive;
    private String titulo;
    private Timestamp fechaInicio;
    private Timestamp fechaFin;
    private String estado; // PROGRAMADO | EN_VIVO | FINALIZADO

    public Live() {}

    public Live(int idLive, String titulo, Timestamp fechaInicio,
                Timestamp fechaFin, String estado) {
        this.idLive      = idLive;
        this.titulo      = titulo;
        this.fechaInicio = fechaInicio;
        this.fechaFin    = fechaFin;
        this.estado      = estado;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────
    public int getIdLive()                  { return idLive; }
    public void setIdLive(int v)            { this.idLive = v; }

    public String getTitulo()               { return titulo; }
    public void setTitulo(String v)         { this.titulo = v; }

    public Timestamp getFechaInicio()       { return fechaInicio; }
    public void setFechaInicio(Timestamp v) { this.fechaInicio = v; }

    public Timestamp getFechaFin()          { return fechaFin; }
    public void setFechaFin(Timestamp v)    { this.fechaFin = v; }

    public String getEstado()               { return estado; }
    public void setEstado(String v)         { this.estado = v; }
}
