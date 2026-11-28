package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase de conexión unificada para SistemasVentas-v2.
 * Conectada a la base de datos unificada:
 *   - sistema_ventas_unificado (localhost:3306)
 *
 * Mantiene métodos retrocompatibles para todos los módulos:
 * Inventario/Beta, Ventas en Vivo y Tienda Virtual/Clientes.
 *
 * @author marvin
 */
public class Conexion {

    // ── Base de datos unificada en MariaDB/MySQL ──────────────────────────────
    private static final String URL_UNIFICADA = "jdbc:mysql://localhost:3306/sistema_ventas_unificado?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    // ── Credenciales ──────────────────────────────────────────────────────────
    private static final String USUARIO      = "root";
    private static final String CONTRASENA   = "";

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Conexion.class.getName());

    /** Conexión general a la base de datos unificada. */
    public static Connection obtenerConexion() {
        return conectar(URL_UNIFICADA, "Sistema Ventas Unificado");
    }

    /** Conexión al módulo de Inventario/Logística (sistema_ventas_unificado). */
    public static Connection obtenerConexionBeta() {
        return obtenerConexion();
    }

    /** Conexión al módulo de Ventas en Vivo (sistema_ventas_unificado). */
    public static Connection obtenerConexionLive() {
        return obtenerConexion();
    }

    /** Conexión al módulo de Tienda Virtual y Clientes (sistema_ventas_unificado). */
    public static Connection obtenerConexionTienda() {
        return obtenerConexion();
    }

    private static Connection conectar(String url, String modulo) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, USUARIO, CONTRASENA);
            logger.info("Conexión exitosa al módulo: " + modulo);
            return con;
        } catch (ClassNotFoundException e) {
            logger.severe("Driver MySQL no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            logger.severe("Error al conectar al módulo " + modulo + ": " + e.getMessage());
        }
        return null;
    }
}
