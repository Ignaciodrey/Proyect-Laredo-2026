package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.bl.server.ChatServer;
import edu.upb.chatupb_v2.bl.db.ProfileDao;
import javax.swing.JOptionPane;

public class ChatUPB_V2 {
    public static void main(String[] args) {

        ProfileDao.createTable();

        String miNombre = ProfileDao.getName();
        if (miNombre == null || miNombre.trim().isEmpty()) {
            miNombre = JOptionPane.showInputDialog(null,
                    "¡Bienvenido a ChatUPB!\nPor favor, ingresa tu nombre de usuario:",
                    "Registro Inicial",
                    JOptionPane.QUESTION_MESSAGE);

            if (miNombre == null || miNombre.trim().isEmpty()) {
                miNombre = "Usuario_" + (int)(Math.random() * 1000);
            }
            ProfileDao.saveName(miNombre);
        }

        java.awt.EventQueue.invokeLater(() -> {
            new ChatUI().setVisible(true);
        });

        try {
            new ChatServer().start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}