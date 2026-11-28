/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package IU;

import Creador.ArchivoCorruptoException;
import Creador.DocumentoEdt;
import Creador.EdtException;
import Creador.EdtReader;
import Creador.EdtWriter;
import Creador.Parrafo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.Arrays;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;
import javax.swing.text.StyledDocument;
import javax.swing.text.StyledEditorKit;
import javax.swing.undo.UndoManager;

/**
 *
 * @author XPS 13
 */
public class VentanaPrincipal extends JFrame {

    private static final Integer[] TAMANOS = {8, 9, 10, 11, 12, 14, 16, 18, 20, 22, 24, 26, 28, 32, 36, 48, 60, 72};

    private final JTextPane editor = new JTextPane();
    private final EdtWriter escritor = new EdtWriter();
    private final EdtReader lector = new EdtReader();
    private final UndoManager deshacer = new UndoManager();

    private final JComboBox<String> comboFuente;
    private final JComboBox<Integer> comboTamano = new JComboBox<>(TAMANOS);
    private final JToggleButton btnNegrita = new JToggleButton("<html><b>N</b></html>");
    private final JToggleButton btnCursiva = new JToggleButton("<html><i>K</i></html>");
    private final JToggleButton btnSubrayado = new JToggleButton("<html><u>S</u></html>");
    private final JToggleButton btnTachado = new JToggleButton("<html><s>abc</s></html>");
    private final JButton btnColor = new JButton("Color");
    private final JToggleButton btnIzquierda = new JToggleButton("Izq");
    private final JToggleButton btnCentro = new JToggleButton("Centro");
    private final JToggleButton btnDerecha = new JToggleButton("Der");
    private final JToggleButton btnJustificado = new JToggleButton("Just");

    private final JLabel lblArchivo = new JLabel();
    private final JLabel lblPosicion = new JLabel();

    private StyledDocument documento;
    private File archivo;
    private boolean modificado;
    private boolean cargando;
    private boolean actualizandoBarra;
    private String autor = System.getProperty("user.name", "");
    private String titulo = "";
    private long fechaCreacion;

