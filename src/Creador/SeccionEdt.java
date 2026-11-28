/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

/**
 *
 * @author XPS 13
 */
public class SeccionEdt {

    private final byte tipo;
    private final byte[] datos;
    private long offset;
    private int longitudAlmacenada;
    private int longitudOriginal;

    public SeccionEdt(byte tipo, byte[] datos) {
        this.tipo = tipo;
        this.datos = datos == null ? new byte[0] : datos;
        this.longitudOriginal = this.datos.length;
    }

    public byte getTipo() {
        return tipo;
    }

    public byte[] getDatos() {
        return datos;
    }

    public long getOffset() {
        return offset;
    }

    void setOffset(long offset) {
        this.offset = offset;
    }

    public int getLongitudAlmacenada() {
        return longitudAlmacenada;
    }

    void setLongitudAlmacenada(int longitudAlmacenada) {
        this.longitudAlmacenada = longitudAlmacenada;
    }

    public int getLongitudOriginal() {
        return longitudOriginal;
    }

    void setLongitudOriginal(int longitudOriginal) {
        this.longitudOriginal = longitudOriginal;
    }

    @Override
    public String toString() {
        return "Seccion{tipo=" + tipo + ", offset=" + offset
                + ", almacenada=" + longitudAlmacenada + ", original=" + longitudOriginal + "}";
    }
}
