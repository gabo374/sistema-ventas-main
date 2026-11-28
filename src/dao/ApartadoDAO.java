package dao;

import config.Conexion;
import modelo.Apartado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operaciones sobre la tabla `apartados_live` (módulo Ventas en Vivo).
 * Adaptado para el esquema unificado `sistema_ventas_unificado`.
 */
public class ApartadoDAO {

    /** Registra un nuevo apartado/venta durante la transmisión en vivo. */
    public boolean registrarApartado(Apartado ap) {
        try (Connection con = Conexion.obtenerConexionLive()) {
            if (con == null) return false;

            // 1. Obtener o validar id_live
            int idLive = ap.getIdLive();
            if (idLive <= 0) {
                String sqlUltimoLive = "SELECT id_live FROM lives ORDER BY id_live DESC LIMIT 1";
                try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sqlUltimoLive)) {
                    if (rs.next()) {
                        idLive = rs.getInt(1);
                    } else {
                        idLive = 1;
                    }
                }
            }

            // 2. Resolver id_producto y precio unitario desde la tabla `productos`
            int idProducto = 0;
            double precioUnitario = ap.getPrecio();
            String prodParam = ap.getIdProducto() != null ? ap.getIdProducto().trim() : "";

            String sqlProd = "SELECT id_producto, precio_venta_sug FROM productos WHERE nombre = ? OR CAST(id_producto AS CHAR) = ? LIMIT 1";
            try (PreparedStatement psP = con.prepareStatement(sqlProd)) {
                psP.setString(1, prodParam);
                psP.setString(2, prodParam);
                try (ResultSet rsP = psP.executeQuery()) {
                    if (rsP.next()) {
                        idProducto = rsP.getInt("id_producto");
                        if (precioUnitario <= 0) {
                            precioUnitario = rsP.getDouble("precio_venta_sug");
                        }
                    }
                }
            }

            // Fallback si no se encontró producto específico
            if (idProducto == 0) {
                String sqlFirst = "SELECT id_producto, precio_venta_sug FROM productos LIMIT 1";
                try (Statement st = con.createStatement(); ResultSet rsP = st.executeQuery(sqlFirst)) {
                    if (rsP.next()) {
                        idProducto = rsP.getInt("id_producto");
                        if (precioUnitario <= 0) {
                            precioUnitario = rsP.getDouble("precio_venta_sug");
                        }
                    }
                }
            }

            // 3. Resolver o registrar id_live_producto en `live_productos`
            int idLiveProducto = 0;
            if (idProducto > 0 && idLive > 0) {
                String sqlLP = "SELECT id_live_producto, precio_live FROM live_productos WHERE id_live = ? AND id_producto = ? LIMIT 1";
                try (PreparedStatement psLP = con.prepareStatement(sqlLP)) {
                    psLP.setInt(1, idLive);
                    psLP.setInt(2, idProducto);
                    try (ResultSet rsLP = psLP.executeQuery()) {
                        if (rsLP.next()) {
                            idLiveProducto = rsLP.getInt("id_live_producto");
                        }
                    }
                }

                if (idLiveProducto == 0) {
                    String sqlInsertLP = "INSERT INTO live_productos (id_live, id_producto, precio_live, stock_asignado, estado) VALUES (?, ?, ?, 100, 'disponible')";
                    try (PreparedStatement psInsLP = con.prepareStatement(sqlInsertLP, Statement.RETURN_GENERATED_KEYS)) {
                        psInsLP.setInt(1, idLive);
                        psInsLP.setInt(2, idProducto);
                        psInsLP.setDouble(3, precioUnitario);
                        psInsLP.executeUpdate();
                        try (ResultSet rsGen = psInsLP.getGeneratedKeys()) {
                            if (rsGen.next()) {
                                idLiveProducto = rsGen.getInt(1);
                            }
                        }
                    }
                }
            }

            // 4. Resolver o crear el cliente en `clientes`
            int idCliente = 0;
            String usuarioStreaming = ap.getNombreCliente() != null ? ap.getNombreCliente().trim() : "Anonimo";
            String sqlCli = "SELECT id_cliente FROM clientes WHERE nombre_usuario_streaming = ? OR nombre = ? LIMIT 1";
            try (PreparedStatement psC = con.prepareStatement(sqlCli)) {
                psC.setString(1, usuarioStreaming);
                psC.setString(2, usuarioStreaming);
                try (ResultSet rsC = psC.executeQuery()) {
                    if (rsC.next()) {
                        idCliente = rsC.getInt("id_cliente");
                    }
                }
            }

            if (idCliente == 0) {
                String sqlInsCli = "INSERT INTO clientes (nombre, correo, telefono, nombre_usuario_streaming, categoria_cliente, es_temporal, saldo) "
                                 + "VALUES (?, NULL, NULL, ?, 'Ocasional', 1, 0.00)";
                try (PreparedStatement psInsC = con.prepareStatement(sqlInsCli, Statement.RETURN_GENERATED_KEYS)) {
                    psInsC.setString(1, usuarioStreaming);
                    psInsC.setString(2, usuarioStreaming);
                    psInsC.executeUpdate();
                    try (ResultSet rsGen = psInsC.getGeneratedKeys()) {
                        if (rsGen.next()) {
                            idCliente = rsGen.getInt(1);
                        }
                    }
                }
            }

            // 5. Mapear estado a los valores enum de la base de datos
            String estadoBD = "apartado";
            if (ap.getEstado() != null) {
                String estUpper = ap.getEstado().toUpperCase();
                if (estUpper.contains("VEND")) {
                    estadoBD = "confirmado_vendido";
                } else if (estUpper.contains("LIBER")) {
                    estadoBD = "liberado";
                } else if (estUpper.contains("EXPIR")) {
                    estadoBD = "expirado";
                }
            }

