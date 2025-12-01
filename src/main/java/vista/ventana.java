package vista;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.table.*;

public class ventana extends JFrame {

    private static final long serialVersionUID = 1L;

    // Paleta clara
    private static final Color COLOR_BG = new Color(245, 247, 250);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_PRIMARY = new Color(52, 120, 246);
    private static final Color COLOR_PRIMARY_DARK = new Color(32, 90, 210);
    private static final Color COLOR_TEXT = new Color(40, 40, 40);
    private static final Color COLOR_BORDER = new Color(220, 223, 230);
    private static final Color COLOR_ROW_ALT = new Color(248, 250, 252);

    // Paleta oscura
    private static final Color DARK_BG = new Color(32, 34, 37);
    private static final Color DARK_CARD = new Color(45, 47, 51);
    private static final Color DARK_TEXT = new Color(235, 235, 235);
    private static final Color DARK_BORDER = new Color(70, 70, 75);
    private static final Color DARK_ROW_ALT = new Color(55, 57, 62);

    public JPanel contentPane;
    public JTextField txt_nombres, txt_telefono, txt_email, txt_buscar;
    public JCheckBox chb_favorito;
    @SuppressWarnings("rawtypes")
    public JComboBox cmb_categoria;
    public JButton btn_add, btn_modificar, btn_eliminar, btn_exportar, btn_importar;
    public JTable tbl_contactos;
    public DefaultTableModel modeloTabla;
    public JLabel lbl_totalContactos, lbl_favoritos, lbl_familia, lbl_amigos, lbl_trabajo;
    public JProgressBar barraProgreso;
    public JComboBox<String> cmb_idioma;

    private JPanel panelContactos;
    private JPanel panelEstadisticas;
    private JPanel panelAjustes;
    private JTabbedPane tabbedPane;

    // Labels que queremos traducir
    private JLabel lblNombres, lblTelefono, lblEmail, lblBuscar;
    private JLabel lblTituloResumen;
    private JLabel lblIdiomaAjustes, lblModoVisualizacion;

    // Bordes con título para traducirlos también
    private TitledBorder borderDatosContacto;
    private TitledBorder borderAcciones;
    private TitledBorder borderListaContactos;

    private boolean modoOscuro = false;

    public ventana() {
        setTitle("GESTION DE CONTACTOS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(1026, 748);
        setLocationRelativeTo(null);

        initComponents();
        new controlador.logica_ventana(this);
    }

    private void initComponents() {
        contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(10, 10, 10, 10));
        contentPane.setBackground(COLOR_BG);
        setContentPane(contentPane);

        tabbedPane = new JTabbedPane();
        contentPane.add(tabbedPane, BorderLayout.CENTER);

        // CONTACTOS
        panelContactos = new JPanel(new BorderLayout(10, 10));
        panelContactos.setOpaque(false);
        tabbedPane.addTab("Contactos", panelContactos);
        addContactoForm(panelContactos);
        addContactoButtons(panelContactos);
        addContactoTable(panelContactos);
        addBottomBar(panelContactos);

        // ESTADÍSTICAS
        panelEstadisticas = new JPanel();
        panelEstadisticas.setLayout(new BoxLayout(panelEstadisticas, BoxLayout.Y_AXIS));
        panelEstadisticas.setBorder(new EmptyBorder(20, 40, 20, 40));
        panelEstadisticas.setOpaque(false);
        tabbedPane.addTab("Estadísticas", panelEstadisticas);
        addEstadisticasContent(panelEstadisticas);

        // AJUSTES
        panelAjustes = new JPanel();
        panelAjustes.setLayout(new BoxLayout(panelAjustes, BoxLayout.Y_AXIS));
        panelAjustes.setBorder(new EmptyBorder(20, 40, 20, 40));
        panelAjustes.setOpaque(false);
        tabbedPane.addTab("Ajustes", panelAjustes);
        addAjustesContent(panelAjustes);

        asignarIconos();
        aplicarTema(false);   // modo claro por defecto
        setTextosEs();        // idioma español por defecto
    }

