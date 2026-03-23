package edu.upb.chatupb_v2.bl.message;

import java.util.regex.Pattern;

public class FijarMensaje extends Message {
    private String idMensaje;

    public FijarMensaje(String idMensaje) {
        super("011");
        this.idMensaje = idMensaje;
    }

    public static FijarMensaje parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"));
        String id = (split.length > 1 && !split[1].isEmpty()) ? split[1] : "SIN_ID";
        return new FijarMensaje(id);
    }

    @Override
    public String generarTrama() {
        return "011|" + idMensaje;
    }

    public String getIdMensaje() {
        return idMensaje;
    }
}