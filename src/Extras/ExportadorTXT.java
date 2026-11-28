/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Extras;

/**
 *
 * @author kendr
 */
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

public class ExportadorTXT {
    
    public void exportar(File archivo, String texto) throws IOException {

        if (archivo==null) {
            throw new IllegalArgumentException("El archivo es invalido");
        }

        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            throw new IllegalArgumentException("El archivo debe tener extension TXT");
        }

        if (texto==null) {
            throw new IllegalArgumentException("El texto es invalido");
        }

        Files.writeString(
                archivo.toPath(),
                texto,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }
    
}
