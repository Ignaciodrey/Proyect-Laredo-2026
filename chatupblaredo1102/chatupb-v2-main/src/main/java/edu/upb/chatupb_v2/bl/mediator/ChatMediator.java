package edu.upb.chatupb_v2.bl.mediator;

import edu.upb.chatupb_v2.bl.message.*;
import edu.upb.chatupb_v2.bl.observer.AbstractObservable;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;
import edu.upb.chatupb_v2.bl.server.SocketClient;
import edu.upb.chatupb_v2.bl.db.BlacklistDao;
import edu.upb.chatupb_v2.bl.db.ContactDao;
import edu.upb.chatupb_v2.bl.db.CacheContactDao;
import edu.upb.chatupb_v2.bl.db.IContactDao;
import edu.upb.chatupb_v2.bl.db.MessageDao;

import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatMediator extends AbstractObservable {

    private static ChatMediator instance;
    private SocketClient clienteActivo;
    private final Set<String> listaNegra;

    // Mapa para saber quién está conectado automáticamente
    private final Map<String, Boolean> contactosOnline = new ConcurrentHashMap<>();

    // PATRÓN DECORATOR
    private final IContactDao contactDao = new CacheContactDao(new ContactDao());

    private ChatMediator() {
        edu.upb.chatupb_v2.bl.db.ProfileDao.createTable();
        BlacklistDao.createTable();
        contactDao.createTable();
        MessageDao.createTable();
        listaNegra = BlacklistDao.getBlacklistedIps();
    }

    public static synchronized ChatMediator getInstance() {
        if (instance == null) {
            instance = new ChatMediator();
        }
        return instance;
    }

    public void registrarNuevoCliente(SocketClient cliente) {
        String ip = cliente.getIp();

        if (listaNegra.contains(ip)) {
            System.out.println("Intento de conexión bloqueado desde IP: " + ip);
            cliente.close();
            return;
        }

        cliente.agregarObservador(new AbstractObserver() {
            @Override
            public void update(Object event) {
                if (event instanceof String) {
                    try {
                        Message msg = MessageFactory.crearMensaje((String) event);

                        // 1. ES UN PING INVISIBLE (Actualiza el foquito verde, NO sobrescribe el nombre)
                        if (msg instanceof SaludoAmigo || msg instanceof AceptacionSaludo) {

                            // ¡AQUÍ ESTABA EL ERROR!
                            // Antes agarraba el ID de red y lo guardaba como nombre. Ya lo quitamos.
                            contactosOnline.put(ip, true);
                            actualizarListaGUI();

                            if (msg instanceof SaludoAmigo) {
                                // Respondemos el ping en silencio
                                cliente.send(new AceptacionSaludo("ID").generarTrama());
                            }
                        }
                        // 2. ES UN MENSAJE DE CHAT REAL (Toma el control de la pantalla)
                        else {
                            if (clienteActivo != null && !clienteActivo.getIp().equals(ip)) {
                                clienteActivo.close();
                            }
                            clienteActivo = cliente;
                            procesarMensajeEntrante(msg, cliente);
                        }
                    } catch (Exception e) {
                        System.err.println("Trama irreconocible.");
                    }
                } else if (event.equals("DESCONEXION")) {
                    contactosOnline.put(ip, false);
                    actualizarListaGUI();
                    if (clienteActivo != null && clienteActivo.getIp().equals(ip)) {
                        clienteActivo = null;
                    }
                }
            }
        });

        cliente.start();
    }

    public void iniciarCargaContactos(String miNombre) {
        new Thread(() -> {
            while (true) {
                List<edu.upb.chatupb_v2.bl.message.Contact> guardados = contactDao.getContacts();
                for (edu.upb.chatupb_v2.bl.message.Contact c : guardados) {
                    try {
                        if (clienteActivo != null && clienteActivo.getIp().equals(c.getIp())) continue;
                        SocketClient tempClient = new SocketClient(c.getIp());
                        registrarNuevoCliente(tempClient); // Ahora no interrumpe gracias a la lógica de arriba
                        tempClient.send(new SaludoAmigo(miNombre).generarTrama());
                    } catch (Exception e) {
                        contactosOnline.put(c.getIp(), false);
                    }
                }
                actualizarListaGUI();
                try {
                    Thread.sleep(15000);
                } catch (InterruptedException e) {
                }
            }
        }).start();
    }

    private void actualizarListaGUI() {
        List<edu.upb.chatupb_v2.bl.message.Contact> contactos = contactDao.getContacts();
        for (edu.upb.chatupb_v2.bl.message.Contact c : contactos) {
            c.setOnline(contactosOnline.getOrDefault(c.getIp(), false));
        }
        notificarObservadores(contactos);
    }

    public void conectarEInvitar(String ipDestino, String miNombre) throws Exception {
        if (listaNegra.contains(ipDestino)) {
            throw new Exception("El usuario está en tu lista negra.");
        }
        SocketClient nuevoCliente = new SocketClient(ipDestino);
        registrarNuevoCliente(nuevoCliente);
        Invitacion invitacion = new Invitacion("ID", miNombre);
        nuevoCliente.send(invitacion.generarTrama());
    }

    public void responderInvitacion(boolean aceptar, String miNombre, Invitacion inv) throws Exception {
        if (clienteActivo != null) {
            if (aceptar) {
                AceptacionInvitacion acc = new AceptacionInvitacion("ID", miNombre);
                clienteActivo.send(acc.generarTrama());
                contactosOnline.put(clienteActivo.getIp(), true);
                contactDao.addOrUpdateContact(clienteActivo.getIp(), inv.getNombre());
                actualizarListaGUI();
            } else {
                Rechazo rec = new Rechazo();
                clienteActivo.send(rec.generarTrama());
                clienteActivo.close();
                clienteActivo = null;
            }
        }
    }

    // ==== SOLUCIÓN AL 009 DE TEXTOS: Ahora se guarda con su ID ====
    public void enviarTexto(String texto, String idUsuario) throws Exception {
        if (clienteActivo != null) {
            MensajeTexto mt = new MensajeTexto(idUsuario, texto);
            clienteActivo.send(mt.generarTrama());

            // Guardamos el mensaje en la base de datos DESDE AQUÍ usando su ID real
            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    mt.getIdMensaje(),
                    clienteActivo.getIp(),
                    "Yo",
                    texto,
                    true
            );
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

    public void enviarMensajeImagen(MensajeImagen msg) throws Exception {
        if (clienteActivo != null) {
            clienteActivo.send(msg.generarTrama());

            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    msg.getIdMensaje(),
                    clienteActivo.getIp(),
                    "Yo",
                    "[IMG]" + msg.getBase64Image(),
                    true
            );
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

    public void enviarConfirmacion(String idMensajeOriginal) throws Exception {
        if (clienteActivo != null) {
            // AHORA RESPETA EL FORMATO: 008|Id_Mensaje
            ConfirmacionLectura conf = new ConfirmacionLectura(idMensajeOriginal);
            clienteActivo.send(conf.generarTrama());
        }
    }

    public void enviarEliminacionMensaje(String idMensaje) throws Exception {
        if (clienteActivo != null) {
            EliminarMensaje eliminarMsg = new EliminarMensaje(idMensaje);
            clienteActivo.send(eliminarMsg.generarTrama());

            edu.upb.chatupb_v2.bl.db.MessageDao.deleteMessage(idMensaje);
        }
    }

    private void procesarMensajeEntrante(Message msg, SocketClient sender) {
        String senderIp = sender.getIp();

        if (msg instanceof Invitacion) {
            Invitacion inv = (Invitacion) msg;
            contactosOnline.put(senderIp, true);
            contactDao.addOrUpdateContact(senderIp, inv.getNombre());
            actualizarListaGUI();

        } else if (msg instanceof AceptacionInvitacion) {
            AceptacionInvitacion acc = (AceptacionInvitacion) msg;
            contactosOnline.put(senderIp, true);
            contactDao.addOrUpdateContact(senderIp, acc.getNombre());
            actualizarListaGUI();

        } else if (msg instanceof Rechazo || msg instanceof RechazoSaludo) {
            contactosOnline.put(senderIp, false);
            actualizarListaGUI();
            this.clienteActivo = null;

        } else if (msg instanceof MensajeTexto) {
            this.clienteActivo = sender;
            MensajeTexto txtMsg = (MensajeTexto) msg;

            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    txtMsg.getIdMensaje(),
                    sender.getIp(),
                    contactDao.getContactNameByIp(sender.getIp()),
                    txtMsg.getTexto(),
                    false
            );

        } else if (msg instanceof MensajeImagen) {
            this.clienteActivo = sender;
            MensajeImagen imgMsg = (MensajeImagen) msg;

            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    imgMsg.getIdMensaje(),
                    sender.getIp(),
                    contactDao.getContactNameByIp(sender.getIp()),
                    "[IMG]" + imgMsg.getBase64Image(),
                    false
            );
            notificarObservadores(msg);
            return;

        } else if (msg instanceof EliminarMensaje) {
            EliminarMensaje eliminarMsg = (EliminarMensaje) msg;
            edu.upb.chatupb_v2.bl.db.MessageDao.deleteMessage(eliminarMsg.getIdMensajeAEliminar());
            notificarObservadores(msg);
            return;
        } else if (msg instanceof Zumbido) {
            this.clienteActivo = sender;
            notificarObservadores(msg); // Avisamos a la UI para que tiemble
            return;
        } else if (msg instanceof CambioTema) {
            this.clienteActivo = sender;
            notificarObservadores(msg); // Avisamos a la UI para que cambie los colores
            return;
        } else if (msg instanceof FijarMensaje) {
            FijarMensaje fijarMsg = (FijarMensaje) msg;
            edu.upb.chatupb_v2.bl.db.MessageDao.toggleFijarMensaje(senderIp, fijarMsg.getIdMensaje());
            notificarObservadores(msg); // Avisa a la UI que recargue
            return;
        } else if (msg instanceof MensajeUnico) {
            this.clienteActivo = sender;
            MensajeUnico mu = (MensajeUnico) msg;

            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    mu.getIdMensaje(),
                    sender.getIp(),
                    contactDao.getContactNameByIp(sender.getIp()),
                    "[UNICO]" + mu.getContenido(),
                    false
            );
            notificarObservadores(msg);
            return;

        } else if (msg instanceof ConfirmacionLectura) {
            ConfirmacionLectura conf = (ConfirmacionLectura) msg;
            // 1. Buscamos el mensaje en la BD y lo marcamos como leído (1)
            edu.upb.chatupb_v2.bl.db.MessageDao.setMensajeLeido(conf.getIdMensaje());
            // 2. Avisamos a ChatUI para que lo pinte azul
            notificarObservadores(msg);
            return;
        }

            notificarObservadores(msg);
    }

    public void enviarFijarMensaje(String ipDestino, String idMensaje) throws Exception {
        if (clienteActivo != null) {
            FijarMensaje fijarMsg = new FijarMensaje(idMensaje);
            clienteActivo.send(fijarMsg.generarTrama());

            // Lo guardamos fijado en nuestra propia base de datos
            edu.upb.chatupb_v2.bl.db.MessageDao.toggleFijarMensaje(ipDestino, idMensaje);
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

    public void enviarZumbido(String idUsuario) throws Exception {
        if (clienteActivo != null) {
            Zumbido zumbido = new Zumbido(idUsuario);
            clienteActivo.send(zumbido.generarTrama());
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

    public void enviarCambioTema(String idUsuario, int idTema) throws Exception {
        if (clienteActivo != null) {
            CambioTema temaMsg = new CambioTema(idUsuario, idTema);
            clienteActivo.send(temaMsg.generarTrama());
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

    public void enviarMensajeUnico(String contenido, String idUsuario) throws Exception {
        if (clienteActivo != null) {
            MensajeUnico mu = new MensajeUnico(idUsuario, contenido);
            clienteActivo.send(mu.generarTrama());

            // Lo guardamos temporalmente con la etiqueta [UNICO]
            edu.upb.chatupb_v2.bl.db.MessageDao.saveMessage(
                    mu.getIdMensaje(),
                    clienteActivo.getIp(),
                    "Yo",
                    "[UNICO]" + contenido,
                    true
            );
        } else {
            throw new Exception("No hay conexión activa");
        }
    }

    public void enviarConfirmacionLectura(String idMensaje) throws Exception {
        if (clienteActivo != null) {
            ConfirmacionLectura confirmacion = new ConfirmacionLectura(idMensaje);
            clienteActivo.send(confirmacion.generarTrama());
        } else {
            throw new Exception("No hay conexión activa");
        }
    }


}
