import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

public class ModernScrollBarUI extends BasicScrollBarUI {

    public static void apply(JScrollPane scrollPane) {
        JScrollBar scrollBar = scrollPane.getVerticalScrollBar();
        scrollBar.setUI(new ModernScrollBarUI());
        scrollBar.setPreferredSize(new Dimension(10, 0));
        scrollBar.setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
        g.setColor(Theme.SURFACE);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.BORDER);
        g2.fillRoundRect(bounds.x + 2, bounds.y, bounds.width - 4, bounds.height, 6, 6);
        g2.dispose();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return createEmptyButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return createEmptyButton();
    }

    private JButton createEmptyButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }
}
