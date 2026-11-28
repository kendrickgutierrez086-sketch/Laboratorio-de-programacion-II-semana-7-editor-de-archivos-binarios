/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

/**
 *
 * @author XPS 13
 */
public class VersionNoSoportadaException extends EdtException {

    public VersionNoSoportadaException(String mensaje) {
        super(mensaje);
    }

    public VersionNoSoportadaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
