package main;

import javax.swing.*;
import java.awt.*;

import vista.ventana;

public class Main {

    public static void main(String[] args) {
        // 1. Configurar Look & Feel moderno (el del sistema operativo)
        try {
            // Usa el estilo nativo de Windows (en tu caso) en lugar del metal gris feo
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

            // Opcional: pequeños retoques globales
            UIManager.put("Button.focusPainted", Boolean.FALSE);
            UIManager.put("Table.alternateRowColor", new Color(245, 245, 245));
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 2. Crear la ventana en el hilo de interfaz
        SwingUtilities.invokeLater(() -> {
            ventana v = new ventana();

            // Icono de la aplicación (opcional – si tienes un icono en /icons/app.png)
            try {
                java.net.URL iconURL = Main.class.getResource("/icons/app.png");
                if (iconURL != null) {
                    ImageIcon icon = new ImageIcon(iconURL);
                    v.setIconImage(icon.getImage());
                }
            } catch (Exception ex) {
                System.out.println("No se pudo cargar el icono de la app: " + ex.getMessage());
            }

            v.setVisible(true);
        });
    }
}
