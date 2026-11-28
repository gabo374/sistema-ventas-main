package dao;

import config.Conexion;
import java.sql.*;

/**
 * DAO para operaciones sobre la tabla `lives`.
 * Adaptado para el esquema unificado `sistema_ventas_unificado`.
 */
public class LiveDAO {

    /** Programa un nuevo Live en la base de datos `lives`. */
    public boolean programarLive(String titulo, String fechaStr, String anfitrion) {
        String fechaDate = fechaStr != null ? fechaStr.trim() : "";
        String horaInicio = "18:00:00";
        String horaFin = "20:00:00";

        if (fechaDate.contains(" ")) {
            String[] partes = fechaDate.split("\\s+");
            fechaDate = partes[0];
            if (partes.length > 1 && !partes[1].isEmpty()) {
                horaInicio = partes[1].length() == 5 ? partes[1] + ":00" : partes[1];
            }
        }

        String sql = "INSERT INTO lives (titulo, fecha, hora_inicio, hora_fin, id_anfitrion, estado) "
                   + "VALUES (?, ?, ?, ?, "
                   + "COALESCE((SELECT id_usuario FROM usuarios WHERE username = ? OR nombre = ? OR CAST(id_usuario AS CHAR) = ? LIMIT 1), "
                   + "         (SELECT id_usuario FROM usuarios LIMIT 1), 1), "
                   + "'programado')";

        try (Connection con = Conexion.obtenerConexionLive();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, fechaDate);
            ps.setString(3, horaInicio);
            ps.setString(4, horaFin);
            ps.setString(5, anfitrion);
            ps.setString(6, anfitrion);
            ps.setString(7, anfitrion);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al programar el live: " + e.getMessage());
            return false;
        }
    }

    /** Verifica si ya existe un Live en la misma fecha para el mismo anfitrión. */
    public boolean existeCruzeHorario(String anfitrion, String fechaStr) {
        String fechaDate = fechaStr != null ? fechaStr.trim() : "";
        if (fechaDate.contains(" ")) {
            fechaDate = fechaDate.split("\\s+")[0];
        }

        String sql = "SELECT COUNT(*) FROM lives "
                   + "WHERE (id_anfitrion IN (SELECT id_usuario FROM usuarios WHERE username = ? OR nombre = ? OR CAST(id_usuario AS CHAR) = ?) "
                   + "       OR CAST(id_anfitrion AS CHAR) = ?) "
                   + "AND fecha = ? "
                   + "AND estado IN ('programado', 'en_curso')";

        try (Connection con = Conexion.obtenerConexionLive();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, anfitrion);
            ps.setString(2, anfitrion);
            ps.setString(3, anfitrion);
            ps.setString(4, anfitrion);
            ps.setString(5, fechaDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al validar cruce de horario: " + e.getMessage());
            return false;
        }
    }
}
