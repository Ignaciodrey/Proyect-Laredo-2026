package edu.upb.chatupb_v2.bl.message;
import java.util.UUID;
import java.util.regex.Pattern;

public class MensajeUnico extends Message {
    private String idUsuario;
    private String idMensaje;
    private String contenido; // Guarda texto o [IMG]base64

    public MensajeUnico(String idUsuario, String contenido) {
        super("012");
        this.idUsuario = idUsuario;
        this.idMensaje = UUID.randomUUID().toString();
        this.contenido = contenido;
    }

    private MensajeUnico(String idUsuario, String idMensaje, String contenido) {
        super("012");
        this.idUsuario = idUsuario;
        this.idMensaje = idMensaje;
        this.contenido = contenido;
    }

    public static MensajeUnico parse(String trama) {
        String[] split = trama.split(Pattern.quote("|"), 4);
        String idU = (split.length > 1 && !split[1].isEmpty()) ? split[1] : "ID_Desc";
        String idM = (split.length > 2 && !split[2].isEmpty()) ? split[2] : "ID_Msg";
        String cont = (split.length > 3) ? split[3] : "";
        return new MensajeUnico(idU, idM, cont);
    }

    @Override
    public String generarTrama() {
        return "012|" + idUsuario + "|" + idMensaje + "|" + contenido;
    }

    public String getIdMensaje() { return idMensaje; }
    public String getContenido() { return contenido; }
}