package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class ConfirmacionLectura extends Message {
    private String idMensaje;

    public ConfirmacionLectura(String idMensaje) {
        super("008");
        this.idMensaje = idMensaje;
    }

    public static ConfirmacionLectura parse(String trama) {
        // Trama esperada: 008|Id_Mensaje
        String[] split = trama.split(Pattern.quote("|"));
        String id = (split.length > 1) ? split[1] : "ID_Msg";
        return new ConfirmacionLectura(id);
    }

    @Override
    public String generarTrama() {
        return "008|" + idMensaje;
    }

    public String getIdMensaje() {
        return idMensaje;
    }
}