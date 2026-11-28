package vistas.live;

import dao.ApartadoDAO;
import modelo.Apartado;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FormVentasLive extends javax.swing.JFrame {

    private ApartadoDAO apartadoDAO;
    private DefaultTableModel modeloTabla = new DefaultTableModel();
    private javax.swing.JComboBox<String> jComboBoxProductos;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblCliente;
    private javax.swing.JLabel lblProducto;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTable tablaApartados;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtCliente;
    private javax.swing.JTextField txtProducto;
   

    public FormVentasLive() {
        apartadoDAO = new ApartadoDAO();
        initComponentsCustom();
        configurarTabla();
        cargarTabla(1);
    }

    private void configurarTabla() {
        modeloTabla.addColumn("ID Apartado");
        modeloTabla.addColumn("Cliente");
        modeloTabla.addColumn("ID Producto");
        modeloTabla.addColumn("Cantidad");
        modeloTabla.addColumn("Estado");
        tablaApartados.setModel(modeloTabla);
    }

    private void cargarTabla(int idLive) {
        modeloTabla.setRowCount(0);
        List<Apartado> lista = apartadoDAO.listarPorLive(idLive);
        for (Apartado ap : lista) {
            modeloTabla.addRow(new Object[]{
                ap.getIdApartado(),
                ap.getNombreCliente(),
                ap.getIdProducto(),
                ap.getCantidad(),
                ap.getEstado()
            });
        }
    }

    private void initComponentsCustom() {
        jComboBoxProductos = new javax.swing.JComboBox<>();
jComboBoxProductos.addItem("--- Seleccione un producto ---");
        lblTitulo = new javax.swing.JLabel("GESTIÓN DE VENTAS EN VIVO");
        lblCliente = new javax.swing.JLabel("Nombre Cliente:");
        lblProducto = new javax.swing.JLabel("ID Producto:");
        lblCantidad = new javax.swing.JLabel("Cantidad:");

        txtCliente = new javax.swing.JTextField();
        txtProducto = new javax.swing.JTextField();
        txtCantidad = new javax.swing.JTextField("1");

        btnRegistrar = new javax.swing.JButton("Registrar Apartado");
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaApartados = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema Ventas en Vivo");

        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblTitulo)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblCliente)
                            .addComponent(lblProducto)
                            .addComponent(lblCantidad))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtCliente)
                            .addComponent(txtProducto)
                            .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(btnRegistrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(30, 30, 30)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTitulo)
                        .addGap(20, 20, 20)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblCliente)
                            .addComponent(txtCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblProducto)
                            .addComponent(txtProducto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblCantidad)
                            .addComponent(txtCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnRegistrar)))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(tablaApartados);
        pack();
        setLocationRelativeTo(null);
    }

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {
        if (txtCliente.getText().trim().isEmpty() || txtProducto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor completa los campos del cliente e ID de producto.");
            return;
        }

        try {
            Apartado ap = new Apartado();
            ap.setIdLive(1);
            Object itemCombo = jComboBoxProductos.getSelectedItem();
if (itemCombo == null || "--- Seleccione un producto ---".equals(itemCombo.toString().trim())) {
    JOptionPane.showMessageDialog(this, "Por favor seleccione un producto.");
    return;
}

String textoCombo = itemCombo.toString().trim();
String idProducto = textoCombo.split("-")[0].trim(); // toma "600" si viene "600 - Nombre"

int cantidad = Integer.parseInt(txtCantidad.getText().trim());

 ap = new Apartado();
ap.setIdLive(13); // cámbialo a 1 si tu apartado trabaja con id_live = 1
ap.setIdProducto(idProducto);
ap.setNombreCliente(txtCliente.getText().trim());
ap.setCantidad(cantidad);
ap.setEstado("APARTADO");

if (apartadoDAO.registrarApartado(ap)) {
    JOptionPane.showMessageDialog(this, "¡Apartado registrado exitosamente!");
    txtCliente.setText("");
    txtProducto.setText("");
    txtCantidad.setText("1");
    cargarTabla(13); // o cargarTabla(1) según el live
} else {
    JOptionPane.showMessageDialog(this, "Error al registrar el apartado.");
}
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "El ID de producto y la cantidad deben ser números.");
        }
    }

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FormVentasLive().setVisible(true);
            }
        });
    }
}