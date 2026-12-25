import com.google.gson.JsonParseException;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Window {
    JFrame fenster = new JFrame("Taxameter");

    private final JPanel leiste = new JPanel(new GridLayout(1, 4, 10, 10));
    private final JPanel anzeige = new JPanel(new GridLayout(1, 2));
    private final JPanel haupt = new JPanel(new BorderLayout(10, 10));
    private final JPanel preisAnzeige = new JPanel(new GridLayout(2, 1));
    private final JPanel preisProMintueAnzeige = new JPanel(new GridLayout(2, 1));
    private final JPanel profileChooserAnzeige = new JPanel(new GridLayout(1, 3));

    private final JButton start = new JButton("Start");
    private final JButton stopp = new JButton("Stopp");
    private final JButton reset = new JButton("Reset");
    private final JButton beenden = new JButton("Fahrt beenden");
    private JButton newProfile = new JButton("Neues Profil");
    private final JButton verlauf = new JButton("Verlauf");

    private final JLabel zeit = new JLabel("00:00");
    private final JLabel preisLable = new JLabel("0,00€");
    private final JLabel preisProMin = new JLabel("0,00€ Pro Minute");

    private final JSlider preisSlider = new JSlider(0, 100, 1);

    private int sek = 0;
    private final Timer timer = new Timer(1000, e -> tick());

    private JComboBox<Profile> profileChooser = new JComboBox<>();

    private ProfileManager manager;
    private Fahrtenmanager fahrtenManager;


    public Window(ProfileManager manger, Fahrtenmanager fahrtenManager) {
        this.manager = manger;
        this.fahrtenManager = fahrtenManager;

        profileChooserAnzeige.add(profileChooser);
        profileChooserAnzeige.add(newProfile);
        profileChooserAnzeige.add(verlauf);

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
        leiste.add(beenden);

        haupt.add(profileChooserAnzeige, BorderLayout.NORTH);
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
        beenden.addActionListener(e -> fahrtBeenden());

        preisSlider.addChangeListener(e -> changePreis());

        profileChooser.addActionListener(e -> profilAnwenden());
        newProfile.addActionListener(e -> profilAnlegen());
        verlauf.addActionListener(e -> verlaufAnzeigen());
    }

    public void ladeProfile() {
        profileChooser.removeAllItems();
        try {
            for (Profile p : manager.listen()){
                profileChooser.addItem(p);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void profilAnwenden(){
        Profile p = (Profile) profileChooser.getSelectedItem();
        if (p != null) {
            preisSlider.setValue((int) Math.round(p.getPreis() * 10));
        }
    }

    public void profilAnlegen(){
        String name = JOptionPane.showInputDialog(fenster, "Name of Profile");
        if (name == null){
            return;
        }
        name = name.trim();
        try {
            manager.speichern(new Profile(name, preisSlider.getValue() / 10.0));
            ladeProfile();
            waehleProfil(name);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void waehleProfil(String name){
        for (int i = 0; i < profileChooser.getItemCount(); i++) {
            if (profileChooser.getItemAt(i).getName().equals(name)){
                profileChooser.setSelectedIndex(i);
                return;
            }
        }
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

    private void fahrtBeenden() {
        timer.stop();
        if (sek == 0) {
            return;
        }
        Profile p = (Profile) profileChooser.getSelectedItem();
        String name = p != null ? p.getName() : "ohne Profil";
        double betrag = Math.round(berechnePreis() * 100) / 100.0;
        try {
            fahrtenManager.speichern(new Fahrt(name, sek, preisSlider.getValue() / 10.0, betrag));
        } catch (IOException e) {
            // Nicht zurücksetzen, damit die Fahrt nicht verloren geht
            JOptionPane.showMessageDialog(fenster, "Fahrt konnte nicht gespeichert werden: " + e.getMessage(),
                    "Fehler", JOptionPane.ERROR_MESSAGE);
            return;
        }
        zurucksetzten();
    }

    private void verlaufAnzeigen() {
        try {
            new VerlaufFenster(fenster, fahrtenManager.listen()).setVisible(true);
        } catch (IOException | JsonParseException e) {
            JOptionPane.showMessageDialog(fenster, "Verlauf konnte nicht geladen werden: " + e.getMessage(),
                    "Fehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double berechnePreis() {
        return sek / 60.0 * preisSlider.getValue() / 10.0;
    }

    private void aktualisiereAnzeige() {
        double preis = berechnePreis();
        zeit.setText(String.format("%02d:%02d", sek / 60, sek % 60));
        preisLable.setText(String.format("%.2f €", preis));
    }
}
