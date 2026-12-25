import javax.swing.*;
import java.awt.*;

public class RoundedButton extends JButton {
    public enum Style { PRIMARY, SECONDARY, DANGER }

    private static final int RADIUS = 14;

    private Style style;

    public RoundedButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(Theme.font(Font.BOLD, 14));
        setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public void setStyle(Style style) {
        this.style = style;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        }

        g2.setColor(getFillColor());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
        if (isFocusOwner()) {
            g2.setColor(style == Style.PRIMARY ? Theme.TEXT : Theme.ACCENT);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, RADIUS, RADIUS);
        }

        FontMetrics metrics = g2.getFontMetrics(getFont());
        g2.setFont(getFont());
        g2.setColor(getTextColor());
        g2.drawString(getText(), (getWidth() - metrics.stringWidth(getText())) / 2,
                (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        g2.dispose();
    }

    private Color getFillColor() {
        if (!isEnabled()) {
            return Theme.SURFACE_RAISED;
        }
        Color color = style == Style.PRIMARY ? Theme.ACCENT : Theme.SURFACE_RAISED;
        if (getModel().isPressed()) {
            return color.darker();
        }
        if (getModel().isRollover()) {
            return style == Style.PRIMARY ? new Color(0xFFD65C) : Theme.BORDER;
        }
        return color;
    }

    private Color getTextColor() {
        if (!isEnabled()) {
            return Theme.TEXT;
        }
        switch (style) {
            case PRIMARY:
                return Theme.ON_ACCENT;
            case DANGER:
                return Theme.DANGER;
            default:
                return Theme.TEXT;
        }
    }
}
