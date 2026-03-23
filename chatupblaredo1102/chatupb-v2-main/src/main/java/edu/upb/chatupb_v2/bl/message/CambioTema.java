package edu.upb.chatupb_v2.bl.message;
import java.util.regex.Pattern;

public class CambioTema extends Message {
    private String idUsuario;
    private int idTema;

    public CambioTema(String idUsuario, int idTema) {
        super("013");
        this.idUsuario = idUsuario;
        this.idTema = idTema;
    }

    public static CambioTema parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        String idU = (split.length > 1 && !split[1].isEmpty()) ? split[1] : "ID_Desc";
        int tema = 1; // Tema por defecto
        try {
            if (split.length > 2) tema = Integer.parseInt(split[2].trim());
        } catch (Exception e) {}

        return new CambioTema(idU, tema);
    }

    @Override
    public String generarTrama() {
        return "013|" + idUsuario + "|" + idTema;
    }

    public int getIdTema() { return idTema; }
}