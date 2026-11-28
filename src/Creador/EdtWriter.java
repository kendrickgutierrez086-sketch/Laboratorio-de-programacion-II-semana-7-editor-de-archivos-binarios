/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.CRC32;

/**
 *
 * @author XPS 13
 */
public class EdtWriter {

    public void escribir(ContenedorEdt c, File archivo) throws EdtException {
        if (archivo == null || !archivo.getName().toLowerCase().endsWith(ConstantesEdt.EXTENSION)) {
            throw new ExtensionInvalidaException("El archivo debe tener extension " + ConstantesEdt.EXTENSION);
        }
        byte[] bytes = aBytes(c);
        try (OutputStream out = new FileOutputStream(archivo)) {
            out.write(bytes);
        } catch (IOException e) {
            throw new EdtException("No se pudo escribir " + archivo.getName() + ": " + e.getMessage(), e);
        }
    }

    public void escribir(DocumentoEdt doc, File archivo) throws EdtException {
        if (doc == null) {
            throw new CampoInvalidoException("No hay documento para guardar");
        }
        long ahora = System.currentTimeMillis();
        if (doc.getFechaCreacion() == 0) {
            doc.setFechaCreacion(ahora);
        }
        doc.setFechaModificacion(ahora);
        escribir(aContenedor(doc), archivo);
    }

    public byte[] aBytes(DocumentoEdt doc) throws EdtException {
        if (doc == null) {
            throw new CampoInvalidoException("No hay documento para guardar");
        }
        return aBytes(aContenedor(doc));
    }

    private ContenedorEdt aContenedor(DocumentoEdt doc) throws EdtException {
        String texto = doc.getTexto();
        ContenedorEdt c = new ContenedorEdt();
        c.setFechaCreacion(doc.getFechaCreacion());
        c.setFechaModificacion(doc.getFechaModificacion());
        c.agregarSeccion(Secciones.metadatos(doc.getAutor(), doc.getTitulo()));
        c.agregarSeccion(Secciones.texto(texto));
        c.agregarSeccion(Secciones.estilos(doc.getRuns(), texto.length()));
        c.agregarSeccion(Secciones.parrafos(doc.getParrafos(), texto.length()));
        return c;
    }

    public byte[] aBytes(ContenedorEdt c) throws EdtException {
        List<SeccionEdt> secciones = c.getSecciones();
        int n = secciones.size();
        if (n < ConstantesEdt.MIN_SECCIONES || n > ConstantesEdt.MAX_SECCIONES) {
            throw new CampoInvalidoException("Numero de secciones fuera de rango (1 a 16): " + n);
        }
        if ((c.getBanderas() & ~ConstantesEdt.BANDERAS_DEFINIDAS) != 0) {
            throw new CampoInvalidoException("Banderas de cabecera con bits no definidos: " + c.getBanderas());
        }

        try {

            byte[][] almacenados = new byte[n][];
            long offset = ConstantesEdt.TAM_CABECERA + (long) ConstantesEdt.TAM_ENTRADA_INDICE * n;
            for (int i = 0; i < n; i++) {
                SeccionEdt s = secciones.get(i);
                if (!ConstantesEdt.esTipoValido(s.getTipo())) {
                    throw new CampoInvalidoException("Tipo de seccion invalido: " + s.getTipo());
                }
                byte[] original = s.getDatos();
                if (original.length > ConstantesEdt.MAX_LONGITUD_ORIGINAL) {
                    throw new CampoInvalidoException("Seccion demasiado grande (max 64 MB)");
                }
                almacenados[i] = transformar(original, c.getBanderas());
                s.setOffset(offset);
                s.setLongitudOriginal(original.length);
                s.setLongitudAlmacenada(almacenados[i].length);
                offset += almacenados[i].length;
            }

            ByteArrayOutputStream cuerpoBuf = new ByteArrayOutputStream();
            DataOutputStream cuerpo = new DataOutputStream(cuerpoBuf);
            for (SeccionEdt s : secciones) {
                cuerpo.writeByte(s.getTipo());
                cuerpo.writeLong(s.getOffset());
                cuerpo.writeInt(s.getLongitudAlmacenada());
                cuerpo.writeInt(s.getLongitudOriginal());
            }
            for (byte[] datos : almacenados) {
                cuerpo.write(datos);
            }
            cuerpo.flush();
            byte[] cuerpoBytes = cuerpoBuf.toByteArray();

            CRC32 crc = new CRC32();
            crc.update(cuerpoBytes);

            ByteArrayOutputStream archivoBuf = new ByteArrayOutputStream(
                    ConstantesEdt.TAM_CABECERA + cuerpoBytes.length + ConstantesEdt.TAM_CRC);
            DataOutputStream out = new DataOutputStream(archivoBuf);
            out.write(ConstantesEdt.MAGIC);
            out.writeShort(ConstantesEdt.VERSION);
            out.writeByte(c.getBanderas());
            out.writeLong(c.getFechaCreacion());
            out.writeLong(c.getFechaModificacion());
            out.writeShort(n);
            out.write(cuerpoBytes);
            out.writeInt((int) crc.getValue());
            out.flush();
            return archivoBuf.toByteArray();
        } catch (IOException e) {

            throw new EdtException("Error interno al serializar: " + e.getMessage(), e);
        }
    }

    protected byte[] transformar(byte[] original, byte banderas) throws EdtException {
        if (banderas != 0) {
            throw new CampoInvalidoException("Compresion/cifrado aun no implementados (banderas=" + banderas + ")");
        }
        return original;
    }

    public static void escribirString(DataOutputStream out, String s) throws IOException {
        byte[] b = (s == null ? "" : s).getBytes(StandardCharsets.UTF_8);
        out.writeInt(b.length);
        out.write(b);
    }

    public static void escribirColor(DataOutputStream out, int rgb) throws IOException {
        out.writeByte((rgb >> 16) & 0xFF);
        out.writeByte((rgb >> 8) & 0xFF);
        out.writeByte(rgb & 0xFF);
    }
}
