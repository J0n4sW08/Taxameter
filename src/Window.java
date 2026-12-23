import javax.swing.*;
import java.awt.*;
import javax.swing.Timer;



public class Window {
    JFrame fenster = new JFrame("Taxameter");

    private JButton start = new JButton("Start");
    private JButton stopp = new JButton("Stopp");
    private JButton reset = new JButton("Reset");

    private JLabel zeit = new JLabel("00:00");
    private JLabel preis = new JLabel("0,00€");

    private int sek = 0;
    private Timer timer = new Timer(1000, e -> tick());
    public void setUp(){
        JPanel leiste = new JPanel(new GridLayout(1,3,10,10));
        JPanel anzeige = new JPanel(new GridLayout(1,2));
        JPanel haupt = new JPanel(new BorderLayout(10,10));
        haupt.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));


        anzeige.add(zeit);
        anzeige.add(preis);

        leiste.add(start);
        leiste.add(stopp);
        leiste.add(reset);

        haupt.add(anzeige, BorderLayout.CENTER);
        haupt.add(leiste, BorderLayout.SOUTH);

        verbindeButton();

        fenster.add(haupt);
        fenster.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenster.setSize(800,600);
        fenster.setLocationRelativeTo(null);
        fenster.setVisible(true);
    }

    public void verbindeButton(){
        start.addActionListener(e -> timer.start());
        stopp.addActionListener(e -> timer.stop());
        reset.addActionListener(e -> zurucksetzten());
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
        zeit.setText(String.format("%02d:%02d", sek / 60, sek % 60));
    }
}
