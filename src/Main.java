import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            new MainWindow(new ProfileManager(), new RideManager());
        });
    }
}
