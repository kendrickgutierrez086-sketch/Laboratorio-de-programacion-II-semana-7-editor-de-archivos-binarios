/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Extras;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HexFormat;

/**
 *
 * @author kendr
 */
public class VisorHexadecimal {

    public String visualizar(File archivo) throws IOException {
        if (archivo==null) {
            throw new IllegalArgumentException("El archivo es invalido");
        }
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            throw new IllegalArgumentException("El archivo debe tener extension TXT");
        }
        byte[] datos = Files.readAllBytes(archivo.toPath());
        return HexFormat.of().formatHex(datos);
    }
}