    public VentanaPrincipal() {
        super("Editor EDT");
        String[] fuentes = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        comboFuente = new JComboBox<>(fuentes);

        setJMenuBar(crearMenu());
        add(crearBarra(), BorderLayout.NORTH);

        editor.setMargin(new Insets(25, 35, 25, 35));
        editor.addCaretListener(e -> actualizarBarra());
        JScrollPane scroll = new JScrollPane(editor);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
        add(crearEstado(), BorderLayout.SOUTH);

        atajo("ctrl B", btnNegrita);
        atajo("ctrl I", btnCursiva);
        atajo("ctrl U", btnSubrayado);

        nuevoDocumento();
        actualizarTitulo();

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });
        setSize(1000, 700);
        setLocationRelativeTo(null);
    }

    public static void iniciar() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }

    public static void main(String[] args) {
        iniciar();
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.add(item("Nuevo", KeyEvent.VK_N, 0, e -> nuevo()));
        menuArchivo.add(item("Abrir...", KeyEvent.VK_O, 0, e -> abrir()));
        menuArchivo.addSeparator();
        menuArchivo.add(item("Guardar", KeyEvent.VK_S, 0, e -> guardar()));
        menuArchivo.add(item("Guardar como...", KeyEvent.VK_S, InputEvent.SHIFT_DOWN_MASK, e -> guardarComo()));
        menuArchivo.addSeparator();
        menuArchivo.add(item("Salir", 0, 0, e -> salir()));
        barra.add(menuArchivo);

        JMenu menuEditar = new JMenu("Editar");
        menuEditar.add(item("Deshacer", KeyEvent.VK_Z, 0, e -> {
            if (deshacer.canUndo()) {
                deshacer.undo();
            }
        }));
        menuEditar.add(item("Rehacer", KeyEvent.VK_Y, 0, e -> {
            if (deshacer.canRedo()) {
                deshacer.redo();
            }
        }));
        menuEditar.addSeparator();
        menuEditar.add(item("Cortar", KeyEvent.VK_X, 0, e -> editor.cut()));
        menuEditar.add(item("Copiar", KeyEvent.VK_C, 0, e -> editor.copy()));
        menuEditar.add(item("Pegar", KeyEvent.VK_V, 0, e -> editor.paste()));
        menuEditar.add(item("Seleccionar todo", KeyEvent.VK_A, 0, e -> editor.selectAll()));
        barra.add(menuEditar);

        return barra;
    }

    private JMenuItem item(String texto, int tecla, int extra, java.awt.event.ActionListener accion) {
        JMenuItem it = new JMenuItem(texto);
        if (tecla != 0) {
            it.setAccelerator(KeyStroke.getKeyStroke(tecla, InputEvent.CTRL_DOWN_MASK | extra));
        }
        it.addActionListener(accion);
        return it;
    }

    private JToolBar crearBarra() {
        JToolBar barra = new JToolBar();
        barra.setFloatable(false);
        barra.setLayout(new FlowLayout(FlowLayout.LEFT, 4, 2));

        comboFuente.setPreferredSize(new Dimension(190, comboFuente.getPreferredSize().height));
        comboFuente.setMaximumRowCount(20);
        comboFuente.addActionListener(e -> {
            if (!actualizandoBarra && comboFuente.getSelectedItem() != null) {
                SimpleAttributeSet a = new SimpleAttributeSet();
                StyleConstants.setFontFamily(a, (String) comboFuente.getSelectedItem());
                aplicar(a);
            }
        });

        comboTamano.setEditable(true);
        comboTamano.setPreferredSize(new Dimension(65, comboTamano.getPreferredSize().height));
        comboTamano.addActionListener(e -> cambiarTamano());

        btnNegrita.addActionListener(e -> {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setBold(a, btnNegrita.isSelected());
            aplicar(a);
        });
        btnCursiva.addActionListener(e -> {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setItalic(a, btnCursiva.isSelected());
            aplicar(a);
        });
        btnSubrayado.addActionListener(e -> {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setUnderline(a, btnSubrayado.isSelected());
            aplicar(a);
        });
        btnTachado.addActionListener(e -> {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setStrikeThrough(a, btnTachado.isSelected());
            aplicar(a);
        });
        btnColor.addActionListener(e -> elegirColor());

        ButtonGroup grupo = new ButtonGroup();
        alineacion(btnIzquierda, Parrafo.IZQUIERDA, grupo);
        alineacion(btnCentro, Parrafo.CENTRO, grupo);
        alineacion(btnDerecha, Parrafo.DERECHA, grupo);
        alineacion(btnJustificado, Parrafo.JUSTIFICADO, grupo);

        barra.add(comboFuente);
        barra.add(comboTamano);
        barra.addSeparator();
        for (JComponent c : Arrays.asList(btnNegrita, btnCursiva, btnSubrayado, btnTachado, btnColor)) {
            c.setFocusable(false);
            barra.add(c);
        }
        barra.addSeparator();
        for (JComponent c : Arrays.asList(btnIzquierda, btnCentro, btnDerecha, btnJustificado)) {
            c.setFocusable(false);
            barra.add(c);
        }
        return barra;
    }

    private void alineacion(JToggleButton boton, int valor, ButtonGroup grupo) {
        grupo.add(boton);
        boton.addActionListener(e -> {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setAlignment(a, valor);
            int ini = editor.getSelectionStart();
            int fin = editor.getSelectionEnd();
            documento.setParagraphAttributes(ini, fin - ini, a, false);
            editor.requestFocusInWindow();
        });
    }

    private JPanel crearEstado() {
        JPanel estado = new JPanel(new BorderLayout());
        estado.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        estado.add(lblArchivo, BorderLayout.WEST);
        estado.add(lblPosicion, BorderLayout.EAST);
        return estado;
    }

    private void atajo(String tecla, JToggleButton boton) {
        editor.getInputMap().put(KeyStroke.getKeyStroke(tecla), tecla);
        editor.getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                boton.doClick();
            }
        });
    }

    private void nuevoDocumento() {
        DefaultStyledDocument doc = new DefaultStyledDocument();
        doc.addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                cambio();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cambio();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cambio();
            }
        });
        doc.addUndoableEditListener(e -> {
            if (!cargando) {
                deshacer.addEdit(e.getEdit());
            }
        });
        documento = doc;
        editor.setDocument(doc);
        Style base = doc.getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontFamily(base, fuentePorDefecto());
        StyleConstants.setFontSize(base, 12);
        StyleConstants.setForeground(base, Color.BLACK);
        deshacer.discardAllEdits();
        ((StyledEditorKit) editor.getEditorKit()).getInputAttributes().removeAttributes(
                ((StyledEditorKit) editor.getEditorKit()).getInputAttributes());
        actualizarBarra();
    }

    private String fuentePorDefecto() {
        for (int i = 0; i < comboFuente.getItemCount(); i++) {
            if ("Arial".equals(comboFuente.getItemAt(i))) {
                return "Arial";
            }
        }
        return Font.SANS_SERIF;
    }

    private void cambio() {
        if (!cargando && !modificado) {
            modificado = true;
            actualizarTitulo();
        }
    }

    private void aplicar(AttributeSet a) {
        int ini = editor.getSelectionStart();
        int fin = editor.getSelectionEnd();
        if (ini != fin) {
            documento.setCharacterAttributes(ini, fin - ini, a, false);
        }
        ((StyledEditorKit) editor.getEditorKit()).getInputAttributes().addAttributes(a);
        editor.requestFocusInWindow();
    }

    private void cambiarTamano() {
        if (actualizandoBarra) {
            return;
        }
        Object valor = comboTamano.getSelectedItem();
        int tamano;
        try {
            tamano = Integer.parseInt(String.valueOf(valor).trim());
        } catch (NumberFormatException e) {
            tamano = -1;
        }
        if (tamano < 8 || tamano > 72) {
            JOptionPane.showMessageDialog(this, "El tamano debe estar entre 8 y 72.", "Tamano invalido",
                    JOptionPane.WARNING_MESSAGE);
            actualizarBarra();
            return;
        }
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setFontSize(a, tamano);
        aplicar(a);
    }

    private void elegirColor() {
        Color actual = StyleConstants.getForeground(atributosActuales());
        Color c = JColorChooser.showDialog(this, "Color de fuente", actual);
        if (c != null) {
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setForeground(a, c);
            aplicar(a);
            btnColor.setForeground(c);
        }
    }

    private AttributeSet atributosActuales() {
        int ini = editor.getSelectionStart();
        int fin = editor.getSelectionEnd();
        if (ini == fin) {
            SimpleAttributeSet a = new SimpleAttributeSet(
                    ((StyledEditorKit) editor.getEditorKit()).getInputAttributes());
            a.setResolveParent(documento.getCharacterElement(Math.max(ini - 1, 0)).getAttributes());
            return a;
        }
        return documento.getCharacterElement(ini).getAttributes();
    }

    private void actualizarBarra() {
        if (documento == null) {
            return;
        }
        actualizandoBarra = true;
        AttributeSet a = atributosActuales();
        comboFuente.setSelectedItem(StyleConstants.getFontFamily(a));
        comboTamano.setSelectedItem(StyleConstants.getFontSize(a));
        btnNegrita.setSelected(StyleConstants.isBold(a));
        btnCursiva.setSelected(StyleConstants.isItalic(a));
        btnSubrayado.setSelected(StyleConstants.isUnderline(a));
        btnTachado.setSelected(StyleConstants.isStrikeThrough(a));
        btnColor.setForeground(StyleConstants.getForeground(a));

        int pos = editor.getCaretPosition();
        Element parrafo = documento.getParagraphElement(pos);
        switch (StyleConstants.getAlignment(parrafo.getAttributes())) {
            case StyleConstants.ALIGN_CENTER:
                btnCentro.setSelected(true);
                break;
            case StyleConstants.ALIGN_RIGHT:
                btnDerecha.setSelected(true);
                break;
            case StyleConstants.ALIGN_JUSTIFIED:
                btnJustificado.setSelected(true);
                break;
            default:
                btnIzquierda.setSelected(true);
        }

        Element raiz = documento.getDefaultRootElement();
        int linea = raiz.getElementIndex(pos);
        int columna = pos - raiz.getElement(linea).getStartOffset();
        lblPosicion.setText("Linea " + (linea + 1) + ", Columna " + (columna + 1));
        actualizandoBarra = false;
    }

    private void actualizarTitulo() {
        String nombre = archivo == null ? "Sin titulo" : archivo.getName();
        String marca = modificado ? " *" : "";
        setTitle(nombre + marca + " - Editor EDT");
        lblArchivo.setText(nombre + marca);
    }

    private void nuevo() {
        if (!confirmarCambios()) {
            return;
        }
        archivo = null;
        titulo = "";
        autor = System.getProperty("user.name", "");
        fechaCreacion = 0;
        cargando = true;
        nuevoDocumento();
        cargando = false;
        modificado = false;
        actualizarTitulo();
    }

    private void abrir() {
        if (!confirmarCambios()) {
            return;
        }
        JFileChooser chooser = selector();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = chooser.getSelectedFile();
        try {
            DocumentoEdt doc = lector.leerDocumento(f);
            mostrar(doc);
            archivo = f;
            autor = doc.getAutor();
            titulo = doc.getTitulo();
            fechaCreacion = doc.getFechaCreacion();
            modificado = false;
            actualizarTitulo();
        } catch (ArchivoCorruptoException e) {
            recuperar(f, e);
        } catch (EdtException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo abrir", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recuperar(File f, ArchivoCorruptoException error) {
        int r = JOptionPane.showConfirmDialog(this,
                error.getMessage() + "\n\nQuiere intentar recuperar solo el texto?",
                "Archivo danado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            String texto = lector.recuperarTexto(f);
            DocumentoEdt doc = new DocumentoEdt(new Modelo.Modelo(autor, "", texto));
            mostrar(doc);
            archivo = null;
            fechaCreacion = 0;
            modificado = true;
            actualizarTitulo();
        } catch (EdtException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo recuperar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrar(DocumentoEdt doc) throws EdtException {
        cargando = true;
        try {
            nuevoDocumento();
            AdaptadorDocumento.cargar(doc, documento);
            editor.setCaretPosition(0);
        } catch (BadLocationException e) {
            throw new EdtException("No se pudo mostrar el documento", e);
        } finally {
            cargando = false;
        }
        actualizarBarra();
    }

    private boolean guardar() {
        if (archivo == null) {
            return guardarComo();
        }
        return escribirEn(archivo);
    }

    private boolean guardarComo() {
        JFileChooser chooser = selector();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".edt")) {
            f = new File(f.getParentFile(), f.getName() + ".edt");
        }
        if (f.exists() && !f.equals(archivo)) {
            int r = JOptionPane.showConfirmDialog(this, f.getName() + " ya existe. Desea reemplazarlo?",
                    "Guardar como", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        if (titulo.isEmpty()) {
            titulo = f.getName().substring(0, f.getName().length() - 4);
        }
        return escribirEn(f);
    }

    private boolean escribirEn(File f) {
        try {
            DocumentoEdt doc = AdaptadorDocumento.aDocumento(documento, autor, titulo, fechaCreacion);
            escritor.escribir(doc, f);
            fechaCreacion = doc.getFechaCreacion();
            archivo = f;
            modificado = false;
            actualizarTitulo();
            return true;
        } catch (EdtException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo guardar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean confirmarCambios() {
        if (!modificado) {
            return true;
        }
        String nombre = archivo == null ? "Sin titulo" : archivo.getName();
        int r = JOptionPane.showConfirmDialog(this, "Desea guardar los cambios de " + nombre + "?",
                "Editor EDT", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            return guardar();
        }
        return r == JOptionPane.NO_OPTION;
    }

    private void salir() {
        if (confirmarCambios()) {
            dispose();
            System.exit(0);
        }
    }

    private JFileChooser selector() {
        JFileChooser chooser = new JFileChooser(archivo == null ? null : archivo.getParentFile());
        chooser.setFileFilter(new FileNameExtensionFilter("Documentos EDT (*.edt)", "edt"));
        return chooser;
    }
}
