package edu.upb.chatupb_v2.bl.db;

import edu.upb.chatupb_v2.bl.message.Contact;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ContactDao implements IContactDao {

    @Override
    public void createTable() {
        Connection conn = ConnectionDB.getInstance();
        if (conn == null) return;

        String sql = "CREATE TABLE IF NOT EXISTS contacts (ip TEXT PRIMARY KEY, nombre TEXT);";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Error al crear tabla contactos: " + e.getMessage());
        }
    }

    @Override
    public void addOrUpdateContact(String ip, String nombre) {
        Connection conn = ConnectionDB.getInstance();
        if (conn == null) return;

        String sql = "INSERT OR REPLACE INTO contacts(ip, nombre) VALUES(?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ip);
            pstmt.setString(2, nombre);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al guardar contacto: " + e.getMessage());
        }
    }

    @Override
    public List<Contact> getContacts() {
        List<Contact> contactos = new ArrayList<>();
        Connection conn = ConnectionDB.getInstance();
        if (conn == null) return contactos;

        String sql = "SELECT ip, nombre FROM contacts";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                contactos.add(new Contact(rs.getString("ip"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.err.println("Error al leer contactos: " + e.getMessage());
        }
        return contactos;
    }

    @Override
    public String getContactNameByIp(String ip) {
        String nombreReal = null;
        String sql = "SELECT nombre FROM contacts WHERE ip = ?";
        try {
            Connection conn = ConnectionDB.getInstance();
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, ip);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        nombreReal = rs.getString("nombre");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar el nombre por IP: " + e.getMessage());
        }
        return nombreReal;
    }
}