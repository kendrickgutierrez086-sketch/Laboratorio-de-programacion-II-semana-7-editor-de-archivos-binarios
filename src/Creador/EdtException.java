/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

/**
 *
 * @author XPS 13
 */
public class EdtException extends Exception {

    public EdtException(String mensaje) {
        super(mensaje);
    }

    public EdtException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
