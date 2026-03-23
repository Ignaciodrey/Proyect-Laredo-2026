package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class Zumbido extends Message {
    private String idUsuario;

    public Zumbido(String idUsuario) {
        super("010");
        this.idUsuario = idUsuario;
    }

    public static Zumbido parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        String id = (split.length > 1 && !split[1].isEmpty()) ? split[1] : "ID_Desc";
        return new Zumbido(id);
    }

    @Override
    public String generarTrama() {
        return "010|" + idUsuario;
    }

    public String getIdUsuario() {
        return idUsuario;
    }
}