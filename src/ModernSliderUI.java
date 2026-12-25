import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.event.MouseEvent;

public class ModernSliderUI extends BasicSliderUI {
    private static final int THUMB_SIZE = 22;
    private static final int TRACK_HEIGHT = 6;

    public ModernSliderUI(JSlider slider) {
        super(slider);
    }

    @Override
    protected Dimension getThumbSize() {
        return new Dimension(THUMB_SIZE, THUMB_SIZE);
    }

    @Override
    public void paintTrack(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        int y = trackRect.y + (trackRect.height - TRACK_HEIGHT) / 2;
        int filled = thumbRect.x + thumbRect.width / 2 - trackRect.x;
        g2.setColor(Theme.BORDER);
        g2.fillRoundRect(trackRect.x, y, trackRect.width, TRACK_HEIGHT, TRACK_HEIGHT, TRACK_HEIGHT);
        g2.setColor(Theme.ACCENT);
        g2.fillRoundRect(trackRect.x, y, filled, TRACK_HEIGHT, TRACK_HEIGHT, TRACK_HEIGHT);
        g2.dispose();
    }

    @Override
    public void paintThumb(Graphics g) {
        Graphics2D g2 = Theme.smooth(g);
        g2.setColor(slider.isFocusOwner() ? Theme.TEXT : Theme.ACCENT);
        g2.fillOval(thumbRect.x, thumbRect.y, THUMB_SIZE - 1, THUMB_SIZE - 1);
        g2.setColor(Theme.ACCENT);
        g2.fillOval(thumbRect.x + 3, thumbRect.y + 3, THUMB_SIZE - 7, THUMB_SIZE - 7);
        g2.dispose();
    }

    @Override
    public void paintFocus(Graphics g) {
    }

    @Override
    protected TrackListener createTrackListener(JSlider slider) {
        return new TrackListener() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (slider.isEnabled() && !thumbRect.contains(e.getPoint())) {
                    slider.setValue(valueForXPosition(e.getX()));
                }
                super.mousePressed(e);
            }
        };
    }
}
