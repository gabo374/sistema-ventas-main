package app;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**

 *  SistemasVentas-v2  —  Punto de entrada unificado

 *
 * @author marvin
 */
public class Main extends JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Main.class.getName());

    public Main() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("SistemasVentas-v2  |  Selecciona un Módulo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(600, 500);

        // ── Fondo ──────────────────────────────────────────────────────────────
        JPanel fondo = new JPanel(null);
        fondo.setBackground(new Color(34, 30, 51));
        setContentPane(fondo);

        // ── Título ─────────────────────────────────────────────────────────────
        JLabel lblTitulo = new JLabel("SistemasVentas-v2", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setBounds(0, 30, 600, 40);
        fondo.add(lblTitulo);

        JLabel lblSub = new JLabel("Selecciona el módulo que deseas usar:", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSub.setForeground(new Color(180, 180, 200));
        lblSub.setBounds(0, 80, 600, 25);
        fondo.add(lblSub);

        // ── Botón Módulo 1: Inventario & Logística ─────────────────────────────
        JButton btnInventario = crearBoton(
            "📦  Módulo 1 — Inventario & Logística",
            "Catálogo, Kardex, Recepciones, Alertas de Stock",
            new Color(72, 52, 212)
        );
        btnInventario.setBounds(80, 125, 440, 70);
        btnInventario.addActionListener(e -> abrirInventario());
        fondo.add(btnInventario);

        // ── Botón Módulo 2: Ventas en Vivo ────────────────────────────────────
        JButton btnLive = crearBoton(
            "🔴  Módulo 2 — Ventas en Vivo",
            "Programar Lives, Registrar Ventas/Apartados, Historial",
            new Color(180, 30, 60)
        );
        btnLive.setBounds(80, 215, 440, 70);
        btnLive.addActionListener(e -> abrirVentasLive());
        fondo.add(btnLive);

        // ── Botón Módulo 3: Tienda Virtual y Clientes ─────────────────────────
        JButton btnTienda = crearBoton(
            "🛒  Módulo 3 — Tienda Virtual y Clientes",
            "Catálogo de productos, Gestión de clientes, Pedidos",
            new Color(0, 120, 80)
        );
        btnTienda.setBounds(80, 305, 440, 70);
        btnTienda.addActionListener(e -> abrirTiendaVirtual());
        fondo.add(btnTienda);

        // ── Versión ────────────────────────────────────────────────────────────
        JLabel lblVer = new JLabel("v2.0  |  Fusión Beta + EnVivio + Tienda Virtual", SwingConstants.CENTER);
        lblVer.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblVer.setForeground(new Color(100, 100, 120));
        lblVer.setBounds(0, 460, 600, 20);
        fondo.add(lblVer);
    }

    /** Crea un botón con estilo consistente para el menú principal. */
    private JButton crearBoton(String titulo, String subtitulo, Color color) {
        JButton btn = new JButton("<html><b>" + titulo + "</b><br><small>" + subtitulo + "</small></html>");
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Abre el Módulo 1: Inventario & Logística (SistemaVentasBeta). */
    private void abrirInventario() {
        this.dispose();
        java.awt.EventQueue.invokeLater(() -> {
            vistas.inventario.MainInventario ventana = new vistas.inventario.MainInventario();
            ventana.setVisible(true);
        });
    }

    /** Abre el Módulo 2: Ventas en Vivo (SistemaVentasEnVivio). */
    private void abrirVentasLive() {
        this.dispose();
        java.awt.EventQueue.invokeLater(() -> {
            vistas.live.FormVentasLiveUI ventana = new vistas.live.FormVentasLiveUI();
            ventana.setVisible(true);
        });
    }

    /** Abre el Módulo 3: Tienda Virtual y Clientes. */
    private void abrirTiendaVirtual() {
        this.dispose();
        java.awt.EventQueue.invokeLater(() -> {
            vistas.tienda.INTERFAZ ventana = new vistas.tienda.INTERFAZ();
            ventana.setVisible(true);
        });
    }

    /**
     * Punto de entrada del sistema unificado.
     * @param args argumentos de línea de comandos (no usados)
     */
    public static void main(String[] args) {
        // Look & Feel Nimbus
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.WARNING, "No se pudo aplicar Nimbus L&F", ex);
        }

        java.awt.EventQueue.invokeLater(() -> new Main().setVisible(true));
    }
}
