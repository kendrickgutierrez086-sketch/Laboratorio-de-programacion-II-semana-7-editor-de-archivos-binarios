/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Extras;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 *
 * @author kendr
 */
public class ImportadorTXT {
    
    public String importar(File archivo) throws IOException {
        if (archivo==null) {
            throw new IllegalArgumentException("El archivo es invalido");
        }
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            throw new IllegalArgumentException("El archivo debe tener extension TXT");
        }
        return Files.readString(
                archivo.toPath(),
                StandardCharsets.UTF_8
        );
    }
    
}
