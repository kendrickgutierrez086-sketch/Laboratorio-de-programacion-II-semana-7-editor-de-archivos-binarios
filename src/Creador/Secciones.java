/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author XPS 13
 */
public class Secciones {

    private static final int TAM_MIN_RUN = 18;
    private static final int TAM_PARRAFO = 10;
    private static final float MIN_INTERLINEADO = 0.5f;
    private static final float MAX_INTERLINEADO = 5.0f;

    private Secciones() {
    }

    public static SeccionEdt texto(String texto) throws EdtException {
        try {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            EdtWriter.escribirString(out, texto);
            out.flush();
            return new SeccionEdt(ConstantesEdt.SECCION_TEXTO, buf.toByteArray());
        } catch (IOException e) {
            throw new EdtException("Error al escribir el texto: " + e.getMessage(), e);
        }
    }

    public static String leerTexto(SeccionEdt seccion) throws EdtException {
        revisarTipo(seccion, ConstantesEdt.SECCION_TEXTO);
        try {
            DataInputStream in = abrir(seccion);
            int len = in.readInt();
            if (len < 0 || len != in.available()) {
                throw new CampoInvalidoException("Longitud del texto invalida: " + len);
            }
            byte[] b = new byte[len];
            in.readFully(b);
            return utf8Estricto(b);
        } catch (EOFException e) {
            throw new ArchivoTruncadoException("Archivo incompleto: la seccion de texto esta cortada", e);
        } catch (IOException e) {
            throw new EdtException("Error al leer el texto: " + e.getMessage(), e);
        }
    }

    public static SeccionEdt metadatos(String autor, String titulo) throws EdtException {
        try {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            EdtWriter.escribirString(out, autor);
            EdtWriter.escribirString(out, titulo);
            out.flush();
            return new SeccionEdt(ConstantesEdt.SECCION_METADATOS, buf.toByteArray());
        } catch (IOException e) {
            throw new EdtException("Error al escribir los metadatos: " + e.getMessage(), e);
        }
    }

    public static String[] leerMetadatos(SeccionEdt seccion) throws EdtException {
        revisarTipo(seccion, ConstantesEdt.SECCION_METADATOS);
        try {
            DataInputStream in = abrir(seccion);
            String autor = EdtReader.leerString(in);
            String titulo = EdtReader.leerString(in);
            if (in.available() != 0) {
                throw new CampoInvalidoException("Sobran bytes en la seccion de metadatos");
            }
            return new String[]{autor, titulo};
        } catch (EOFException e) {
            throw new ArchivoTruncadoException("Archivo incompleto: la seccion de metadatos esta cortada", e);
        } catch (IOException e) {
            throw new EdtException("Error al leer los metadatos: " + e.getMessage(), e);
        }
    }

    public static SeccionEdt estilos(List<Run> runs, int largoTexto) throws EdtException {
        try {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            out.writeInt(runs.size());
            for (Run r : runs) {
                validarRun(r, largoTexto);
                out.writeInt(r.getInicio());
                out.writeInt(r.getLongitud());
                EdtWriter.escribirString(out, r.getFuente());
                out.writeShort(r.getTamano());
                out.writeByte(r.getBanderas());
                EdtWriter.escribirColor(out, r.getColor());
            }
            out.flush();
            return new SeccionEdt(ConstantesEdt.SECCION_ESTILOS, buf.toByteArray());
        } catch (IOException e) {
            throw new EdtException("Error al escribir los estilos: " + e.getMessage(), e);
        }
    }