            // 6. Insertar en `apartados_live`
            String sqlInsert = "INSERT INTO apartados_live "
                             + "(id_live, id_live_producto, id_producto, id_cliente, usuario_streaming, cantidad, precio_unitario, estado, fecha_hora_apartado, fecha_hora_expiracion, metodo_pago) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 15 MINUTE), ?)";

            try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                ps.setInt   (1, idLive);
                ps.setInt   (2, idLiveProducto);
                ps.setInt   (3, idProducto);
                ps.setInt   (4, idCliente);
                ps.setString(5, usuarioStreaming);
                ps.setInt   (6, ap.getCantidad());
                ps.setDouble(7, precioUnitario);
                ps.setString(8, estadoBD);
                ps.setString(9, ap.getMetodoPago());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error al registrar apartado: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los apartados de un Live específico. */
    public List<Apartado> listarPorLive(int idLive) {
        List<Apartado> lista = new ArrayList<>();
        String sql = "SELECT a.id_apartado, a.id_live, a.id_producto, p.nombre AS nombre_producto, "
                   + "       a.usuario_streaming, a.cantidad, a.precio_unitario, "
                   + "       a.estado, a.fecha_hora_apartado, a.metodo_pago "
                   + "FROM apartados_live a "
                   + "LEFT JOIN productos p ON a.id_producto = p.id_producto "
                   + "WHERE a.id_live = ? OR ? = 0 "
                   + "ORDER BY a.id_apartado DESC";
        try (Connection con = Conexion.obtenerConexionLive();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idLive);
            ps.setInt(2, idLive);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Apartado ap = new Apartado();
                    ap.setIdApartado   (rs.getInt      ("id_apartado"));
                    ap.setIdLive       (rs.getInt      ("id_live"));
                    String nomProd = rs.getString("nombre_producto");
                    ap.setIdProducto   (nomProd != null && !nomProd.isEmpty() ? nomProd : String.valueOf(rs.getInt("id_producto")));
                    ap.setNombreCliente(rs.getString   ("usuario_streaming"));
                    ap.setCantidad     (rs.getInt      ("cantidad"));
                    ap.setEstado       (rs.getString   ("estado"));
                    ap.setFechaApartado(rs.getTimestamp("fecha_hora_apartado"));
                    ap.setMetodoPago   (rs.getString   ("metodo_pago"));
                    ap.setPrecio       (rs.getDouble   ("precio_unitario"));
                    lista.add(ap);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar apartados: " + e.getMessage());
        }
        return lista;
    }

    /** Calcula los ingresos acumulados de un Live. */
    public double obtenerIngresosAcumulados(int idLive) {
        String sql = "SELECT COALESCE(SUM(precio_unitario * cantidad), 0.0) AS total "
                   + "FROM apartados_live "
                   + "WHERE (id_live = ? OR ? = 0) AND estado = 'confirmado_vendido'";
        try (Connection con = Conexion.obtenerConexionLive();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idLive);
            ps.setInt(2, idLive);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Error al calcular ingresos: " + e.getMessage());
        }
        return 0.0;
    }

    /** Elimina todos los apartados (limpieza entre lives). */
    public boolean eliminarTodosLosApartados() {
        String sql = "DELETE FROM apartados_live";
        try (Connection con = Conexion.obtenerConexionLive();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al borrar apartados: " + e.getMessage());
            return false;
        }
    }

    /** Libera apartados que llevan más de 15 minutos sin confirmarse o hayan expirado. */
    public boolean liberarApartadosVencidos() {
        String sql = "UPDATE apartados_live SET estado = 'liberado' "
                   + "WHERE estado = 'apartado' "
                   + "AND (NOW() >= fecha_hora_expiracion OR TIMESTAMPDIFF(MINUTE, fecha_hora_apartado, NOW()) >= 15)";
        try (Connection con = Conexion.obtenerConexionLive();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al liberar apartados vencidos: " + e.getMessage());
            return false;
        }
    }

    public boolean descontarStock(int idProducto, int cantidad) {
    String sqlProductos = "UPDATE productos SET stock_actual = stock_actual - ? WHERE id_producto = ? AND stock_actual >= ?";
    String sqlLive = "UPDATE live_productos SET stock_asignado = stock_asignado - ? WHERE id_producto = ? AND stock_asignado >= ?";

    java.sql.Connection con = null;
    java.sql.PreparedStatement psProductos = null;
    java.sql.PreparedStatement psLive = null;
    boolean exito = false;

    try {
        con = config.Conexion.obtenerConexionLive();
        if (con == null) return false;

        con.setAutoCommit(false);

        psProductos = con.prepareStatement(sqlProductos);
        psProductos.setInt(1, cantidad);
        psProductos.setInt(2, idProducto);
        psProductos.setInt(3, cantidad);
        int filasProductos = psProductos.executeUpdate();

        psLive = con.prepareStatement(sqlLive);
        psLive.setInt(1, cantidad);
        psLive.setInt(2, idProducto);
        psLive.setInt(3, cantidad);
        int filasLive = psLive.executeUpdate();

        if (filasProductos > 0 && filasLive > 0) {
            con.commit();
            exito = true;
        } else {
            con.rollback();
        }
    } catch (java.sql.SQLException e) {
        if (con != null) {
            try { con.rollback(); } catch (java.sql.SQLException ex) {}
        }
        exito = false;
    } finally {
        try {
            if (psProductos != null) psProductos.close();
            if (psLive != null) psLive.close();
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        } catch (java.sql.SQLException e) {}
    }
    return exito;
}
}