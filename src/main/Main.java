package main;

import vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Clase principal del sistema de gestión de empleados - Empresa ABC.
 *
 * ¿Qué hace este programa?
 * Implementa el punto C de la Sesión 2 de la Guía 4:
 * - Almacena 100 empleados en dos arreglos paralelos (rut[] y sueldo[])
 * - Usa una tabla HASH (HashMap) para búsquedas rápidas por RUT en O(1)
 * - Calcula bonificaciones del 5% para los 30 empleados de menor sueldo
 * - Ofrece operaciones CRUD completas con interfaz gráfica Swing
 */
public class Main {

    public static void main(String[] args) {
        // SwingUtilities.invokeLater garantiza que la interfaz gráfica
        // se crea en el hilo correcto de Swing (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            try {
                // Aplicamos la apariencia del sistema operativo para que se vea más nativo
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Si falla, usamos el Look & Feel por defecto (no es crítico)
                System.out.println("No se pudo aplicar el tema del sistema: " + e.getMessage());
            }

            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