    public static List<Run> leerEstilos(SeccionEdt seccion, int largoTexto) throws EdtException {
        revisarTipo(seccion, ConstantesEdt.SECCION_ESTILOS);
        try {
            DataInputStream in = abrir(seccion);
            int n = in.readInt();
            int maximo = (seccion.getDatos().length - 4) / TAM_MIN_RUN;
            if (n < 0 || n > maximo) {
                throw new CampoInvalidoException("Numero de runs invalido: " + n);
            }
            List<Run> runs = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                int inicio = in.readInt();
                int longitud = in.readInt();
                String fuente = EdtReader.leerString(in);
                int tamano = in.readShort();
                int banderas = in.readUnsignedByte();
                int color = EdtReader.leerColor(in);
                Run r = new Run(inicio, longitud, fuente, tamano, banderas, color);
                validarRun(r, largoTexto);
                runs.add(r);
            }
            if (in.available() != 0) {
                throw new CampoInvalidoException("Sobran bytes en la seccion de estilos");
            }
            return runs;
        } catch (EOFException e) {
            throw new ArchivoTruncadoException("Archivo incompleto: la seccion de estilos esta cortada", e);
        } catch (IOException e) {
            throw new EdtException("Error al leer los estilos: " + e.getMessage(), e);
        }
    }

    public static SeccionEdt parrafos(List<Parrafo> parrafos, int largoTexto) throws EdtException {
        try {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(buf);
            out.writeInt(parrafos.size());
            for (Parrafo p : parrafos) {
                validarParrafo(p, largoTexto);
                out.writeInt(p.getInicio());
                out.writeByte(p.getAlineacion());
                out.writeFloat(p.getInterlineado());
                out.writeByte(p.getTipoLista());
            }
            out.flush();
            return new SeccionEdt(ConstantesEdt.SECCION_PARRAFOS, buf.toByteArray());
        } catch (IOException e) {
            throw new EdtException("Error al escribir los parrafos: " + e.getMessage(), e);
        }
    }

    public static List<Parrafo> leerParrafos(SeccionEdt seccion, int largoTexto) throws EdtException {
        revisarTipo(seccion, ConstantesEdt.SECCION_PARRAFOS);
        try {
            DataInputStream in = abrir(seccion);
            int n = in.readInt();
            int maximo = (seccion.getDatos().length - 4) / TAM_PARRAFO;
            if (n < 0 || n > maximo) {
                throw new CampoInvalidoException("Numero de parrafos invalido: " + n);
            }
            List<Parrafo> parrafos = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                int inicio = in.readInt();
                int alineacion = in.readUnsignedByte();
                float interlineado = in.readFloat();
                int tipoLista = in.readUnsignedByte();
                Parrafo p = new Parrafo(inicio, alineacion, interlineado, tipoLista);
                validarParrafo(p, largoTexto);
                parrafos.add(p);
            }
            if (in.available() != 0) {
                throw new CampoInvalidoException("Sobran bytes en la seccion de parrafos");
            }
            return parrafos;
        } catch (EOFException e) {
            throw new ArchivoTruncadoException("Archivo incompleto: la seccion de parrafos esta cortada", e);
        } catch (IOException e) {
            throw new EdtException("Error al leer los parrafos: " + e.getMessage(), e);
        }
    }

    private static void validarRun(Run r, int largoTexto) throws CampoInvalidoException {
        if (r == null) {
            throw new CampoInvalidoException("Run vacio");
        }
        if (r.getInicio() < 0 || r.getLongitud() <= 0
                || (long) r.getInicio() + r.getLongitud() > largoTexto) {
            throw new CampoInvalidoException("Run fuera del texto: inicio " + r.getInicio()
                    + ", longitud " + r.getLongitud() + ", largo del texto " + largoTexto);
        }
        if (r.getFuente() == null || r.getFuente().isEmpty()) {
            throw new CampoInvalidoException("Run sin fuente");
        }
        if (r.getTamano() < ConstantesEdt.MIN_TAM_FUENTE || r.getTamano() > ConstantesEdt.MAX_TAM_FUENTE) {
            throw new CampoInvalidoException("Tamano de fuente fuera de rango (6 a 200): " + r.getTamano());
        }
        if ((r.getBanderas() & ~ConstantesEdt.ESTILOS_DEFINIDOS) != 0) {
            throw new CampoInvalidoException("Banderas de estilo con bits no definidos: " + r.getBanderas());
        }
    }

    private static void validarParrafo(Parrafo p, int largoTexto) throws CampoInvalidoException {
        if (p == null) {
            throw new CampoInvalidoException("Parrafo vacio");
        }
        if (p.getInicio() < 0 || p.getInicio() > largoTexto) {
            throw new CampoInvalidoException("Parrafo fuera del texto: inicio " + p.getInicio());
        }
        if (p.getAlineacion() < Parrafo.IZQUIERDA || p.getAlineacion() > Parrafo.JUSTIFICADO) {
            throw new CampoInvalidoException("Alineacion invalida: " + p.getAlineacion());
        }
        float il = p.getInterlineado();
        if (!(il >= MIN_INTERLINEADO && il <= MAX_INTERLINEADO)) {
            throw new CampoInvalidoException("Interlineado fuera de rango (0.5 a 5.0): " + il);
        }
        if (p.getTipoLista() < Parrafo.SIN_LISTA || p.getTipoLista() > Parrafo.NUMERADA) {
            throw new CampoInvalidoException("Tipo de lista invalido: " + p.getTipoLista());
        }
    }

    private static void revisarTipo(SeccionEdt seccion, byte tipo) throws EdtException {
        if (seccion == null) {
            throw new CampoInvalidoException("Falta la seccion de tipo " + tipo);
        }
        if (seccion.getTipo() != tipo) {
            throw new CampoInvalidoException("Se esperaba la seccion " + tipo + " y vino la " + seccion.getTipo());
        }
    }

    private static DataInputStream abrir(SeccionEdt seccion) {
        return new DataInputStream(new ByteArrayInputStream(seccion.getDatos()));
    }

    private static String utf8Estricto(byte[] b) throws CampoInvalidoException {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(b))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new CampoInvalidoException("El texto no es UTF-8 valido");
        }
    }
}
