/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import Modelo.Modelo;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author XPS 13
 */
public class DocumentoEdt {

    private Modelo modelo;
    private final List<Run> runs = new ArrayList<>();
    private final List<Parrafo> parrafos = new ArrayList<>();
    private long fechaCreacion;
    private long fechaModificacion;

    public DocumentoEdt() {
        this(new Modelo("", "", ""));
    }

    public DocumentoEdt(Modelo modelo) {
        this.modelo = modelo == null ? new Modelo("", "", "") : modelo;
    }

    public Modelo getModelo() {
        return modelo;
    }

    public void setModelo(Modelo modelo) {
        this.modelo = modelo == null ? new Modelo("", "", "") : modelo;
    }

    public String getAutor() {
        return modelo.getAutor() == null ? "" : modelo.getAutor();
    }

    public String getTitulo() {
        return modelo.getTitulo() == null ? "" : modelo.getTitulo();
    }

    public String getTexto() {
        return modelo.getTexto() == null ? "" : modelo.getTexto();
    }

    public List<Run> getRuns() {
        return runs;
    }

    public void agregarRun(Run r) {
        runs.add(r);
    }

    public List<Parrafo> getParrafos() {
        return parrafos;
    }

    public void agregarParrafo(Parrafo p) {
        parrafos.add(p);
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

    public boolean mismoContenido(DocumentoEdt otro) {
        return otro != null
                && getAutor().equals(otro.getAutor())
                && getTitulo().equals(otro.getTitulo())
                && getTexto().equals(otro.getTexto())
                && runs.equals(otro.runs)
                && parrafos.equals(otro.parrafos)
                && fechaCreacion == otro.fechaCreacion;
    }
}
