package vistas.tienda;


import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.*;
import java.sql.PreparedStatement;
import javax.swing.filechooser.FileNameExtensionFilter;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author LENOVO
 */
public class Productos_Ven extends javax.swing.JPanel {

    private JPanel panelContenedorGrid;
    private JPanel panelDerechoContenedor;
    private CardLayout cardLayoutManager;

    Connection conn;
    /**
     * Creates new form Productos_Ven
     */
    public Productos_Ven() {
        initComponents();

     // Configuramos este JPanel principal con BorderLayout
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setBackground(new Color(240, 240, 240));

        // 1. LADO IZQUIERDO: CATÁLOGO DE PRODUCTOS
        
        panelContenedorGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        panelContenedorGrid.setBackground(new Color(245, 245, 245));
        
        JScrollPane scrollCatalogo = new JScrollPane(panelContenedorGrid);
        scrollCatalogo.setBorder(BorderFactory.createTitledBorder("Catálogo de Productos"));
        
        add(scrollCatalogo, BorderLayout.CENTER);

        cargarProductosDesdeBD();

    }
  // Método para refrescar el grid de tarjetas
    public void actualizarCatalogoVisual() {
        panelContenedorGrid.removeAll();
        cargarProductosDesdeBD();
        panelContenedorGrid.revalidate();
        panelContenedorGrid.repaint();
    }

    // Método para leer de la tabla 'productos' y construir las tarjetas
    private void cargarProductosDesdeBD() {
        String sql = "SELECT p.id_producto, p.nombre, p.precio_venta_sug AS precio, p.stock_actual AS stock, "
                   + "COALESCE(c.nombre, CAST(p.id_categoria AS CHAR)) AS categoria, p.fotografia_path AS ruta_I "
                   + "FROM productos p LEFT JOIN categorias c ON p.id_categoria = c.id_categoria ORDER BY p.id_producto ASC";
        
        try (Connection conn = config.Conexion.obtenerConexionTienda();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int idProducto = rs.getInt("id_producto");
                String nombre = rs.getString("nombre");
                double precio = rs.getDouble("precio");
                int stock = rs.getInt("stock");
                String categoria = rs.getString("categoria");
                String imgRuta = rs.getString("ruta_I");

                JPanel card = crearTarjetaVisual(idProducto, nombre, precio, stock, categoria, imgRuta);
                panelContenedorGrid.add(card);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // Método que diseña la tarjeta visual individual
    private JPanel crearTarjetaVisual(int idProducto,String nombre, double precio, int stock, String categoria, String imgRuta) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(8, 8, 8, 8)
        ));

        // Panel de Imagen
        JPanel panelImg = new JPanel(new BorderLayout());
        panelImg.setBackground(new Color(240, 240, 240));
        panelImg.setPreferredSize(new Dimension(120, 90));

        JLabel lblImg = new JLabel("", SwingConstants.CENTER);
        if (imgRuta != null && !imgRuta.isEmpty()) {
            File archivoImg = new File(imgRuta);
            if (archivoImg.exists()) {
                ImageIcon icon = new ImageIcon(imgRuta);
                Image imgEscalada = icon.getImage().getScaledInstance(120, 90, Image.SCALE_SMOOTH);
                lblImg.setIcon(new ImageIcon(imgEscalada));
            } else {
                lblImg.setText("No encontrada");
                lblImg.setFont(new Font("Arial", Font.PLAIN, 10));
            }
        } else {
            lblImg.setText("Sin imagen");
            lblImg.setFont(new Font("Arial", Font.PLAIN, 10));
        }
        panelImg.add(lblImg, BorderLayout.CENTER);
        card.add(panelImg, BorderLayout.NORTH);

        // Información detallada
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(Color.WHITE);

        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(new Font("Arial", Font.BOLD, 12));
        
        JLabel lblPrecio = new JLabel("Precio: Bs " + precio);
        lblPrecio.setForeground(new Color(200, 0, 0));
        lblPrecio.setFont(new Font("Arial", Font.BOLD, 12));

        JLabel lblStockInfo = new JLabel("Stock: " + stock);
        lblStockInfo.setFont(new Font("Arial", Font.PLAIN, 11));

        JLabel lblCatInfo = new JLabel("Cat: " + categoria);
        lblCatInfo.setFont(new Font("Arial", Font.ITALIC, 11));

        panelInfo.add(lblNombre);
        panelInfo.add(Box.createVerticalStrut(2));
        panelInfo.add(lblPrecio);
        panelInfo.add(lblStockInfo);
        panelInfo.add(lblCatInfo);
        
        card.add(panelInfo, BorderLayout.CENTER);

        // Botón Carrito
        
