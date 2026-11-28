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
public class Run {

    private int inicio;
    private int longitud;
    private String fuente;
    private int tamano;
    private int banderas;
    private int color;

    public Run(int inicio, int longitud, String fuente, int tamano, int banderas, int color) {
        this.inicio = inicio;
        this.longitud = longitud;
        this.fuente = fuente;
        this.tamano = tamano;
        this.banderas = banderas;
        this.color = color & 0xFFFFFF;
    }

    public int getInicio() {
        return inicio;
    }

    public void setInicio(int inicio) {
        this.inicio = inicio;
    }

    public int getLongitud() {
        return longitud;
    }

    public void setLongitud(int longitud) {
        this.longitud = longitud;
    }

    public String getFuente() {
        return fuente;
    }

    public void setFuente(String fuente) {
        this.fuente = fuente;
    }

    public int getTamano() {
        return tamano;
    }

    public void setTamano(int tamano) {
        this.tamano = tamano;
    }

    public int getBanderas() {
        return banderas;
    }

    public void setBanderas(int banderas) {
        this.banderas = banderas;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color & 0xFFFFFF;
    }

    public boolean esNegrita() {
        return (banderas & ConstantesEdt.ESTILO_NEGRITA) != 0;
    }

    public boolean esCursiva() {
        return (banderas & ConstantesEdt.ESTILO_CURSIVA) != 0;
    }

    public boolean esSubrayado() {
        return (banderas & ConstantesEdt.ESTILO_SUBRAYADO) != 0;
    }

    public boolean esTachado() {
        return (banderas & ConstantesEdt.ESTILO_TACHADO) != 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Run)) {
            return false;
        }
        Run r = (Run) o;
        return inicio == r.inicio && longitud == r.longitud && tamano == r.tamano
                && banderas == r.banderas && color == r.color && Objects.equals(fuente, r.fuente);
    }

    @Override
    public int hashCode() {
        return Objects.hash(inicio, longitud, fuente, tamano, banderas, color);
    }

    @Override
    public String toString() {
        return "Run{" + inicio + "+" + longitud + ", " + fuente + " " + tamano
                + ", banderas=" + banderas + ", color=" + String.format("%06X", color) + "}";
    }
}
