import javax.swing.*;
import java.awt.*;

public class Window {
    JFrame fenster = new JFrame("Taxameter");

    private final JPanel leiste = new JPanel(new GridLayout(1, 3, 10, 10));
    private final JPanel anzeige = new JPanel(new GridLayout(1, 2));
    private final JPanel haupt = new JPanel(new BorderLayout(10, 10));
    private final JPanel preisAnzeige = new JPanel(new GridLayout(2, 1));
    private final JPanel preisProMintueAnzeige = new JPanel(new GridLayout(2, 1));

    private final JButton start = new JButton("Start");
    private final JButton stopp = new JButton("Stopp");
    private final JButton reset = new JButton("Reset");

    private final JLabel zeit = new JLabel("00:00");
    private final JLabel preisLable = new JLabel("0,00€");
    private final JLabel preisProMin = new JLabel("0,00€ Pro Minute");

    private final JSlider preisSlider = new JSlider(0, 100, 1);

    private int sek = 0;
    private final Timer timer = new Timer(1000, e -> tick());

    public Window() {
        preisSlider.setMinorTickSpacing(1);

        haupt.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        preisProMintueAnzeige.add(preisSlider);
        preisProMintueAnzeige.add(preisProMin);


        preisAnzeige.add(preisLable);
        preisAnzeige.add(preisProMintueAnzeige);

        anzeige.add(zeit);
        anzeige.add(preisAnzeige);

        leiste.add(start);
        leiste.add(stopp);
        leiste.add(reset);

        haupt.add(anzeige, BorderLayout.CENTER);
        haupt.add(leiste, BorderLayout.SOUTH);

        fenster.add(haupt);
        fenster.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenster.setSize(800, 600);
        fenster.setLocationRelativeTo(null);
        fenster.setVisible(true);
    }

    public void verbindeButton() {
        start.addActionListener(e -> timer.start());
        stopp.addActionListener(e -> timer.stop());
        reset.addActionListener(e -> zurucksetzten());

        preisSlider.addChangeListener(e -> changePreis());
    }

    public void changePreis() {
        preisProMin.setText(String.format("%.2f € pro Minute", preisSlider.getValue() / 10.0));
        aktualisiereAnzeige();
    }


    private void tick() {
        sek++;
        aktualisiereAnzeige();
    }

    private void zurucksetzten() {
        timer.stop();
        sek = 0;
        aktualisiereAnzeige();
    }

    private void aktualisiereAnzeige() {
        double preis = sek / 60.0 * preisSlider.getValue() / 10.0;
        zeit.setText(String.format("%02d:%02d", sek / 60, sek % 60));
        preisLable.setText(String.format("%.2f €", preis));
    }
}
