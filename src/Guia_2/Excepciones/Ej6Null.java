package Guia_2.Excepciones;

import javax.swing.JOptionPane;

public class Ej6Null {
    public static void main(String[] args) {
        try {
            String nombre = JOptionPane.showInputDialog(null, "Escribe tu nombre:");
            if (nombre == null || nombre.trim().isEmpty()) {
                throw new NullPointerException();
            }
            JOptionPane.showMessageDialog(null, "Hola, " + nombre.toUpperCase() + "!");
        } catch (NullPointerException e) {
            JOptionPane.showMessageDialog(null, "No se ingreso ningun dato valido");
        }
    }
}