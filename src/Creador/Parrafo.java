/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import java.util.Objects;

/**
 *
 * @author XPS 13
 */
public class Parrafo {

    public static final int IZQUIERDA = 0;
    public static final int CENTRO = 1;
    public static final int DERECHA = 2;
    public static final int JUSTIFICADO = 3;

    public static final int SIN_LISTA = 0;
    public static final int VINETA = 1;
    public static final int NUMERADA = 2;

    private int inicio;
    private int alineacion;
    private float interlineado;
    private int tipoLista;

    public Parrafo(int inicio) {
        this(inicio, IZQUIERDA, 1.0f, SIN_LISTA);
    }

    public Parrafo(int inicio, int alineacion, float interlineado, int tipoLista) {
        this.inicio = inicio;
        this.alineacion = alineacion;
        this.interlineado = interlineado;
        this.tipoLista = tipoLista;
    }

    public int getInicio() {
        return inicio;
    }

    public void setInicio(int inicio) {
        this.inicio = inicio;
    }

    public int getAlineacion() {
        return alineacion;
    }

    public void setAlineacion(int alineacion) {
        this.alineacion = alineacion;
    }

    public float getInterlineado() {
        return interlineado;
    }

    public void setInterlineado(float interlineado) {
        this.interlineado = interlineado;
    }

    public int getTipoLista() {
        return tipoLista;
    }

    public void setTipoLista(int tipoLista) {
        this.tipoLista = tipoLista;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Parrafo)) {
            return false;
        }
        Parrafo p = (Parrafo) o;
        return inicio == p.inicio && alineacion == p.alineacion
                && Float.compare(interlineado, p.interlineado) == 0 && tipoLista == p.tipoLista;
    }

    @Override
    public int hashCode() {
        return Objects.hash(inicio, alineacion, interlineado, tipoLista);
    }

    @Override
    public String toString() {
        return "Parrafo{" + inicio + ", alineacion=" + alineacion
                + ", interlineado=" + interlineado + ", lista=" + tipoLista + "}";
    }
}
