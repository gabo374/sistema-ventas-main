package vistas.tienda;

import javax.swing.*;
import java.awt.*;

/**
 * Tarjeta visual de un producto para el catálogo de la Tienda Virtual.
 * Migrado desde TIENDA VIRTUAL Y CLIENTES_3 → paquete vistas.tienda
 *
 * @author LENOVO (migrado por SistemasVentas-v2)
 */
public class PanelProducto extends JPanel {

    private JLabel lblCategoria;
    private JLabel lblTitulo;
    private JLabel lblPrecio;
    private JLabel lblDisponibilidad;
    private JButton btnAgregar;

    public PanelProducto(String categoria, String titulo, String precio, String disponibles) {
        setPreferredSize(new Dimension(220, 280));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(new Color(210, 210, 210), 1));
        setLayout(null);

        lblCategoria = new JLabel(categoria);
        lblCategoria.setBounds(15, 15, 180, 20);
        add(lblCategoria);

        lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setBounds(15, 45, 180, 25);
        add(lblTitulo);

        lblPrecio = new JLabel(precio);
        lblPrecio.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPrecio.setBounds(15, 85, 100, 25);
        add(lblPrecio);

        lblDisponibilidad = new JLabel(disponibles + " disponibles");
        lblDisponibilidad.setBounds(15, 115, 180, 20);
        add(lblDisponibilidad);

        btnAgregar = new JButton("Agregar al pedido");
        btnAgregar.setBounds(15, 220, 190, 35);
        add(btnAgregar);
    }
}
