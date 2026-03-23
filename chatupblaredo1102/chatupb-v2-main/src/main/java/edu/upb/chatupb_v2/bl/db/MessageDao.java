package edu.upb.chatupb_v2.bl.db;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {

    public static void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS messages_v2 (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_mensaje TEXT, " +
                "ip TEXT, " +
                "nombre TEXT, " +
                "texto TEXT, " +
                "es_mio BOOLEAN, " +
                "leido BOOLEAN DEFAULT 0, " +
                "fijado BOOLEAN DEFAULT 0);";
        try (Statement stmt = ConnectionDB.getInstance().createStatement()) {
            stmt.execute(sql);

            try {
                stmt.execute("ALTER TABLE messages_v2 ADD COLUMN fijado BOOLEAN DEFAULT 0;");
            } catch (SQLException ignored) {
            }
        } catch (SQLException e) {
            System.err.println("Error al crear tabla mensajes: " + e.getMessage());
        }
    }

    public static void saveMessage(String idMensaje, String ip, String nombre, String texto, boolean esMio) {
        String sql = "INSERT INTO messages_v2(id_mensaje, ip, nombre, texto, es_mio, leido) VALUES(?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, idMensaje);
            pstmt.setString(2, ip);
            pstmt.setString(3, nombre);
            pstmt.setString(4, texto);
            pstmt.setBoolean(5, esMio);
            pstmt.setBoolean(6, false);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al guardar mensaje: " + e.getMessage());
        }
    }

    // 1. REEMPLAZAR
    public static List<String[]> getHistory(String ip) {
        List<String[]> list = new ArrayList<>();
        // Asegúrate de que pides "leido" en el SELECT
        String sql = "SELECT id_mensaje, nombre, texto, es_mio, leido FROM messages_v2 WHERE ip = ?";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, ip);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                            rs.getString("id_mensaje"),
                            rs.getString("nombre"),
                            rs.getString("texto"),
                            String.valueOf(rs.getBoolean("es_mio")),
                            String.valueOf(rs.getBoolean("leido")) // <-- 5to DATO
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al leer historial: " + e.getMessage());
        }
        return list;
    }

    public static void setMensajeLeido(String idMensaje) {
        String sql = "UPDATE messages_v2 SET leido = 1 WHERE id_mensaje = ?";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, idMensaje);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar leído: " + e.getMessage());
        }
    }


    public static void deleteMessage(String idMensaje) {
        String sql = "DELETE FROM messages_v2 WHERE id_mensaje = ?";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, idMensaje);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al eliminar mensaje: " + e.getMessage());
        }
    }

    // ==========================================
    // MÉTODOS PARA EL PROTOCOLO FIJAR (011) - ¡CORREGIDO!
    // ==========================================

    public static void toggleFijarMensaje(String ip, String idMensaje) {
        // AQUÍ ESTABA EL ERROR: Ya no usamos el try(Connection) que cerraba la BD.
        Connection conn = ConnectionDB.getInstance();
        try {
            boolean estabaFijado = false;
            String checkSql = "SELECT fijado FROM messages_v2 WHERE id_mensaje = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, idMensaje);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) estabaFijado = rs.getBoolean("fijado");
                }
            }

            String resetSql = "UPDATE messages_v2 SET fijado = 0 WHERE ip = ?";
            try (PreparedStatement resetStmt = conn.prepareStatement(resetSql)) {
                resetStmt.setString(1, ip);
                resetStmt.executeUpdate();
            }

            if (!estabaFijado) {
                String pinSql = "UPDATE messages_v2 SET fijado = 1 WHERE id_mensaje = ?";
                try (PreparedStatement pinStmt = conn.prepareStatement(pinSql)) {
                    pinStmt.setString(1, idMensaje);
                    pinStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al fijar mensaje: " + e.getMessage());
        }
    }

    public static String[] getMensajeFijado(String ip) {
        String sql = "SELECT nombre, texto FROM messages_v2 WHERE ip = ? AND fijado = 1 LIMIT 1";
        try (PreparedStatement pstmt = ConnectionDB.getInstance().prepareStatement(sql)) {
            pstmt.setString(1, ip);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new String[]{rs.getString("nombre"), rs.getString("texto")};
                }
            }
        } catch (SQLException e) {
            System.out.println("Error obteniendo mensaje fijado: " + e.getMessage());
        }
        return null;
    }
}