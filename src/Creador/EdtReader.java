/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import Modelo.Modelo;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.CRC32;

/**
 *
 * @author XPS 13
 */
public class EdtReader {

    private static final long MAX_TAM_ARCHIVO =
            (long) ConstantesEdt.MAX_SECCIONES * ConstantesEdt.MAX_LONGITUD_ORIGINAL + 1024;

    public ContenedorEdt leer(File archivo) throws EdtException {
        return leer(leerBytes(archivo));
    }

    public ContenedorEdt leer(byte[] bytes) throws EdtException {
        return leer(bytes, true);
    }

    public DocumentoEdt leerDocumento(File archivo) throws EdtException {
        return aDocumento(leer(archivo));
    }

    public DocumentoEdt leerDocumento(byte[] bytes) throws EdtException {
        return aDocumento(leer(bytes));
    }

    private DocumentoEdt aDocumento(ContenedorEdt c) throws EdtException {
        SeccionEdt meta = c.buscarSeccion(ConstantesEdt.SECCION_METADATOS);
        SeccionEdt sTexto = c.buscarSeccion(ConstantesEdt.SECCION_TEXTO);
        if (meta == null || sTexto == null) {
            throw new CampoInvalidoException("Faltan secciones obligatorias (metadatos y texto)");
        }
        String[] autorTitulo = Secciones.leerMetadatos(meta);
        String texto = Secciones.leerTexto(sTexto);
        DocumentoEdt doc = new DocumentoEdt(new Modelo(autorTitulo[0], autorTitulo[1], texto));
        doc.setFechaCreacion(c.getFechaCreacion());
        doc.setFechaModificacion(c.getFechaModificacion());
        SeccionEdt estilos = c.buscarSeccion(ConstantesEdt.SECCION_ESTILOS);
        if (estilos != null) {
            doc.getRuns().addAll(Secciones.leerEstilos(estilos, texto.length()));
        }
        SeccionEdt parrafos = c.buscarSeccion(ConstantesEdt.SECCION_PARRAFOS);
        if (parrafos != null) {
            doc.getParrafos().addAll(Secciones.leerParrafos(parrafos, texto.length()));
        }
        return doc;
    }

    public String recuperarTexto(File archivo) throws EdtException {
        return recuperarTexto(leerBytes(archivo));
    }

    public String recuperarTexto(byte[] bytes) throws EdtException {
        ContenedorEdt c = leer(bytes, false);
        SeccionEdt texto = c.buscarSeccion(ConstantesEdt.SECCION_TEXTO);
        if (texto == null) {
            throw new ArchivoCorruptoException("No se pudo recuperar: el archivo no tiene seccion de texto");
        }
        try {
            return Secciones.leerTexto(texto);
        } catch (EdtException e) {
            throw new ArchivoCorruptoException("No se pudo recuperar: el texto no es legible", e);
        }
    }

    private byte[] leerBytes(File archivo) throws EdtException {
        if (archivo == null || !archivo.exists() || !archivo.isFile()) {
            throw new ArchivoNoEncontradoException("El archivo no existe: "
                    + (archivo == null ? "(null)" : archivo.getPath()));
        }
        if (!archivo.getName().toLowerCase().endsWith(ConstantesEdt.EXTENSION)) {
            throw new ExtensionInvalidaException("El archivo \"" + archivo.getName()
                    + "\" no tiene extension " + ConstantesEdt.EXTENSION);
        }
        if (archivo.length() > MAX_TAM_ARCHIVO) {
            throw new CampoInvalidoException("El archivo es demasiado grande: " + archivo.length() + " bytes");
        }
        try {
            return Files.readAllBytes(archivo.toPath());
        } catch (IOException e) {
            throw new ArchivoNoEncontradoException("No se pudo leer " + archivo.getName() + ": " + e.getMessage(), e);
        }
    }

    private ContenedorEdt leer(byte[] bytes, boolean verificarCrc) throws EdtException {
        if (bytes == null) {
            throw new ArchivoTruncadoException("Archivo incompleto: no hay datos");
        }
        try {
            return leerInterno(bytes, verificarCrc);
        } catch (EOFException e) {
            throw new ArchivoTruncadoException("Archivo incompleto", e);
        } catch (IOException e) {
            throw new EdtException("Error de lectura: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new ArchivoCorruptoException("Archivo danado: " + e, e);
        }
    }

    private ContenedorEdt leerInterno(byte[] bytes, boolean verificarCrc) throws IOException, EdtException {
        long tamArchivo = bytes.length;
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes));

        if (tamArchivo < ConstantesEdt.MAGIC.length) {
            throw new ArchivoTruncadoException("Archivo incompleto: ni siquiera tiene el magic");
        }
        byte[] magic = new byte[4];
        in.readFully(magic);
        if (!Arrays.equals(magic, ConstantesEdt.MAGIC)) {
            throw new FormatoInvalidoException("No es un archivo EDT");
        }

