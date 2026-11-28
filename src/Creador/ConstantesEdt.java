/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

/**
 *
 * @author XPS 13
 */
public final class ConstantesEdt {

    private ConstantesEdt() {
    }

    public static final byte[] MAGIC = {0x45, 0x44, 0x54, 0x00};
    public static final short VERSION = 1;
    public static final String EXTENSION = ".edt";

    public static final int TAM_CABECERA = 25;

    public static final int OFFSET_FECHA_MODIFICACION = 15;

    public static final int BANDERA_COMPRIMIDO = 1;
    public static final int BANDERA_CIFRADO = 1 << 1;
    public static final int BANDERAS_DEFINIDAS = BANDERA_COMPRIMIDO | BANDERA_CIFRADO;

    public static final int TAM_ENTRADA_INDICE = 17;

    public static final int TAM_CRC = 4;

    public static final byte SECCION_METADATOS = 1;
    public static final byte SECCION_TEXTO = 2;
    public static final byte SECCION_ESTILOS = 3;
    public static final byte SECCION_PARRAFOS = 4;
    public static final byte SECCION_TABLAS = 5;
    public static final byte SECCION_IMAGENES = 6;

    public static final int ESTILO_NEGRITA = 1;
    public static final int ESTILO_CURSIVA = 1 << 1;
    public static final int ESTILO_SUBRAYADO = 1 << 2;
    public static final int ESTILO_TACHADO = 1 << 3;
    public static final int ESTILOS_DEFINIDOS = 0x0F;

    public static final int MIN_SECCIONES = 1;
    public static final int MAX_SECCIONES = 16;
    public static final int MAX_LONGITUD_ORIGINAL = 64 * 1024 * 1024;
    public static final int MIN_TAM_FUENTE = 6;
    public static final int MAX_TAM_FUENTE = 200;
    public static final int MAX_FILAS = 50;
    public static final int MAX_COLUMNAS = 20;

    public static boolean esTipoValido(int tipo) {
        return tipo >= SECCION_METADATOS && tipo <= SECCION_IMAGENES;
    }
}
