/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

/**
 *
 * @author XPS 13
 */
public class ExtensionInvalidaException extends EdtException {

    public ExtensionInvalidaException(String mensaje) {
        super(mensaje);
    }

    public ExtensionInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
