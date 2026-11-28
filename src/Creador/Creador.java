/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Creador;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import Modelo.Modelo;

/**
 *
 * @author kendr
 */
public class Creador {

    public void crearDocumento(File archivo, String autor, String titulo, String texto) throws IOException {
        if (archivo==null) {
            throw new IllegalArgumentException("El archivo es invalido");
        }
        if (!archivo.getName().toLowerCase().endsWith(".txt")) {
            throw new IllegalArgumentException("El archivo debe tener extension TXT");
        }
        Modelo modelo = new Modelo(autor, titulo, texto);
        Files.writeString(archivo.toPath(), texto, StandardCharsets.UTF_8);
    }
}