        JButton btnCarrito = new JButton("Añadir");
        btnCarrito.setBackground(new Color(255, 150, 0));
        btnCarrito.setForeground(Color.WHITE);
        card.add(btnCarrito, BorderLayout.SOUTH);
        btnCarrito.addActionListener(e -> {
            
            
            conn=(Connection) config.Conexion.obtenerConexionTienda();
            String id= JOptionPane.showInputDialog("Ingrese su ID");
             int idClienteActual= Integer.parseInt(id);
             String stocks= JOptionPane.showInputDialog("Ingrese la cantidad deseada");
             int cantidadDeseada= Integer.parseInt(stocks);
          // 1. Obtener los valores desde tu interfaz de Java Swing
int idProductoSeleccionado = idProducto; // ID del producto 



// Modalidad de entrega seleccionada ("recojo_tienda", "deposito_posterior", "punto_horario_especifico")
String tipoEntrega = "recojo_tienda"; 
String ubicacionSeleccionada = "Sucursal Central";
String horarioSeleccionado = "10:00 AM";


PreparedStatement psStock = null;
ResultSet rsStock = null;

try {
    // 2. Conexión a la base de datos (ajusta tu URL, usuario y contraseña)
   
    conn.setAutoCommit(false); // Iniciar transacción segura

    // 3. Validar disponibilidad de stock y precio en la tabla 'productos'
    String queryStock = "SELECT stock_actual AS stock, precio_venta_sug AS precio FROM productos WHERE id_producto = ?";
    psStock = conn.prepareStatement(queryStock);
    psStock.setInt(1, idProductoSeleccionado);
    rsStock = psStock.executeQuery();

    if (rsStock.next()) {
        int stockActual = rsStock.getInt("stock");
        double precioUnitario = rsStock.getDouble("precio");

        // Validar si hay suficiente stock
        if (cantidadDeseada <= stockActual) {
            
            // 4. Calcular subtotal y costo de envío según la modalidad
            double subtotal = precioUnitario * cantidadDeseada;
            double costoEnvio = 0.0;

            String modalidad = "recojo_tienda";
            // Si es entrega en punto y horario específico, aplicamos una tarifa de envío (ej: 15.0)
            if (tipoEntrega.contains("punto")) {
                costoEnvio = 15.0;
                modalidad = "punto_horario";
            } else if (tipoEntrega.contains("deposito")) {
                modalidad = "deposito";
            }

            double totalPedido = subtotal + costoEnvio;
         
            // 5. Insertar en la tabla 'pedidos'
            String sqlPedido = "INSERT INTO pedidos (id_cliente, canal_venta, modalidad_entrega, subtotal, costo_envio, total, estado_actual) VALUES (?, 'tienda_virtual', ?, ?, ?, ?, 'pendiente')";
            PreparedStatement psPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
            psPedido.setInt(1, idClienteActual);
            psPedido.setString(2, modalidad);
            psPedido.setDouble(3, subtotal);
            psPedido.setDouble(4, costoEnvio);
            psPedido.setDouble(5, totalPedido);
            psPedido.executeUpdate();

            // Obtener el idPedido generado automáticamente
            ResultSet rsKeys = psPedido.getGeneratedKeys();
            int idPedidoGenerado = 0;
            if (rsKeys.next()) {
                idPedidoGenerado = rsKeys.getInt(1);
            }
            rsKeys.close();
            psPedido.close();
            // 6. Insertar en la tabla 'carrito_compras'
            String sqlCarrito = "INSERT INTO carrito_compras (id_cliente, id_producto, cantidad) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE cantidad = cantidad + VALUES(cantidad)";
            PreparedStatement psCarrito = conn.prepareStatement(sqlCarrito);
            psCarrito.setInt(1, idClienteActual);
            psCarrito.setInt(2, idProductoSeleccionado);
            psCarrito.setInt(3, cantidadDeseada);
            psCarrito.executeUpdate();
            psCarrito.close();
            // 7. Insertar en la tabla 'detalle_pedido'
            String sqlDetalle = "INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";
            PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
            psDetalle.setInt(1, idPedidoGenerado);
            psDetalle.setInt(2, idProductoSeleccionado);
            psDetalle.setInt(3, cantidadDeseada);
            psDetalle.setDouble(4, precioUnitario);
            psDetalle.executeUpdate();
            psDetalle.close();

            // 8. Registrar el estado inicial en 'historial_estado_pedidos'
            String sqlHistorial = "INSERT INTO historial_estado_pedidos (id_pedido, estado_nuevo) VALUES (?, ?)";
            PreparedStatement psHistorial = conn.prepareStatement(sqlHistorial);
            psHistorial.setInt(1, idPedidoGenerado);
            psHistorial.setString(2, "pendiente");
            psHistorial.executeUpdate();
            psHistorial.close();

            // 9. Descontar el stock en la tabla 'productos'
            String sqlUpdateStock = "UPDATE productos SET stock_actual = stock_actual - ? WHERE id_producto = ?";
            PreparedStatement psUpdateStock = conn.prepareStatement(sqlUpdateStock);
            psUpdateStock.setInt(1, cantidadDeseada);
            psUpdateStock.setInt(2, idProductoSeleccionado);
            psUpdateStock.executeUpdate();
            psUpdateStock.close();

            // 10. Confirmar la transacción completa
            conn.commit();
            JOptionPane.showMessageDialog(null, "¡Pedido registrado con éxito!\nSubtotal: Bs " + subtotal + "\nEnvío: Bs " + costoEnvio + "\nTotal: Bs " + totalPedido);
           panelContenedorGrid.removeAll(); 

            cargarProductosDesdeBD();
            panelContenedorGrid.revalidate();
            panelContenedorGrid.repaint();
        } else {
            JOptionPane.showMessageDialog(null, "Stock insuficiente. Solo quedan " + stockActual + " unidades.", "Stock agotado", JOptionPane.WARNING_MESSAGE);
        }
    }
} catch (SQLException eg) {
    if (conn != null) {
        try {
            conn.rollback(); // Si ocurre algún fallo, se revierte toda la operación
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
    eg.printStackTrace();
    JOptionPane.showMessageDialog(null, "Error en la base de datos: " + eg.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
} finally {
    // Cerrar recursos de forma segura con nombres únicos (ex1, ex2, ex3)
    try { if (rsStock != null) rsStock.close(); } catch (Exception ex1) {}
    try { if (psStock != null) psStock.close(); } catch (Exception ex2) {}
    try { if (conn != null) conn.close(); } catch (Exception ex3) {}
}         
        });
        return card;
    
    
    }

    // Variables declaration - do not modify                     
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 548, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 482, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
