/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package IU;

import Creador.ConstantesEdt;
import Creador.DocumentoEdt;
import Creador.Parrafo;
import Creador.Run;
import Modelo.Modelo;
import java.awt.Color;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/**
 *
 * @author XPS 13
 */
public class AdaptadorDocumento {

    private AdaptadorDocumento() {
    }

    public static DocumentoEdt aDocumento(StyledDocument sd, String autor, String titulo, long fechaCreacion) {
        String texto;
        try {
            texto = sd.getText(0, sd.getLength());
        } catch (BadLocationException e) {
            texto = "";
        }
        DocumentoEdt doc = new DocumentoEdt(new Modelo(autor, titulo, texto));
        doc.setFechaCreacion(fechaCreacion);

        int largo = texto.length();
        int pos = 0;
        Run actual = null;
        while (pos < largo) {
            Element e = sd.getCharacterElement(pos);
            int fin = Math.min(e.getEndOffset(), largo);
            Run r = crearRun(pos, fin - pos, e.getAttributes());
            if (actual != null && mismoFormato(actual, r)) {
                actual.setLongitud(actual.getLongitud() + r.getLongitud());
            } else {
                actual = r;
                doc.agregarRun(actual);
            }
            pos = fin;
        }

        Element raiz = sd.getDefaultRootElement();
        for (int i = 0; i < raiz.getElementCount(); i++) {
            Element p = raiz.getElement(i);
            int inicio = p.getStartOffset();
            if (inicio > largo) {
                break;
            }
            AttributeSet a = p.getAttributes();
            float interlineado = 1.0f + StyleConstants.getLineSpacing(a);
            interlineado = Math.max(0.5f, Math.min(5.0f, interlineado));
            doc.agregarParrafo(new Parrafo(inicio, StyleConstants.getAlignment(a), interlineado, Parrafo.SIN_LISTA));
        }
        return doc;
    }

    public static void cargar(DocumentoEdt doc, StyledDocument sd) throws BadLocationException {
        sd.remove(0, sd.getLength());
        sd.insertString(0, doc.getTexto(), null);
        for (Run r : doc.getRuns()) {
            sd.setCharacterAttributes(r.getInicio(), r.getLongitud(), atributos(r), true);
        }
        int largo = doc.getTexto().length();
        for (int i = 0; i < doc.getParrafos().size(); i++) {
            Parrafo p = doc.getParrafos().get(i);
            int fin = i + 1 < doc.getParrafos().size() ? doc.getParrafos().get(i + 1).getInicio() : largo;
            SimpleAttributeSet a = new SimpleAttributeSet();
            StyleConstants.setAlignment(a, p.getAlineacion());
            StyleConstants.setLineSpacing(a, p.getInterlineado() - 1.0f);
            sd.setParagraphAttributes(p.getInicio(), Math.max(0, fin - p.getInicio()), a, false);
        }
    }

    public static SimpleAttributeSet atributos(Run r) {
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setFontFamily(a, r.getFuente());
        StyleConstants.setFontSize(a, r.getTamano());
        StyleConstants.setBold(a, r.esNegrita());
        StyleConstants.setItalic(a, r.esCursiva());
        StyleConstants.setUnderline(a, r.esSubrayado());
        StyleConstants.setStrikeThrough(a, r.esTachado());
        StyleConstants.setForeground(a, new Color(r.getColor()));
        return a;
    }

    private static Run crearRun(int inicio, int longitud, AttributeSet a) {
        int banderas = 0;
        if (StyleConstants.isBold(a)) {
            banderas |= ConstantesEdt.ESTILO_NEGRITA;
        }
        if (StyleConstants.isItalic(a)) {
            banderas |= ConstantesEdt.ESTILO_CURSIVA;
        }
        if (StyleConstants.isUnderline(a)) {
            banderas |= ConstantesEdt.ESTILO_SUBRAYADO;
        }
        if (StyleConstants.isStrikeThrough(a)) {
            banderas |= ConstantesEdt.ESTILO_TACHADO;
        }
        int tamano = Math.max(ConstantesEdt.MIN_TAM_FUENTE,
                Math.min(ConstantesEdt.MAX_TAM_FUENTE, StyleConstants.getFontSize(a)));
        Color color = StyleConstants.getForeground(a);
        return new Run(inicio, longitud, StyleConstants.getFontFamily(a), tamano, banderas, color.getRGB());
    }

    private static boolean mismoFormato(Run a, Run b) {
        return a.getFuente().equals(b.getFuente()) && a.getTamano() == b.getTamano()
                && a.getBanderas() == b.getBanderas() && a.getColor() == b.getColor();
    }
}
