import javax.swing.*;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;

public final class Theme {
    public static final Color BACKGROUND = new Color(0x15171C);
    public static final Color SURFACE = new Color(0x1F222A);
    public static final Color SURFACE_RAISED = new Color(0x2E323D);
    public static final Color BORDER = new Color(0x3B404D);
    public static final Color TEXT = new Color(0xF4F5F7);
    public static final Color TEXT_MUTED = new Color(0xA7ADBA);
    public static final Color ACCENT = new Color(0xFFC629);
    public static final Color ON_ACCENT = new Color(0x15171C);
    public static final Color DANGER = new Color(0xFF7B7B);
    public static final Color SUCCESS = new Color(0x5FD38D);

    private static final String FONT_FAMILY = findFontFamily();

    private Theme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Font font(int style, int size) {
        return new Font(FONT_FAMILY, style, size);
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    private static String findFontFamily() {
        String system = System.getProperty("os.name", "").toLowerCase();
        if (system.contains("mac")) {
            return "Helvetica Neue";
        }
        if (system.contains("windows")) {
            return "Segoe UI";
        }
        return Font.SANS_SERIF;
    }
}
