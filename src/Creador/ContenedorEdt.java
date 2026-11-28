/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author XPS 13
 */
public class ContenedorEdt {

    private short version = ConstantesEdt.VERSION;
    private byte banderas;
    private long fechaCreacion;
    private long fechaModificacion;
    private final List<SeccionEdt> secciones = new ArrayList<>();

    public short getVersion() {
        return version;
    }

    void setVersion(short version) {
        this.version = version;
    }

    public byte getBanderas() {
        return banderas;
    }

    public void setBanderas(byte banderas) {
        this.banderas = banderas;
    }

    public long getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(long fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public long getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(long fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public List<SeccionEdt> getSecciones() {
        return secciones;
    }

    public void agregarSeccion(SeccionEdt s) {
        secciones.add(s);
    }

    public SeccionEdt buscarSeccion(byte tipo) {
        for (SeccionEdt s : secciones) {
            if (s.getTipo() == tipo) {
                return s;
            }
        }
        return null;
    }
}
