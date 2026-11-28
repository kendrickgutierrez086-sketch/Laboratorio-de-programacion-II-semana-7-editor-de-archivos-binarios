/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package editorlab2;

import Modelo.Modelo;
import IU.IU;
import IU.VentanaPrincipal;
import Creador.Creador;
import Extras.ExportadorTXT;
import Extras.ImportadorTXT;
import Extras.VisorHexadecimal;

/**
 *
 * @author kendr
 */
public class EditorLab2 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Modelo modelo = new Modelo("Autor", "Titulo", "Texto");
        IU interfaz = new IU(modelo);
        Creador creador = new Creador();
        ExportadorTXT exportador = new ExportadorTXT();
        ImportadorTXT importador = new ImportadorTXT();
        VisorHexadecimal visor = new VisorHexadecimal();
        VentanaPrincipal.iniciar();
    }
    
}
