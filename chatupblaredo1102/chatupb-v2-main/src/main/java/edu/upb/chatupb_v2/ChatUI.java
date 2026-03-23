package edu.upb.chatupb_v2;

import edu.upb.chatupb_v2.bl.mediator.ChatMediator;
import edu.upb.chatupb_v2.bl.message.*;
import edu.upb.chatupb_v2.bl.message.Contact;
import edu.upb.chatupb_v2.bl.observer.AbstractObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ChatUI extends JFrame {

    private Color COLOR_PRIMARIO_BLUE = new Color(0, 43, 92);
    private Color COLOR_SECUNDARIO_WHITE = Color.WHITE;
    private Color COLOR_BG_LIGHT = new Color(240, 244, 248);
    private Color COLOR_BURBUJA_MIA = new Color(210, 230, 255);
    private Color COLOR_BURBUJA_OTRO = Color.WHITE;
    private Color COLOR_TEXT_BLUE = new Color(0, 30, 70);
    private Color COLOR_TEXT_GENERAL = Color.BLACK;

    private JTextField txtIpDestino;
    private JTextField txtMiNombre;
    private JButton btnConectar;
    private JLabel lblEstado;

    private JPanel panelMensajes;
    private JScrollPane scrollChat;

    private JPanel headerIzq;
    private JPanel panelConexion;
    private JPanel headerDer;
    private JPanel panelInf;
    private JPanel panelIzquierdo;
    private static boolean yaPregunto = false;    private JPanel panelBannerFijado;
    private JLabel lblTextoFijado;

    private JTextField txtMensaje;
    private JButton btnEnviar;

    private DefaultListModel<Contact> modeloContactos;
    private JList<Contact> listaContactos;

    private int temaActual = 1;

    public ChatUI() {
        String miNombre = edu.upb.chatupb_v2.bl.db.ProfileDao.getName();

        if (miNombre == null) {
            miNombre = "Usuario";
        }

        configurarVentana(miNombre);

        ChatMediator.getInstance().agregarObservador(new AbstractObserver() {
            @Override
            public void update(Object event) {
                SwingUtilities.invokeLater(() -> {
                    if (event instanceof Message) {
                        procesarMensajeNotificado((Message) event);
                    } else if (event instanceof List) {
                        actualizarListaContactos((List<Contact>) event);
                    }
                });
            }
        });

        ChatMediator.getInstance().iniciarCargaContactos(miNombre);
    }

    private void configurarVentana(String miNombreStr) {
        setTitle("Chat P2P - Profesional");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setPreferredSize(new Dimension(320, 0));
        panelIzquierdo.setBorder(new MatteBorder(0, 0, 0, 1, new Color(200, 200, 200)));

        headerIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        headerIzq.setBackground(COLOR_PRIMARIO_BLUE);
        headerIzq.setPreferredSize(new Dimension(320, 70));
        headerIzq.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel lblLogo = new JLabel();
        try {
            java.net.URL imgURL = ChatUI.class.getResource("logo.png");
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image scaledImage = icon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
                lblLogo.setIcon(new ImageIcon(scaledImage));
            } else {
                lblLogo.setIcon(new AvatarIcon(miNombreStr));
            }
        } catch (Exception e) {
            lblLogo.setIcon(new AvatarIcon(miNombreStr));
        }

        txtMiNombre = new JTextField(miNombreStr);
        txtMiNombre.setEditable(false);
        txtMiNombre.setBorder(null);
        txtMiNombre.setOpaque(false);
        txtMiNombre.setForeground(COLOR_SECUNDARIO_WHITE);
        txtMiNombre.setFont(new Font("SansSerif", Font.BOLD, 18));

        headerIzq.add(lblLogo);
        headerIzq.add(txtMiNombre);
        panelIzquierdo.add(headerIzq, BorderLayout.NORTH);

        modeloContactos = new DefaultListModel<>();
        listaContactos = new JList<>(modeloContactos);
        listaContactos.setCellRenderer(new ContactoRenderer());
        listaContactos.setBackground(COLOR_SECUNDARIO_WHITE);
        listaContactos.setSelectionBackground(new Color(220, 235, 250));
        listaContactos.setSelectionForeground(COLOR_PRIMARIO_BLUE);

        listaContactos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Contact contactoSeleccionado = listaContactos.getSelectedValue();
                    if (contactoSeleccionado != null) {
                        txtIpDestino.setText(contactoSeleccionado.getIp());
                        lblEstado.setText(contactoSeleccionado.getNombre() + " (" + contactoSeleccionado.getIp() + ")");
                        cargarHistorialChat(contactoSeleccionado.getIp());
                        btnEnviar.setEnabled(true);
                    }
                }
            }
        });

        JScrollPane scrollContactos = new JScrollPane(listaContactos);
        scrollContactos.setBorder(null);
        panelIzquierdo.add(scrollContactos, BorderLayout.CENTER);

        panelConexion = new JPanel(new BorderLayout(5, 5));
        panelConexion.setBackground(COLOR_BG_LIGHT);
        panelConexion.setBorder(new EmptyBorder(15, 15, 15, 15));

        txtIpDestino = new JTextField();
        txtIpDestino.setToolTipText("IP del contacto");
        txtIpDestino.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, Color.LIGHT_GRAY),
                new EmptyBorder(5, 5, 5, 5)));

        btnConectar = new JButton("Conectar");
        btnConectar.setBackground(COLOR_PRIMARIO_BLUE);
        btnConectar.setForeground(COLOR_SECUNDARIO_WHITE);
        btnConectar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConectar.setFocusPainted(false);

        panelConexion.add(new JLabel("Añadir IP:"), BorderLayout.WEST);
        panelConexion.add(txtIpDestino, BorderLayout.CENTER);
        panelConexion.add(btnConectar, BorderLayout.EAST);
        panelIzquierdo.add(panelConexion, BorderLayout.SOUTH);

        add(panelIzquierdo, BorderLayout.WEST);

        // --- PANEL DERECHO ---
        JPanel panelDerecho = new JPanel(new BorderLayout());

        headerDer = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        headerDer.setBackground(COLOR_SECUNDARIO_WHITE);
        headerDer.setPreferredSize(new Dimension(0, 70));
        headerDer.setBorder(new MatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        lblEstado = new JLabel("Selecciona un contacto para iniciar...");
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblEstado.setForeground(COLOR_PRIMARIO_BLUE);
        headerDer.add(lblEstado);
        panelDerecho.add(headerDer, BorderLayout.NORTH);

        panelMensajes = new JPanel();
        panelMensajes.setLayout(new BoxLayout(panelMensajes, BoxLayout.Y_AXIS));
        panelMensajes.setBackground(COLOR_BG_LIGHT);
        panelMensajes.setBorder(new EmptyBorder(10, 10, 10, 10));

        scrollChat = new JScrollPane(panelMensajes);
        scrollChat.setBorder(null);
        scrollChat.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        panelBannerFijado = new JPanel(new BorderLayout());
        panelBannerFijado.setBackground(new Color(255, 243, 205));
        panelBannerFijado.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(255, 222, 128)),
                new EmptyBorder(10, 15, 10, 15)));

        lblTextoFijado = new JLabel("📌 Mensaje fijado: ");
        lblTextoFijado.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTextoFijado.setForeground(new Color(133, 100, 4));
        panelBannerFijado.add(lblTextoFijado, BorderLayout.CENTER);
        panelBannerFijado.setVisible(false);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(panelBannerFijado, BorderLayout.NORTH);
        centerPanel.add(scrollChat, BorderLayout.CENTER);
        panelDerecho.add(centerPanel, BorderLayout.CENTER);

        panelInf = new JPanel(new BorderLayout(10, 10));
        panelInf.setBackground(COLOR_SECUNDARIO_WHITE);
        panelInf.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                new EmptyBorder(10, 15, 10, 15)));

        JButton btnCobrar = new JButton("💰 Cobrar");
        btnCobrar.setFocusPainted(false);
        btnCobrar.setBackground(new Color(245, 245, 245));
        btnCobrar.setFont(new Font("SansSerif", Font.BOLD, 13));

        txtMensaje = new JTextField();
        txtMensaje.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtMensaje.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 1, 1, 1, Color.LIGHT_GRAY),
                new EmptyBorder(8, 12, 8, 12)));

        btnEnviar = new JButton("Enviar");
        btnEnviar.setBackground(COLOR_PRIMARIO_BLUE);
        btnEnviar.setForeground(COLOR_SECUNDARIO_WHITE);
        btnEnviar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnEnviar.setEnabled(false);

        // --- BOTÓN DE BOMBA (MENSAJE ÚNICO) ---
        JToggleButton btnBomba = new JToggleButton("💣");
        btnBomba.setFocusPainted(false);
        btnBomba.setBackground(new Color(220, 53, 69)); // Rojo peligro
        btnBomba.setForeground(Color.WHITE);
        btnBomba.setToolTipText("Activar Visualización Única (012)");

        JButton btnAdjuntar = new JButton("📷");
        btnAdjuntar.setFocusPainted(false);
        btnAdjuntar.setBackground(COLOR_PRIMARIO_BLUE);
        btnAdjuntar.setForeground(COLOR_SECUNDARIO_WHITE);

        JButton btnZumbido = new JButton("🔔");
        btnZumbido.setFocusPainted(false);
        btnZumbido.setBackground(new Color(255, 193, 7));

        JButton btnTema = new JButton("🎨");
        btnTema.setFocusPainted(false);
        btnTema.setBackground(new Color(156, 39, 176));
        btnTema.setForeground(Color.WHITE);

        btnTema.addActionListener(e -> {
            String[] opciones = {"1. Clásico UPB", "2. Modo Oscuro", "3. WhatsApp", "4. Hacker Matrix", "5. Rosado"};
            String seleccion = (String) JOptionPane.showInputDialog(this, "Selecciona un tema para el chat:",
                    "Temas", JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[temaActual - 1]);

            if (seleccion != null) {
                int idNuevoTema = Integer.parseInt(seleccion.substring(0, 1));
                aplicarTema(idNuevoTema);
                try {
                    ChatMediator.getInstance().enviarCambioTema("ID", idNuevoTema);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Tema aplicado localmente. Envíe un mensaje para que se aplique al otro usuario.");
                }
            }
        });

        btnZumbido.addActionListener(e -> {
            try {
                ChatMediator.getInstance().enviarZumbido("ID");
                agregarBurbuja("🔔 Has enviado un zumbido.", 2, "", "SIN_ID",true);
                ejecutarAnimacionZumbido();
            } catch (Exception ex) { }
        });

        // Evento de Adjuntar Imagen (Con soporte para Mensaje Único)
        btnAdjuntar.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                try {
                    if (btnBomba.isSelected()) {
                        byte[] fileContent = java.nio.file.Files.readAllBytes(fileChooser.getSelectedFile().toPath());
                        String base64 = java.util.Base64.getEncoder().encodeToString(fileContent);
                        ChatMediator.getInstance().enviarMensajeUnico("[IMG]" + base64, "ID");
                        btnBomba.setSelected(false);
                        cargarHistorialChat(txtIpDestino.getText());
                    } else {
                        edu.upb.chatupb_v2.bl.command.ICommand comando =
                                new edu.upb.chatupb_v2.bl.command.EnviarImagenCommand(fileChooser.getSelectedFile(), "ID");
                        comando.execute();
                        cargarHistorialChat(txtIpDestino.getText());
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error al enviar imagen: " + ex.getMessage());
                }
            }
        });

        JPanel panelBotonesDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        panelBotonesDer.setOpaque(false);
        panelBotonesDer.add(btnBomba); // <-- BOMBA AÑADIDA
        panelBotonesDer.add(btnTema);
        panelBotonesDer.add(btnZumbido);
        panelBotonesDer.add(btnAdjuntar);
        panelBotonesDer.add(btnEnviar);

        panelInf.add(btnCobrar, BorderLayout.WEST);
        panelInf.add(txtMensaje, BorderLayout.CENTER);
        panelInf.add(panelBotonesDer, BorderLayout.EAST);

        panelDerecho.add(panelInf, BorderLayout.SOUTH);
        add(panelDerecho, BorderLayout.CENTER);

        btnConectar.addActionListener(e -> {
            try {
                ChatMediator.getInstance().conectarEInvitar(txtIpDestino.getText(), txtMiNombre.getText());
                lblEstado.setText("Conectando con: " + txtIpDestino.getText() + "...");
                btnEnviar.setEnabled(true);
            } catch (Exception ex) { }
        });

        Action accionEnviar = new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                String texto = txtMensaje.getText();
                if (texto.trim().isEmpty() || !btnEnviar.isEnabled()) return;
                try {
                    String ipDestino = txtIpDestino.getText();
                    if (btnBomba.isSelected()) {
                        ChatMediator.getInstance().enviarMensajeUnico(texto, "ID");
                        btnBomba.setSelected(false); // Se apaga la bomba después de usarla
                    } else {
                        ChatMediator.getInstance().enviarTexto(texto, "ID");
                    }
                    cargarHistorialChat(ipDestino);
                    txtMensaje.setText("");
                } catch (Exception ex) { }
            }
        };
        btnEnviar.addActionListener(accionEnviar);
        txtMensaje.addActionListener(accionEnviar);
    }

    private void aplicarTema(int idTema) {
        this.temaActual = idTema;
        switch (idTema) {
            case 1:
                COLOR_PRIMARIO_BLUE = new Color(0, 43, 92);
                COLOR_SECUNDARIO_WHITE = Color.WHITE;
                COLOR_BG_LIGHT = new Color(240, 244, 248);
                COLOR_BURBUJA_MIA = new Color(210, 230, 255);
                COLOR_BURBUJA_OTRO = Color.WHITE;
                COLOR_TEXT_BLUE = new Color(0, 30, 70);
                COLOR_TEXT_GENERAL = Color.BLACK;
                break;
            case 2:
                COLOR_PRIMARIO_BLUE = new Color(30, 30, 30);
                COLOR_SECUNDARIO_WHITE = new Color(45, 45, 45);
                COLOR_BG_LIGHT = new Color(18, 18, 18);
                COLOR_BURBUJA_MIA = new Color(0, 92, 75);
                COLOR_BURBUJA_OTRO = new Color(38, 45, 49);
                COLOR_TEXT_BLUE = Color.WHITE;
                COLOR_TEXT_GENERAL = Color.WHITE;
                break;
            case 3:
                COLOR_PRIMARIO_BLUE = new Color(7, 94, 84);
                COLOR_SECUNDARIO_WHITE = Color.WHITE;
                COLOR_BG_LIGHT = new Color(229, 221, 213);
                COLOR_BURBUJA_MIA = new Color(220, 248, 198);
                COLOR_BURBUJA_OTRO = Color.WHITE;
                COLOR_TEXT_BLUE = Color.BLACK;
                COLOR_TEXT_GENERAL = Color.BLACK;
                break;
            case 4:
                COLOR_PRIMARIO_BLUE = Color.BLACK;
                COLOR_SECUNDARIO_WHITE = Color.BLACK;
                COLOR_BG_LIGHT = Color.BLACK;
                COLOR_BURBUJA_MIA = new Color(0, 40, 0);
                COLOR_BURBUJA_OTRO = new Color(20, 20, 20);
                COLOR_TEXT_BLUE = new Color(0, 255, 0);
                COLOR_TEXT_GENERAL = new Color(0, 200, 0);
                break;
            case 5:
                COLOR_PRIMARIO_BLUE = new Color(233, 30, 99);
                COLOR_SECUNDARIO_WHITE = new Color(255, 240, 245);
                COLOR_BG_LIGHT = new Color(255, 228, 225);
                COLOR_BURBUJA_MIA = new Color(255, 182, 193);
                COLOR_BURBUJA_OTRO = Color.WHITE;
                COLOR_TEXT_BLUE = new Color(136, 14, 79);
                COLOR_TEXT_GENERAL = new Color(136, 14, 79);
                break;
        }

        headerIzq.setBackground(COLOR_PRIMARIO_BLUE);
        btnConectar.setBackground(COLOR_PRIMARIO_BLUE);
        btnEnviar.setBackground(COLOR_PRIMARIO_BLUE);
        listaContactos.setBackground(COLOR_SECUNDARIO_WHITE);
        listaContactos.setSelectionForeground(COLOR_PRIMARIO_BLUE);
        headerDer.setBackground(COLOR_SECUNDARIO_WHITE);
        lblEstado.setForeground(COLOR_PRIMARIO_BLUE);
        panelMensajes.setBackground(COLOR_BG_LIGHT);
        panelConexion.setBackground(COLOR_BG_LIGHT);
        panelInf.setBackground(COLOR_SECUNDARIO_WHITE);
        txtMiNombre.setForeground(COLOR_SECUNDARIO_WHITE);

        if (!txtIpDestino.getText().isEmpty()) {
            cargarHistorialChat(txtIpDestino.getText());
        }
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void ejecutarAnimacionZumbido() {
        final int originalX = getLocation().x;
        final int originalY = getLocation().y;
        new Thread(() -> {
            try {
                for (int i = 0; i < 25; i++) {
                    int offsetX = (Math.random() > 0.5 ? 1 : -1) * (int)(Math.random() * 15);
                    int offsetY = (Math.random() > 0.5 ? 1 : -1) * (int)(Math.random() * 15);
                    SwingUtilities.invokeLater(() -> setLocation(originalX + offsetX, originalY + offsetY));
                    Thread.sleep(30);
                }
                SwingUtilities.invokeLater(() -> setLocation(originalX, originalY));
            } catch (Exception e) {}
        }).start();
    }

    private void agregarBurbujaUnica(String contenidoOculto, int tipo, String nombreUsuario, String idMensaje,boolean leido) {
        String horaActual = new SimpleDateFormat("HH:mm").format(new Date());
        int alineacion = (tipo == 1) ? FlowLayout.RIGHT : FlowLayout.LEFT;
        JPanel linea = new JPanel(new FlowLayout(alineacion));
        linea.setOpaque(false);

        RoundedPanel panelBurbuja = new RoundedPanel(20, (tipo == 1) ? COLOR_BURBUJA_MIA : COLOR_BURBUJA_OTRO);
        panelBurbuja.setLayout(new BoxLayout(panelBurbuja, BoxLayout.Y_AXIS));
        panelBurbuja.setBorder(new EmptyBorder(10, 15, 10, 15));

        JButton btnVer = new JButton("🔒 Ver Mensaje Único");
        btnVer.setBackground(new Color(220, 53, 69));
        btnVer.setForeground(Color.WHITE);
        btnVer.setFocusPainted(false);

        btnVer.addActionListener(e -> {
            // Mostrar contenido
            if (contenidoOculto.startsWith("[IMG]")) {
                try {
                    byte[] imageBytes = java.util.Base64.getDecoder().decode(contenidoOculto.substring(5));
                    java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                    Image img = javax.imageio.ImageIO.read(bis);
                    ImageIcon icon = new ImageIcon(img.getScaledInstance(Math.min(img.getWidth(null), 500), -1, Image.SCALE_SMOOTH));
                    JOptionPane.showMessageDialog(this, new JLabel(icon), "Mensaje de Visualización Única", JOptionPane.PLAIN_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "No se pudo cargar la imagen");
                }
            } else {
                JOptionPane.showMessageDialog(this, contenidoOculto, "Mensaje de Visualización Única", JOptionPane.INFORMATION_MESSAGE);
            }

            // ¡AUTODESTRUCCIÓN (Envia 009)!
            try {
                ChatMediator.getInstance().enviarEliminacionMensaje(idMensaje);
                cargarHistorialChat(txtIpDestino.getText());
            } catch (Exception ex) {}
        });

        panelBurbuja.add(btnVer);

        JLabel lblHora = new JLabel(horaActual);
        lblHora.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblHora.setForeground(Color.GRAY);
        JPanel panelHoraYCheck = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        panelHoraYCheck.setOpaque(false);
        panelHoraYCheck.add(lblHora);
        panelHoraYCheck.setAlignmentX(Component.RIGHT_ALIGNMENT);
        panelBurbuja.add(Box.createVerticalStrut(4));
        panelBurbuja.add(panelHoraYCheck);

        if (tipo == 1) {
            linea.add(panelBurbuja);
        } else {
            String nombreA = (nombreUsuario == null || nombreUsuario.trim().isEmpty()) ? "A" : nombreUsuario;
            linea.add(new JLabel(new AvatarIcon(nombreA)));
            linea.add(Box.createHorizontalStrut(8));
            linea.add(panelBurbuja);
        }
        panelMensajes.add(linea);
        panelMensajes.add(Box.createVerticalStrut(5));
    }

    private void agregarBurbuja(String texto, int tipo, String nombreUsuario, String idMensaje,boolean leido) {
        String horaActual = new SimpleDateFormat("HH:mm").format(new Date());
        int alineacion = (tipo == 1) ? FlowLayout.RIGHT : (tipo == 0 ? FlowLayout.LEFT : FlowLayout.CENTER);
        JPanel linea = new JPanel(new FlowLayout(alineacion));
        linea.setOpaque(false);

        if (tipo == 2) {
            JLabel lblSistema = new JLabel(texto + " (" + horaActual + ")");
            lblSistema.setForeground(Color.GRAY);
            lblSistema.setFont(new Font("SansSerif", Font.ITALIC, 12));
            linea.add(lblSistema);
        } else {
            RoundedPanel panelBurbuja = new RoundedPanel(20, (tipo == 1) ? COLOR_BURBUJA_MIA : COLOR_BURBUJA_OTRO);
            panelBurbuja.setLayout(new BoxLayout(panelBurbuja, BoxLayout.Y_AXIS));
            panelBurbuja.setBorder(new EmptyBorder(10, 15, 10, 15));

            JLabel lblTexto = new JLabel("<html><p style=\"width: 220px;\">" + texto + "</p></html>");
            lblTexto.setFont(new Font("SansSerif", Font.PLAIN, 15));
            lblTexto.setForeground((tipo == 1) ? COLOR_TEXT_BLUE : COLOR_TEXT_GENERAL);

            JLabel lblHora = new JLabel(horaActual);
            lblHora.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblHora.setForeground(Color.GRAY);

            JPanel panelHoraYCheck = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            panelHoraYCheck.setOpaque(false);
            panelHoraYCheck.add(lblHora);

            if (tipo == 1) { // 1 significa que yo lo envié
                JLabel lblCheck = new JLabel("✓✓");
                if (leido) {
                    lblCheck.setForeground(new Color(52, 183, 241)); // AZUL WHATSAPP
                } else {
                    lblCheck.setForeground(Color.GRAY); // GRIS
                }
                lblCheck.setFont(new Font("SansSerif", Font.BOLD, 12));
                panelHoraYCheck.add(lblCheck); // Asegúrate de agregarlo a tu panel de hora
            }
            panelHoraYCheck.setAlignmentX(Component.RIGHT_ALIGNMENT);

            panelBurbuja.add(lblTexto);
            panelBurbuja.add(Box.createVerticalStrut(4));
            panelBurbuja.add(panelHoraYCheck);

            if (idMensaje != null && !idMensaje.equals("SIN_ID") && tipo == 1) {
                panelBurbuja.setCursor(new Cursor(Cursor.HAND_CURSOR));
                panelBurbuja.addMouseListener(new MouseAdapter() {
                    private void mostrarMenu(MouseEvent e) {
                        if (e.isPopupTrigger()) {
                            JPopupMenu menu = new JPopupMenu();
                            JMenuItem itemFijar = new JMenuItem("📌 Fijar / Desfijar (011)");
                            itemFijar.addActionListener(ev -> {
                                try {
                                    ChatMediator.getInstance().enviarFijarMensaje(txtIpDestino.getText(), idMensaje);
                                    cargarHistorialChat(txtIpDestino.getText());
                                } catch(Exception ex) {}
                            });
                            menu.add(itemFijar);

                            JMenuItem itemEliminar = new JMenuItem("🗑️ Eliminar para todos (009)");
                            itemEliminar.addActionListener(ev -> {
                                try {
                                    ChatMediator.getInstance().enviarEliminacionMensaje(idMensaje);
                                    cargarHistorialChat(txtIpDestino.getText());
                                } catch(Exception ex) {}
                            });
                            menu.add(itemEliminar);
                            menu.show(e.getComponent(), e.getX(), e.getY());
                        }
                    }
                    @Override public void mousePressed(MouseEvent e) { mostrarMenu(e); }
                    @Override public void mouseReleased(MouseEvent e) { mostrarMenu(e); }
                });
            }

            if (tipo == 1) {
                linea.add(panelBurbuja);
            } else {
                String nombreA = (nombreUsuario == null || nombreUsuario.trim().isEmpty()) ? "A" : nombreUsuario;
                linea.add(new JLabel(new AvatarIcon(nombreA)));
                linea.add(Box.createHorizontalStrut(8));
                linea.add(panelBurbuja);
            }
        }
        panelMensajes.add(linea);
        panelMensajes.add(Box.createVerticalStrut(5));
    }

    private void agregarBurbujaImagen(Image imgOriginal, int tipo, String nombreUsuario, String idMensaje, boolean leido) {
        String horaActual = new SimpleDateFormat("HH:mm").format(new Date());
        int alineacion = (tipo == 1) ? FlowLayout.RIGHT : FlowLayout.LEFT;
        JPanel linea = new JPanel(new FlowLayout(alineacion));
        linea.setOpaque(false);

        int width = imgOriginal.getWidth(null);
        int height = imgOriginal.getHeight(null);
        if (width > 250) { height = (height * 250) / width; width = 250; }
        Image scaledImg = imgOriginal.getScaledInstance(width, height, Image.SCALE_SMOOTH);

        RoundedPanel panelBurbuja = new RoundedPanel(20, (tipo == 1) ? COLOR_BURBUJA_MIA : COLOR_BURBUJA_OTRO);
        panelBurbuja.setLayout(new BoxLayout(panelBurbuja, BoxLayout.Y_AXIS));
        panelBurbuja.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblImagen = new JLabel(new ImageIcon(scaledImg));

        JLabel lblHora = new JLabel(horaActual);
        lblHora.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblHora.setForeground(Color.GRAY);
        JPanel panelHora = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        panelHora.setOpaque(false);
        panelHora.add(lblHora);
        panelHora.setAlignmentX(Component.RIGHT_ALIGNMENT);

        panelBurbuja.add(lblImagen);
        panelBurbuja.add(Box.createVerticalStrut(4));
        panelBurbuja.add(panelHora);

        if (idMensaje != null && !idMensaje.equals("SIN_ID") && tipo == 1) {
            panelBurbuja.setCursor(new Cursor(Cursor.HAND_CURSOR));
            panelBurbuja.addMouseListener(new MouseAdapter() {
                private void mostrarMenu(MouseEvent e) {
                    if (e.isPopupTrigger()) {
                        JPopupMenu menu = new JPopupMenu();
                        JMenuItem itemEliminar = new JMenuItem("🗑️ Eliminar para todos (009)");
                        itemEliminar.addActionListener(ev -> {
                            try {
                                ChatMediator.getInstance().enviarEliminacionMensaje(idMensaje);
                                cargarHistorialChat(txtIpDestino.getText());
                            } catch(Exception ex) {}
                        });
                        menu.add(itemEliminar);
                        menu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
                @Override public void mousePressed(MouseEvent e) { mostrarMenu(e); }
                @Override public void mouseReleased(MouseEvent e) { mostrarMenu(e); }
            });
        }

        if (tipo == 1) {
            linea.add(panelBurbuja);
        } else {
            String nombreA = (nombreUsuario == null || nombreUsuario.trim().isEmpty()) ? "A" : nombreUsuario;
            linea.add(new JLabel(new AvatarIcon(nombreA)));
            linea.add(Box.createHorizontalStrut(8));
            linea.add(panelBurbuja);
        }
        panelMensajes.add(linea);
        panelMensajes.add(Box.createVerticalStrut(5));
    }

    private void cargarHistorialChat(String ip) {
        panelMensajes.removeAll();
        List<String[]> historial = edu.upb.chatupb_v2.bl.db.MessageDao.getHistory(ip);

        for (String[] fila : historial) {
            String idMensaje = fila[0];
            String nombreBD = fila[1];
            String texto = fila[2];
            boolean esMio = fila[3].equals("true");

            // Atrapamos el dato 'leido'
            boolean leido = fila.length > 4 && fila[4].equals("true");

            // ¡MAGIA 008! Si no es mío y no lo había leído, envío el 008
            if (!esMio && !leido) {
                try {
                    ChatMediator.getInstance().enviarConfirmacionLectura(idMensaje);
                    edu.upb.chatupb_v2.bl.db.MessageDao.setMensajeLeido(idMensaje);
                    leido = true; // Lo actualizamos para que ya nazca azul en mi pantalla
                } catch (Exception e) {}
            }

            if (texto != null && texto.startsWith("[UNICO]")) {
                agregarBurbujaUnica(texto.substring(7), esMio ? 1 : 0, nombreBD, idMensaje, leido);
            } else if (texto != null && texto.startsWith("[IMG]")) {
                try {
                    byte[] imageBytes = java.util.Base64.getDecoder().decode(texto.substring(5));
                    java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(imageBytes);
                    agregarBurbujaImagen(javax.imageio.ImageIO.read(bis), esMio ? 1 : 0, nombreBD, idMensaje, leido);
                } catch (Exception e) {
                    agregarBurbuja("📷 [Imagen no disponible]", esMio ? 1 : 0, nombreBD, idMensaje, leido);
                }
            } else {
                agregarBurbuja(texto, esMio ? 1 : 0, nombreBD, idMensaje, leido);
            }
        }

        String[] fijado = edu.upb.chatupb_v2.bl.db.MessageDao.getMensajeFijado(ip);
        if (fijado != null) {
            String txt = fijado[1];
            if (txt != null && txt.startsWith("[UNICO]")) txt = "💣 Mensaje Único";
            if (txt != null && txt.startsWith("[IMG]")) txt = "📷 Imagen adjunta";
            lblTextoFijado.setText("📌 " + fijado[0] + ": " + txt);
            panelBannerFijado.setVisible(true);
        } else {
            panelBannerFijado.setVisible(false);
        }

        panelMensajes.revalidate();
        panelMensajes.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollChat.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }

    private void actualizarListaContactos(List<Contact> contactos) {
        modeloContactos.clear();
        for (Contact c : contactos) { modeloContactos.addElement(c); }
    }

    private void procesarMensajeNotificado(Message msg) {

        if (msg instanceof Invitacion) {
            Invitacion inv = (Invitacion) msg;
            int resp = JOptionPane.showConfirmDialog(this, inv.getNombre() + " te invita a chatear (001). ¿Aceptar?", "Nueva Invitación", JOptionPane.YES_NO_OPTION);
            try {
                ChatMediator.getInstance().responderInvitacion(resp == JOptionPane.YES_OPTION, txtMiNombre.getText(), inv);
                if (resp == JOptionPane.YES_OPTION) {
                    lblEstado.setText(inv.getNombre() + " (Conectado)");
                    btnEnviar.setEnabled(true);
                    if (!txtIpDestino.getText().isEmpty()) cargarHistorialChat(txtIpDestino.getText());
                }
            } catch (Exception e) {}

        } else if (msg instanceof AceptacionInvitacion) {
            AceptacionInvitacion acc = (AceptacionInvitacion) msg;
            lblEstado.setText(acc.getNombre() + " (Conectado)");
            btnEnviar.setEnabled(true);
            if (!txtIpDestino.getText().isEmpty()) cargarHistorialChat(txtIpDestino.getText());

        } else if (msg instanceof AceptacionSaludo) {
            AceptacionSaludo acc = (AceptacionSaludo) msg;
            lblEstado.setText(acc.getNombre() + " (Reconectado)");
            btnEnviar.setEnabled(true);
            if (!txtIpDestino.getText().isEmpty()) cargarHistorialChat(txtIpDestino.getText());

        } else if (msg instanceof Zumbido) {
            agregarBurbuja(" Tu amigo te ha enviado un zumbido.", 2, "", "SIN_ID",true );
            ejecutarAnimacionZumbido();

        } else if (msg instanceof CambioTema) {
            CambioTema temaMsg = (CambioTema) msg;
            aplicarTema(temaMsg.getIdTema());
            agregarBurbuja(" El tema del chat fue modificado a: " + temaMsg.getIdTema(), 2, "", "SIN_ID",true);

        } else if (msg instanceof Rechazo || msg instanceof RechazoSaludo) {
            lblEstado.setText("Desconectado");
            btnEnviar.setEnabled(false);
            agregarBurbuja("La otra persona ha rechazado o cerrado la conexión.", 2, "", "SIN_ID",true);

        } else if (msg instanceof MensajeTexto || msg instanceof MensajeImagen ||
                msg instanceof EliminarMensaje || msg instanceof FijarMensaje ||
                msg instanceof MensajeUnico || msg instanceof ConfirmacionLectura) {

            if (!txtIpDestino.getText().isEmpty()) {
                cargarHistorialChat(txtIpDestino.getText());
            }
        }
    }

    private class RoundedPanel extends JPanel {
        private int radius;
        private Color backgroundColor;
        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(backgroundColor);
            graphics.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
    }

    private class AvatarIcon implements Icon {
        private final String letra;
        private final Color colorFondo;
        public AvatarIcon(String nombre) {
            this.letra = (nombre != null && !nombre.isEmpty()) ? nombre.substring(0, 1).toUpperCase() : "A";
            int hash = Math.abs(nombre != null ? nombre.hashCode() : 0);
            this.colorFondo = new Color((hash & 0xFF0000) >> 16, (hash & 0x00FF00) >> 8, hash & 0x0000FF).brighter();
        }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(colorFondo); g2.fillOval(x, y, 45, 45);
            g2.setColor(Color.WHITE); g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(letra, x + (45 - fm.stringWidth(letra)) / 2, y + (45 - fm.getAscent()) / 2 + fm.getAscent() - 2);
            g2.dispose();
        }
        @Override public int getIconWidth() { return 45; }
        @Override public int getIconHeight() { return 45; }
    }

    private class ContactoRenderer extends DefaultListCellRenderer {
        @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Contact) {
                Contact c = (Contact) value;
                label.setText(c.getNombre() + " (" + c.getIp() + ")");
                label.setIcon(new CirculoIcono(c.isOnline() ? new Color(0, 200, 80) : Color.RED));
                label.setBorder(new EmptyBorder(12, 15, 12, 15));
                label.setFont(new Font("SansSerif", Font.PLAIN, 15));
            }
            return label;
        }
    }

    private class CirculoIcono implements Icon {
        private final Color color;
        public CirculoIcono(Color color) { this.color = color; }
        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y + 2, 12, 12);
        }
        @Override public int getIconWidth() { return 15; }
        @Override public int getIconHeight() { return 15; }
    }
}