    // ---------- FORMULARIO ----------
    private void addContactoForm(JPanel parent) {
        JPanel panelDatos = new JPanel(new GridBagLayout());
        panelDatos.setBackground(COLOR_CARD);
        borderDatosContacto = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                "Datos del contacto"
        );
        panelDatos.setBorder(borderDatosContacto);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        lblNombres = new JLabel("NOMBRES:");
        lblNombres.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNombres.setForeground(COLOR_TEXT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        panelDatos.add(lblNombres, gbc);

        txt_nombres = new JTextField();
        txt_nombres.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelDatos.add(txt_nombres, gbc);

        lblTelefono = new JLabel("TELEFONO:");
        lblTelefono.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTelefono.setForeground(COLOR_TEXT);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        panelDatos.add(lblTelefono, gbc);

        txt_telefono = new JTextField();
        txt_telefono.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelDatos.add(txt_telefono, gbc);

        lblEmail = new JLabel("EMAIL:");
        lblEmail.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEmail.setForeground(COLOR_TEXT);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        panelDatos.add(lblEmail, gbc);

        txt_email = new JTextField();
        txt_email.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelDatos.add(txt_email, gbc);

        chb_favorito = new JCheckBox("CONTACTO FAVORITO");
        chb_favorito.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chb_favorito.setOpaque(false);
        chb_favorito.setForeground(COLOR_TEXT);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        panelDatos.add(chb_favorito, gbc);

        cmb_categoria = new JComboBox<>();
        cmb_categoria.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelDatos.add(cmb_categoria, gbc);
        initCategorias();

        parent.add(panelDatos, BorderLayout.NORTH);
    }

    // ---------- BOTONES ----------
    private void addContactoButtons(JPanel parent) {
        JPanel panelAcciones = new JPanel();
        panelAcciones.setLayout(new BoxLayout(panelAcciones, BoxLayout.Y_AXIS));
        borderAcciones = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                "Acciones"
        );
        panelAcciones.setBorder(borderAcciones);
        panelAcciones.setBackground(COLOR_CARD);
        panelAcciones.setPreferredSize(new Dimension(190, 0));

        btn_add = new JButton("AGREGAR");
        stylePrimaryButton(btn_add);

        btn_modificar = new JButton("MODIFICAR");
        styleSecondaryButton(btn_modificar);

        btn_eliminar = new JButton("ELIMINAR");
        styleDangerButton(btn_eliminar);

        panelAcciones.add(Box.createVerticalStrut(10));
        panelAcciones.add(btn_add);
        panelAcciones.add(Box.createVerticalStrut(10));
        panelAcciones.add(btn_modificar);
        panelAcciones.add(Box.createVerticalStrut(10));
        panelAcciones.add(btn_eliminar);
        panelAcciones.add(Box.createVerticalGlue());

