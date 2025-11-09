import javax.swing.SwingUtilities;

/**
 * App.java
 * Lanzador principal: inicia la interfaz gráfica TemperatureAnalyzerGUI.
 *
 * Uso:
 *   javac *.java
 *   java App
 *
 * Asegúrate de que 'temperaturas.csv' esté en el directorio de trabajo
 * (el que imprime System.getProperty("user.dir")) o en la ruta que uses en CSVLoader.
 */
public class App {
    public static void main(String[] args) {
        System.out.println("Directorio de trabajo: " + System.getProperty("user.dir"));
        // Iniciar GUI en el Event Dispatch Thread
        try {
            SwingUtilities.invokeLater(() -> {
                try {
                    TemperatureAnalyzerGUI gui = new TemperatureAnalyzerGUI();
                    gui.setVisible(true);
                } catch (Exception e) {
                    // Si ocurre un error grave al construir la GUI, lo mostramos por consola
                    System.err.println("Error al iniciar la interfaz gráfica: " + e.getMessage());
                    e.printStackTrace();
                    // También mostrar un diálogo sencillo (en caso de que el EDT aún no se haya roto)
                    try {
                        javax.swing.JOptionPane.showMessageDialog(null,
                            "Error al iniciar la interfaz gráfica:\n" + e.getMessage(),
                            "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
                    } catch (Exception ignored) {}
                }
            });
        } catch (Exception ex) {
            System.err.println("No se pudo lanzar la GUI: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
