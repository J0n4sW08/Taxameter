import javax.swing.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.*;

public class ModernComboBoxUI extends BasicComboBoxUI {
    private static final int RADIUS = 14;

    public static void apply(JComboBox<?> comboBox) {
        comboBox.setUI(new ModernComboBoxUI());
        comboBox.setFont(Theme.font(Font.BOLD, 14));
        comboBox.setForeground(Theme.TEXT);
        comboBox.setBackground(Theme.SURFACE_RAISED);
        comboBox.setOpaque(false);
        comboBox.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 6));
        comboBox.setPreferredSize(new Dimension(200, 42));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
                setBackground(selected ? Theme.ACCENT : Theme.SURFACE_RAISED);
                setForeground(selected ? Theme.ON_ACCENT : Theme.TEXT);
                return this;
            }
        });
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(Theme.SURFACE_RAISED);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), RADIUS, RADIUS);
        if (comboBox.isFocusOwner()) {
            g2.setColor(Theme.ACCENT);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, RADIUS, RADIUS);
        }

        Object selected = comboBox.getSelectedItem();
        String text = selected != null ? selected.toString() : "No profile";
        g2.setFont(comboBox.getFont());
        g2.setColor(selected != null ? Theme.TEXT : Theme.TEXT_MUTED);
        FontMetrics metrics = g2.getFontMetrics();
        g2.clipRect(0, 0, c.getWidth() - 40, c.getHeight());
        g2.drawString(text, 16, (c.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        g2.dispose();
    }

    @Override
    protected JButton createArrowButton() {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g);
                int x = getWidth() / 2;
                int y = getHeight() / 2;
                g2.setColor(Theme.TEXT_MUTED);
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawPolyline(new int[]{x - 5, x, x + 5}, new int[]{y - 2, y + 3, y - 2}, 3);
                g2.dispose();
            }
        };
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        return button;
    }

    @Override
    protected ComboPopup createPopup() {
        BasicComboPopup popup = new BasicComboPopup(comboBox) {
            @Override
            protected JScrollPane createScroller() {
                JScrollPane scroller = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
                ModernScrollBarUI.apply(scroller);
                return scroller;
            }
        };
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return popup;
    }
}