        parent.add(panelAcciones, BorderLayout.EAST);
    }

    private void stylePrimaryButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(Color.WHITE);
        b.setForeground(COLOR_TEXT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARY_DARK, 2));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 45));
        b.setMaximumSize(new Dimension(170, 50));
    }

    private void styleSecondaryButton(JButton b) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(Color.WHITE);
        b.setForeground(COLOR_PRIMARY_DARK);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARY_DARK, 2));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 45));
        b.setMaximumSize(new Dimension(170, 50));
    }

    private void styleDangerButton(JButton b) {
        Color red = new Color(220, 76, 76);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(Color.WHITE);
        b.setForeground(COLOR_TEXT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(red, 2));
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 45));
        b.setMaximumSize(new Dimension(170, 50));
    }

    // ---------- TABLA ----------
    private void addContactoTable(JPanel parent) {
        String[] columnas = {"NOMBRE", "TELEFONO", "EMAIL", "CATEGORIA", "FAVORITO"};
        modeloTabla = new DefaultTableModel(null, columnas);
        tbl_contactos = new JTable(modeloTabla);

        tbl_contactos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tbl_contactos.setRowHeight(24);
        tbl_contactos.setFillsViewportHeight(true);
        tbl_contactos.setSelectionBackground(new Color(224, 235, 255));
        tbl_contactos.setSelectionForeground(COLOR_TEXT);
        tbl_contactos.setGridColor(COLOR_BORDER);

        JTableHeader header = tbl_contactos.getTableHeader();
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(240, 240, 240));
        header.setForeground(COLOR_TEXT);
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.LEFT);

        tbl_contactos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    if (modoOscuro) {
                        c.setBackground(row % 2 == 0 ? DARK_CARD : DARK_ROW_ALT);
                        c.setForeground(DARK_TEXT);
                    } else {
                        c.setBackground(row % 2 == 0 ? Color.WHITE : COLOR_ROW_ALT);
                        c.setForeground(COLOR_TEXT);
                    }
                } else {
                    if (modoOscuro) {
                        c.setBackground(new Color(70, 95, 130));
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(224, 235, 255));
                        c.setForeground(COLOR_TEXT);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tbl_contactos);
        borderListaContactos = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                "Lista de contactos"
        );
        scrollPane.setBorder(borderListaContactos);

        parent.add(scrollPane, BorderLayout.CENTER);
    }

    // ---------- BARRA INFERIOR ----------
    private void addBottomBar(JPanel parent) {
        JPanel panelInferior = new JPanel(new BorderLayout(5, 5));
        panelInferior.setOpaque(false);

        barraProgreso = new JProgressBar();
        barraProgreso.setStringPainted(true);
        barraProgreso.setPreferredSize(new Dimension(100, 20));
        barraProgreso.setForeground(COLOR_PRIMARY);
        panelInferior.add(barraProgreso, BorderLayout.NORTH);

        JPanel panelBuscar = new JPanel(new BorderLayout(5, 5));
        panelBuscar.setOpaque(false);
        lblBuscar = new JLabel("BUSCAR CONTACTO:");
        lblBuscar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBuscar.setForeground(COLOR_TEXT);
        panelBuscar.add(lblBuscar, BorderLayout.WEST);

        txt_buscar = new JTextField();
        txt_buscar.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelBuscar.add(txt_buscar, BorderLayout.CENTER);

        panelInferior.add(panelBuscar, BorderLayout.SOUTH);
        parent.add(panelInferior, BorderLayout.SOUTH);
    }

    // ---------- ESTADÍSTICAS ----------
    private void addEstadisticasContent(JPanel panel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(20, 20, 20, 20)
        ));

        Font titleFont = new Font("Segoe UI", Font.BOLD, 20);
        Font labelFont = new Font("Segoe UI", Font.PLAIN, 16);

        lblTituloResumen = new JLabel("Resumen de contactos");
        lblTituloResumen.setFont(titleFont);
        lblTituloResumen.setForeground(COLOR_TEXT);
        lblTituloResumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblTituloResumen);
        card.add(Box.createVerticalStrut(15));

        lbl_totalContactos = new JLabel("Total de contactos:");
        lbl_totalContactos.setFont(labelFont);
        lbl_totalContactos.setForeground(COLOR_TEXT);
        lbl_totalContactos.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl_totalContactos);

        lbl_favoritos = new JLabel("Favoritos:");
        lbl_favoritos.setFont(labelFont);
        lbl_favoritos.setForeground(COLOR_TEXT);
        lbl_favoritos.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl_favoritos);

        lbl_familia = new JLabel("Familia:");
        lbl_familia.setFont(labelFont);
        lbl_familia.setForeground(COLOR_TEXT);
        lbl_familia.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl_familia);

        lbl_amigos = new JLabel("Amigos:");
        lbl_amigos.setFont(labelFont);
        lbl_amigos.setForeground(COLOR_TEXT);
        lbl_amigos.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl_amigos);

        lbl_trabajo = new JLabel("Trabajo:");
        lbl_trabajo.setFont(labelFont);
        lbl_trabajo.setForeground(COLOR_TEXT);
        lbl_trabajo.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lbl_trabajo);

        card.add(Box.createVerticalStrut(25));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelBotones.setOpaque(false);

        btn_exportar = new JButton("Exportar a CSV");
        styleSecondaryButton(btn_exportar);

        btn_importar = new JButton("Importar desde JSON");
        styleSecondaryButton(btn_importar);

        panelBotones.add(btn_exportar);
        panelBotones.add(btn_importar);
        panelBotones.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(panelBotones);
        card.add(Box.createVerticalGlue());

        panel.add(card);
    }

    // ---------- AJUSTES ----------
    private void addAjustesContent(JPanel panel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                new EmptyBorder(20, 20, 20, 20)
        ));

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);

        JPanel panelIdioma = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelIdioma.setOpaque(false);
        lblIdiomaAjustes = new JLabel("Seleccionar Idioma:");
        lblIdiomaAjustes.setFont(labelFont);
        lblIdiomaAjustes.setForeground(COLOR_TEXT);
        panelIdioma.add(lblIdiomaAjustes);

        cmb_idioma = new JComboBox<>();
        cmb_idioma.setPreferredSize(new Dimension(200, 28));
        cmb_idioma.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelIdioma.add(cmb_idioma);
        String[] idiomas = {"Español", "Inglés", "Portugués"};
        for (String idioma : idiomas) cmb_idioma.addItem(idioma);

        // Cambiar idioma cuando el usuario elige otro
        cmb_idioma.addActionListener(e -> cambiarIdioma());

        card.add(panelIdioma);
        card.add(Box.createVerticalStrut(15));

        JPanel panelModo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelModo.setOpaque(false);
        lblModoVisualizacion = new JLabel("Modo de visualización:");
        lblModoVisualizacion.setFont(labelFont);
        lblModoVisualizacion.setForeground(COLOR_TEXT);
        panelModo.add(lblModoVisualizacion);

        JRadioButton rbtnClaro = new JRadioButton("Claro", true);
        JRadioButton rbtnOscuro = new JRadioButton("Oscuro");
        rbtnClaro.setOpaque(false);
        rbtnOscuro.setOpaque(false);

        panelModo.add(rbtnClaro);
        panelModo.add(rbtnOscuro);

        ButtonGroup grupoModo = new ButtonGroup();
        grupoModo.add(rbtnClaro);
        grupoModo.add(rbtnOscuro);

        rbtnClaro.addActionListener(e -> aplicarTema(false));
        rbtnOscuro.addActionListener(e -> aplicarTema(true));

        card.add(panelModo);
        card.add(Box.createVerticalGlue());

        panel.add(card);
    }

    // ---------- TEMA CLARO/OSCURO ----------
    private void aplicarTema(boolean oscuro) {
        modoOscuro = oscuro;

        Color fondoGlobal = oscuro ? DARK_BG : COLOR_BG;
        Color card = oscuro ? DARK_CARD : COLOR_CARD;
        Color texto = oscuro ? DARK_TEXT : COLOR_TEXT;
        Color borde = oscuro ? DARK_BORDER : COLOR_BORDER;

        // Fondo principal y pestañas
        contentPane.setBackground(fondoGlobal);
        panelContactos.setBackground(fondoGlobal);
        panelEstadisticas.setBackground(fondoGlobal);
        panelAjustes.setBackground(fondoGlobal);

        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            tabbedPane.setBackgroundAt(i, fondoGlobal);
            tabbedPane.setForegroundAt(i, texto);
        }

        aplicarTemaEnPanel(panelContactos, card, texto, borde, oscuro);
        aplicarTemaEnPanel(panelEstadisticas, card, texto, borde, oscuro);
        aplicarTemaEnPanel(panelAjustes, card, texto, borde, oscuro);

        // Tabla
        if (tbl_contactos != null) {
            tbl_contactos.setForeground(texto);
            tbl_contactos.setGridColor(borde);

            JTableHeader header = tbl_contactos.getTableHeader();
            if (oscuro) {
                header.setBackground(new Color(58, 60, 67));
                header.setForeground(DARK_TEXT);
            } else {
                header.setBackground(new Color(240, 240, 240));
                header.setForeground(COLOR_TEXT);
            }

            Component parent = tbl_contactos.getParent();
            if (parent != null && parent.getParent() instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) parent.getParent();
                sp.getViewport().setBackground(card);
                sp.setBorder(borderListaContactos);
            }
        }

        if (barraProgreso != null) {
            barraProgreso.setBackground(card);
            barraProgreso.setForeground(COLOR_PRIMARY);
        }

        repaint();
    }

    private void aplicarTemaEnPanel(Container cont, Color card, Color texto, Color borde, boolean oscuro) {

        if (cont != panelContactos && cont != panelEstadisticas && cont != panelAjustes) {
            cont.setBackground(card);
        }

        if (cont instanceof JPanel) {
            if (((JPanel) cont).getBorder() instanceof TitledBorder) {
                TitledBorder tb = (TitledBorder) ((JPanel) cont).getBorder();
                tb.setTitleColor(texto);
                tb.setBorder(BorderFactory.createLineBorder(borde));
            } else if (((JPanel) cont).getBorder() instanceof CompoundBorder) {
                CompoundBorder cb = (CompoundBorder) ((JPanel) cont).getBorder();
                if (cb.getOutsideBorder() instanceof TitledBorder) {
                    TitledBorder tb = (TitledBorder) cb.getOutsideBorder();
                    tb.setTitleColor(texto);
                    tb.setBorder(BorderFactory.createLineBorder(borde));
                }
            }
        }

        for (Component comp : cont.getComponents()) {
            if (comp instanceof JPanel) {
                aplicarTemaEnPanel((Container) comp, card, texto, borde, oscuro);

            } else if (comp instanceof JLabel ||
                       comp instanceof JCheckBox ||
                       comp instanceof JRadioButton) {

                comp.setForeground(texto);

            } else if (comp instanceof JTextField ||
                       comp instanceof JComboBox ||
                       comp instanceof JProgressBar) {

                comp.setBackground(oscuro ? DARK_CARD : COLOR_CARD);
                comp.setForeground(texto);

            } else if (comp instanceof JButton) {
                JButton b = (JButton) comp;

                if (oscuro) {
                    if (b == btn_eliminar) {
                        b.setBackground(new Color(220, 76, 76));
                        b.setBorder(BorderFactory.createLineBorder(new Color(200, 60, 60), 2));
                    } else {
                        b.setBackground(COLOR_PRIMARY);
                        b.setBorder(BorderFactory.createLineBorder(COLOR_PRIMARY_DARK, 2));
                    }
                    b.setForeground(Color.WHITE);
                } else {
                    if (b == btn_add) {
                        stylePrimaryButton(b);
                    } else if (b == btn_eliminar) {
                        styleDangerButton(b);
                    } else {
                        styleSecondaryButton(b);
                    }
                }
            }
        }
    }

    // ---------- IDIOMAS ----------
    private void cambiarIdioma() {
        String seleccionado = (String) cmb_idioma.getSelectedItem();
        if (seleccionado == null) return;

        switch (seleccionado) {
            case "Inglés":
                setTextosEn();
                break;
            case "Portugués":
                setTextosPt();
                break;
            default:
                setTextosEs();
                break;
        }

        // Actualizar cabeceras de la tabla
        if (tbl_contactos != null) {
            tbl_contactos.getTableHeader().repaint();
        }

        revalidate();
        repaint();
    }

    private void setTextosEs() {
        setTitle("GESTION DE CONTACTOS");

        // Pestañas
        tabbedPane.setTitleAt(0, "Contactos");
        tabbedPane.setTitleAt(1, "Estadísticas");
        tabbedPane.setTitleAt(2, "Ajustes");

        // Labels principales
        lblNombres.setText("NOMBRES:");
        lblTelefono.setText("TELEFONO:");
        lblEmail.setText("EMAIL:");
        lblBuscar.setText("BUSCAR CONTACTO:");

        borderDatosContacto.setTitle("Datos del contacto");
        borderAcciones.setTitle("Acciones");
        borderListaContactos.setTitle("Lista de contactos");

        // Estadísticas
        lblTituloResumen.setText("Resumen de contactos");
        lbl_totalContactos.setText("Total de contactos:");
        lbl_favoritos.setText("Favoritos:");
        lbl_familia.setText("Familia:");
        lbl_amigos.setText("Amigos:");
        lbl_trabajo.setText("Trabajo:");

        // Ajustes
        lblIdiomaAjustes.setText("Seleccionar Idioma:");
        lblModoVisualizacion.setText("Modo de visualización:");

        // Botones
        btn_add.setText("AGREGAR");
        btn_modificar.setText("MODIFICAR");
        btn_eliminar.setText("ELIMINAR");
        btn_exportar.setText("Exportar a CSV");
        btn_importar.setText("Importar desde JSON");

        // Encabezados tabla
        if (tbl_contactos != null) {
            TableColumnModel cm = tbl_contactos.getColumnModel();
            cm.getColumn(0).setHeaderValue("NOMBRE");
            cm.getColumn(1).setHeaderValue("TELEFONO");
            cm.getColumn(2).setHeaderValue("EMAIL");
            cm.getColumn(3).setHeaderValue("CATEGORIA");
            cm.getColumn(4).setHeaderValue("FAVORITO");
        }
    }

    private void setTextosEn() {
        setTitle("CONTACT MANAGEMENT");

        tabbedPane.setTitleAt(0, "Contacts");
        tabbedPane.setTitleAt(1, "Statistics");
        tabbedPane.setTitleAt(2, "Settings");

        lblNombres.setText("FIRST NAME:");
        lblTelefono.setText("PHONE:");
        lblEmail.setText("EMAIL:");
        lblBuscar.setText("SEARCH CONTACT:");

        borderDatosContacto.setTitle("Contact details");
        borderAcciones.setTitle("Actions");
        borderListaContactos.setTitle("Contact list");

        lblTituloResumen.setText("Contacts summary");
        lbl_totalContactos.setText("Total contacts:");
        lbl_favoritos.setText("Favorites:");
        lbl_familia.setText("Family:");
        lbl_amigos.setText("Friends:");
        lbl_trabajo.setText("Work:");

        lblIdiomaAjustes.setText("Select language:");
        lblModoVisualizacion.setText("Display mode:");

        btn_add.setText("ADD");
        btn_modificar.setText("EDIT");
        btn_eliminar.setText("DELETE");
        btn_exportar.setText("Export to CSV");
        btn_importar.setText("Import from JSON");

        if (tbl_contactos != null) {
            TableColumnModel cm = tbl_contactos.getColumnModel();
            cm.getColumn(0).setHeaderValue("NAME");
            cm.getColumn(1).setHeaderValue("PHONE");
            cm.getColumn(2).setHeaderValue("EMAIL");
            cm.getColumn(3).setHeaderValue("CATEGORY");
            cm.getColumn(4).setHeaderValue("FAVORITE");
        }
    }

    private void setTextosPt() {
        setTitle("GERENCIAMENTO DE CONTATOS");

        tabbedPane.setTitleAt(0, "Contatos");
        tabbedPane.setTitleAt(1, "Estatísticas");
        tabbedPane.setTitleAt(2, "Configurações");

        lblNombres.setText("NOME:");
        lblTelefono.setText("TELEFONE:");
        lblEmail.setText("EMAIL:");
        lblBuscar.setText("BUSCAR CONTATO:");

        borderDadosContatoSet();
        lblTituloResumen.setText("Resumo de contatos");
        lbl_totalContactos.setText("Total de contatos:");
        lbl_favoritos.setText("Favoritos:");
        lbl_familia.setText("Família:");
        lbl_amigos.setText("Amigos:");
        lbl_trabajo.setText("Trabalho:");

        lblIdiomaAjustes.setText("Selecionar idioma:");
        lblModoVisualizacion.setText("Modo de visualização:");

        btn_add.setText("ADICIONAR");
        btn_modificar.setText("EDITAR");
        btn_eliminar.setText("EXCLUIR");
        btn_exportar.setText("Exportar para CSV");
        btn_importar.setText("Importar de JSON");

        if (tbl_contactos != null) {
            TableColumnModel cm = tbl_contactos.getColumnModel();
            cm.getColumn(0).setHeaderValue("NOME");
            cm.getColumn(1).setHeaderValue("TELEFONE");
            cm.getColumn(2).setHeaderValue("EMAIL");
            cm.getColumn(3).setHeaderValue("CATEGORIA");
            cm.getColumn(4).setHeaderValue("FAVORITO");
        }
    }

    // helper para no repetir texto portugués en el borde
    private void borderDadosContatoSet() {
        borderDatosContacto.setTitle("Dados do contato");
        borderAcciones.setTitle("Ações");
        borderListaContactos.setTitle("Lista de contatos");
    }

    // ---------- CATEGORÍAS E ICONOS ----------
    @SuppressWarnings("unchecked")
    private void initCategorias() {
        String[] categorias = {"Elija una Categoria", "Familia", "Amigos", "Trabajo"};
        for (String categoria : categorias) cmb_categoria.addItem(categoria);
    }

    private void asignarIconos() {
        asignarIconoAButton(btn_add, "/icons/agregar.png");
        asignarIconoAButton(btn_modificar, "/icons/modificar.png");
        asignarIconoAButton(btn_eliminar, "/icons/eliminar.png");
    }

    private void asignarIconoAButton(JButton boton, String rutaIcono) {
        try {
            java.net.URL location = getClass().getResource(rutaIcono);
            if (location != null) {
                ImageIcon icono = new ImageIcon(location);
                ImageIcon iconoEscalado = new ImageIcon(
                        icono.getImage().getScaledInstance(26, 26, Image.SCALE_SMOOTH));
                boton.setIcon(iconoEscalado);
                boton.setHorizontalTextPosition(SwingConstants.RIGHT);
                boton.setIconTextGap(8);
            } else {
                System.out.println("No se encontró el icono en la ruta: " + rutaIcono);
            }
        } catch (Exception e) {
            System.out.println("Error al cargar el icono: " + e.getMessage());
        }
    }
}
