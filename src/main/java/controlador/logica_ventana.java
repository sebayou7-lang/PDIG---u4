package controlador;

import java.awt.event.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

import vista.ventana;
import modelo.*;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class logica_ventana implements ActionListener, ListSelectionListener, ItemListener {

    private static final String CATEGORIA_DEFAULT = "Elija una Categoria";

    private final ventana vista;
    private String nombres;
    private String email;
    private String telefono;
    private String categoria = "";
    private boolean favorito = false;

    private List<persona> contactos;

    private static final ExecutorService executorService = Executors.newFixedThreadPool(3);
    private final Object lock = new Object();

    public logica_ventana(ventana vista) {
        this.vista = vista;

        cargarContactos();
        inicializarListeners();
        agregarMenuContextual();
    }

    // ==========================
    //  INICIALIZACIÓN
    // ==========================

    private void inicializarListeners() {
        vista.btn_add.addActionListener(this);
        vista.btn_eliminar.addActionListener(this);
        vista.btn_modificar.addActionListener(this);
        vista.cmb_categoria.addItemListener(this);
        vista.chb_favorito.addItemListener(this);
        vista.btn_exportar.addActionListener(e -> exportarCSV());
        vista.btn_importar.addActionListener(e -> importarContactosJSON());

        // Búsqueda en tiempo real
        vista.txt_buscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { buscarContactos(); }
            @Override public void removeUpdate(DocumentEvent e) { buscarContactos(); }
            @Override public void changedUpdate(DocumentEvent e) { buscarContactos(); }
        });

        // Atajo Ctrl+S para agregar
        vista.contentPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("control S"), "agregar");
        vista.contentPane.getActionMap().put("agregar", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override
            public void actionPerformed(ActionEvent e) {
                vista.btn_add.doClick();
            }
        });
    }

    // ==========================
    //  CARGA Y TABLA
    // ==========================

    private void cargarContactos() {
        personaDAO dao = new personaDAO(new persona());
        List<persona> leidos = dao.leerArchivo();
        if (leidos == null) {
            contactos = new ArrayList<>();
        } else {
            contactos = leidos;
        }
        actualizarTabla(contactos);
        actualizarEstadisticas();
    }

    private void actualizarTabla(List<persona> lista) {
        DefaultTableModel modelo = vista.modeloTabla;
        modelo.setRowCount(0);

        if (lista == null) return;

        for (persona p : lista) {
            modelo.addRow(new Object[]{
                    p.getNombre(),
                    p.getTelefono(),
                    p.getEmail(),
                    p.getCategoria(),
                    p.isFavorito() ? "Sí" : "No"
            });
        }
    }

    private void actualizarEstadisticas() {
        if (contactos == null) return;

        long total = contactos.size();
        long favoritos = contactos.stream().filter(persona::isFavorito).count();
        long familia = contactos.stream().filter(p -> "Familia".equals(p.getCategoria())).count();
        long amigos = contactos.stream().filter(p -> "Amigos".equals(p.getCategoria())).count();
        long trabajo = contactos.stream().filter(p -> "Trabajo".equals(p.getCategoria())).count();

        SwingUtilities.invokeLater(() -> {
            vista.lbl_totalContactos.setText("Total de contactos: " + total);
            vista.lbl_favoritos.setText("Favoritos: " + favoritos);
            vista.lbl_familia.setText("Familia: " + familia);
            vista.lbl_amigos.setText("Amigos: " + amigos);
            vista.lbl_trabajo.setText("Trabajo: " + trabajo);
        });
    }

    // ==========================
    //  CAMPOS / FORMULARIO
    // ==========================

    private void limpiarCampos() {
        vista.txt_nombres.setText("");
        vista.txt_telefono.setText("");
        vista.txt_email.setText("");
        vista.cmb_categoria.setSelectedIndex(0);
        vista.chb_favorito.setSelected(false);
        categoria = "";
        favorito = false;
        vista.tbl_contactos.clearSelection();
        cargarContactos();
    }

    private void inicializarCampos() {
        nombres = vista.txt_nombres.getText() != null ? vista.txt_nombres.getText().trim() : "";
        telefono = vista.txt_telefono.getText() != null ? vista.txt_telefono.getText().trim() : "";
        email = vista.txt_email.getText() != null ? vista.txt_email.getText().trim() : "";
    }

    // ==========================
    //  MENÚ CONTEXTUAL
    // ==========================

    private void agregarMenuContextual() {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem itemEliminar = new JMenuItem("Eliminar");
        itemEliminar.addActionListener(e -> eliminarSeleccionado());
        menu.add(itemEliminar);

        vista.tbl_contactos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) { mostrarMenuSiNecesario(e); }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) { mostrarMenuSiNecesario(e); }

            private void mostrarMenuSiNecesario(java.awt.event.MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int fila = vista.tbl_contactos.rowAtPoint(e.getPoint());
                    if (fila != -1) {
                        vista.tbl_contactos.setRowSelectionInterval(fila, fila);
                        menu.show(vista.tbl_contactos, e.getX(), e.getY());
                    }
                }
            }
        });
    }

    // ==========================
    //  BÚSQUEDA Y FILTROS
    // ==========================

    private void buscarContactos() {
        if (contactos == null) return;

        String textoBusqueda = vista.txt_buscar.getText();
        if (textoBusqueda == null) textoBusqueda = "";
        final String busqueda = textoBusqueda.toLowerCase().trim();

        executorService.submit(() -> {
            List<persona> resultados = contactos.stream()
                    .filter(p ->
                            p.getNombre().toLowerCase().contains(busqueda) ||
                            p.getTelefono().toLowerCase().contains(busqueda) ||
                            p.getEmail().toLowerCase().contains(busqueda) ||
                            p.getCategoria().toLowerCase().contains(busqueda) ||
                            (p.isFavorito() && busqueda.contains("sí")) ||
                            (!p.isFavorito() && busqueda.contains("no"))
                    )
                    .collect(Collectors.toList());

            SwingUtilities.invokeLater(() -> actualizarTabla(resultados));
        });
    }

    // ==========================
    //  EXPORTAR / IMPORTAR
    // ==========================

    private void exportarCSV() {
        if (contactos == null || contactos.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "No hay contactos para exportar.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar contactos como CSV");
        chooser.setSelectedFile(new File(System.getProperty("user.home") + "/Downloads/contactos.csv"));

        if (chooser.showSaveDialog(vista) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();

            executorService.submit(() -> {
                synchronized (lock) {
                    try (BufferedWriter writer = new BufferedWriter(
                            new OutputStreamWriter(new FileOutputStream(archivo), StandardCharsets.UTF_8))) {

                        writer.write("NOMBRE;TELEFONO;EMAIL;CATEGORIA;FAVORITO\n");

                        for (int i = 0; i < contactos.size(); i++) {
                            persona p = contactos.get(i);
                            String tel = p.getTelefono();
                            if (tel != null && !tel.isEmpty()) {
                                tel = tel.replaceFirst("^0+", "");
                            }
                            writer.write(String.join(";",
                                    p.getNombre(),
                                    tel != null ? tel : "",
                                    p.getEmail(),
                                    p.getCategoria(),
                                    String.valueOf(p.isFavorito())
                            ));
                            writer.write("\n");
                            System.out.println("Hilo de exportación - Contacto " + (i + 1) + " exportado.");
                        }

                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(vista,
                                        "Exportación completada exitosamente.",
                                        "Éxito",
                                        JOptionPane.INFORMATION_MESSAGE));
                    } catch (IOException ex) {
                        System.err.println("Error al exportar el archivo: " + ex.getMessage());
                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(vista,
                                        "Error al exportar el archivo.",
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE));
                    }
                }
            });
        }
    }

    private void importarContactosJSON() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar archivo JSON para importar");
        int resultado = chooser.showOpenDialog(vista);

        if (resultado == JFileChooser.APPROVE_OPTION) {
            String rutaArchivo = chooser.getSelectedFile().getAbsolutePath();

            executorService.submit(() -> {
                List<persona> contactosImportados = modelo.JsonUtil.cargarContactos(rutaArchivo);

                if (contactosImportados != null) {
                    synchronized (lock) {
                        contactos.clear();
                        contactos.addAll(contactosImportados);
                        new personaDAO().actualizarContactos(contactos);
                    }

                    SwingUtilities.invokeLater(() -> {
                        actualizarTabla(contactos);
                        actualizarEstadisticas();
                        JOptionPane.showMessageDialog(vista, "Contactos importados correctamente.");
                    });
                } else {
                    SwingUtilities.invokeLater(() ->
                            JOptionPane.showMessageDialog(vista,
                                    "Error al cargar el archivo JSON.",
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE));
                }
            });
        }
    }

    // ==========================
    //  CRUD (ELIMINAR / AGREGAR / MODIFICAR)
    // ==========================

    private void eliminarSeleccionado() {
        int fila = vista.tbl_contactos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto para eliminar.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                vista,
                "¿Seguro que deseas eliminar este contacto?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (opcion != JOptionPane.YES_OPTION) return;

        synchronized (lock) {
            contactos.remove(fila);
            new personaDAO().actualizarContactos(contactos);
        }

        limpiarCampos();
        JOptionPane.showMessageDialog(vista, "Contacto eliminado correctamente.");
        SwingUtilities.invokeLater(this::actualizarEstadisticas);
    }

    private void validarYRegistrarContacto() {
        executorService.submit(() -> {
            GestorContactos gestor = new GestorContactos();
            List<persona> contactosExistentes = gestor.obtenerContactos();

            boolean existe = contactosExistentes.stream()
                    .anyMatch(p -> p.getEmail().equals(email) || p.getTelefono().equals(telefono));

            SwingUtilities.invokeLater(() -> {
                if (existe) {
                    JOptionPane.showMessageDialog(vista, "El contacto ya está registrado.");
                } else {
                    registrarNuevoContacto();
                }
            });
        });
    }

    private void registrarNuevoContacto() {
        vista.barraProgreso.setValue(0);
        Timer timer = new Timer(10, null);

        timer.addActionListener(new ActionListener() {
            int progreso = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                progreso++;
                vista.barraProgreso.setValue(progreso);
                if (progreso >= 100) {
                    timer.stop();
                    persona nuevo = new persona(nombres, telefono, email, categoria, favorito);
                    new personaDAO(nuevo).escribirArchivo();

                    synchronized (lock) {
                        contactos.add(nuevo);
                    }

                    limpiarCampos();
                    JOptionPane.showMessageDialog(vista, "Contacto registrado.");
                    vista.barraProgreso.setValue(0);
                    SwingUtilities.invokeLater(logica_ventana.this::actualizarEstadisticas);
                }
            }
        });

        timer.start();
    }

    private void modificarContacto() {
        int fila = vista.tbl_contactos.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto para modificar.");
            return;
        }

        if (!validarCampos() || !validarCategoria()) {
            JOptionPane.showMessageDialog(vista, "Selecciona un contacto y completa todos los campos correctamente.");
            return;
        }

        persona actual = contactos.get(fila);
        boolean hayCambios =
                !actual.getNombre().equals(nombres) ||
                !actual.getTelefono().equals(telefono) ||
                !actual.getEmail().equals(email) ||
                !actual.getCategoria().equals(categoria) ||
                actual.isFavorito() != favorito;

        if (!hayCambios) {
            JOptionPane.showMessageDialog(vista, "Debes hacer algún cambio.");
            return;
        }

        persona actualizado = new persona(nombres, telefono, email, categoria, favorito);

        synchronized (lock) {
            contactos.set(fila, actualizado);
            new personaDAO().actualizarContactos(contactos);
        }

        limpiarCampos();
        JOptionPane.showMessageDialog(vista, "Contacto modificado.");
        SwingUtilities.invokeLater(this::actualizarEstadisticas);
    }

    // ==========================
    //  VALIDACIONES
    // ==========================

    private boolean validarCampos() {
        return nombres != null && !nombres.isEmpty()
                && telefono != null && !telefono.isEmpty()
                && email != null && !email.isEmpty();
    }

    private boolean validarCategoria() {
        return categoria != null
                && !categoria.isEmpty()
                && !CATEGORIA_DEFAULT.equals(categoria);
    }

    // ==========================
    //  INTERFACES IMPLEMENTADAS
    // ==========================

    @Override
    public void actionPerformed(ActionEvent e) {
        inicializarCampos();

        if (e.getSource() == vista.btn_add) {
            if (!validarCampos()) {
                JOptionPane.showMessageDialog(vista, "Todos los campos deben estar llenos.");
                return;
            }
            if (!validarCategoria()) {
                JOptionPane.showMessageDialog(vista, "Elija una categoría válida.");
                return;
            }
            validarYRegistrarContacto();
        } else if (e.getSource() == vista.btn_modificar) {
            modificarContacto();
        } else if (e.getSource() == vista.btn_eliminar) {
            eliminarSeleccionado();
        }
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getSource() == vista.cmb_categoria && e.getStateChange() == ItemEvent.SELECTED) {
            Object sel = vista.cmb_categoria.getSelectedItem();
            categoria = sel != null ? sel.toString() : "";
        } else if (e.getSource() == vista.chb_favorito) {
            favorito = vista.chb_favorito.isSelected();
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        // Por ahora no usamos este evento, pero se deja implementado
    }

    public Object getLock() {
        return lock;
    }
}