        ContenedorEdt c = new ContenedorEdt();
        short version = in.readShort();
        if (version != ConstantesEdt.VERSION) {
            throw new VersionNoSoportadaException("Version no soportada: " + version
                    + " (este programa lee la version " + ConstantesEdt.VERSION + ")");
        }
        c.setVersion(version);

        byte banderas = in.readByte();
        if ((banderas & ~ConstantesEdt.BANDERAS_DEFINIDAS) != 0) {
            throw new CampoInvalidoException("Banderas con bits no definidos: " + (banderas & 0xFF));
        }
        c.setBanderas(banderas);
        c.setFechaCreacion(in.readLong());
        c.setFechaModificacion(in.readLong());

        int n = in.readUnsignedShort();
        if (n < ConstantesEdt.MIN_SECCIONES || n > ConstantesEdt.MAX_SECCIONES) {
            throw new CampoInvalidoException("Numero de secciones fuera de rango (1 a 16): " + n);
        }

        long finIndice = ConstantesEdt.TAM_CABECERA + (long) ConstantesEdt.TAM_ENTRADA_INDICE * n;
        long inicioPie = tamArchivo - ConstantesEdt.TAM_CRC;
        if (finIndice > inicioPie) {
            throw new ArchivoTruncadoException("Archivo incompleto: el indice excede el tamano del archivo");
        }

        SeccionEdt[] leidas = new SeccionEdt[n];
        byte[] tipos = new byte[n];
        for (int i = 0; i < n; i++) {
            byte tipo = in.readByte();
            long offset = in.readLong();
            int almacenada = in.readInt();
            int original = in.readInt();

            if (!ConstantesEdt.esTipoValido(tipo)) {
                throw new CampoInvalidoException("Tipo de seccion invalido en el indice: " + tipo);
            }
            if (almacenada < 0 || original < 0 || original > ConstantesEdt.MAX_LONGITUD_ORIGINAL) {
                throw new CampoInvalidoException("Longitud de seccion fuera de rango (seccion " + tipo + ")");
            }
            if (offset < finIndice || offset + almacenada > inicioPie) {
                throw new ArchivoTruncadoException("Archivo incompleto: la seccion " + tipo
                        + " (offset " + offset + ", " + almacenada + " B) excede el tamano del archivo");
            }
            tipos[i] = tipo;

            SeccionEdt s = new SeccionEdt(tipo, null);
            s.setOffset(offset);
            s.setLongitudAlmacenada(almacenada);
            s.setLongitudOriginal(original);
            leidas[i] = s;
        }

        CRC32 crc = new CRC32();
        crc.update(bytes, ConstantesEdt.TAM_CABECERA, (int) (inicioPie - ConstantesEdt.TAM_CABECERA));
        int crcGuardado = leerIntEn(bytes, (int) inicioPie);
        if (verificarCrc && (int) crc.getValue() != crcGuardado) {
            throw new ArchivoCorruptoException(String.format(
                    "El CRC no coincide (guardado %08X, calculado %08X). El archivo esta danado.",
                    crcGuardado, (int) crc.getValue()));
        }

        for (int i = 0; i < n; i++) {
            SeccionEdt idx = leidas[i];
            int ini = (int) idx.getOffset();
            byte[] almacenados = Arrays.copyOfRange(bytes, ini, ini + idx.getLongitudAlmacenada());
            byte[] datos = destransformar(almacenados, banderas, idx.getLongitudOriginal());
            if (datos.length != idx.getLongitudOriginal()) {
                throw new CampoInvalidoException("La seccion " + tipos[i]
                        + " no mide lo que dice el indice");
            }
            SeccionEdt s = new SeccionEdt(tipos[i], datos);
            s.setOffset(idx.getOffset());
            s.setLongitudAlmacenada(idx.getLongitudAlmacenada());
            s.setLongitudOriginal(idx.getLongitudOriginal());
            c.agregarSeccion(s);
        }
        return c;
    }

    protected byte[] destransformar(byte[] almacenados, byte banderas, int longitudOriginal) throws EdtException {
        if (banderas != 0) {
            throw new CampoInvalidoException("Compresion/cifrado aun no soportados (banderas=" + banderas + ")");
        }
        return almacenados;
    }

    private static int leerIntEn(byte[] b, int pos) {
        return ((b[pos] & 0xFF) << 24) | ((b[pos + 1] & 0xFF) << 16)
                | ((b[pos + 2] & 0xFF) << 8) | (b[pos + 3] & 0xFF);
    }

    public static String leerString(DataInputStream in) throws IOException, EdtException {
        int len = in.readInt();
        if (len < 0 || len > in.available()) {
            throw new CampoInvalidoException("Longitud de string invalida: " + len);
        }
        byte[] b = new byte[len];
        in.readFully(b);
        return new String(b, StandardCharsets.UTF_8);
    }

    public static int leerColor(DataInputStream in) throws IOException {
        int r = in.readUnsignedByte();
        int g = in.readUnsignedByte();
        int b = in.readUnsignedByte();
        return (r << 16) | (g << 8) | b;
    }
}
