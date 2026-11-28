/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

/**
 *
 * @author XPS 13
 */
public class CampoInvalidoException extends EdtException {

    public CampoInvalidoException(String mensaje) {
        super(mensaje);
    }

    public CampoInvalidoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
