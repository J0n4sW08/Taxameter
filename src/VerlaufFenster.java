import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class VerlaufFenster extends JDialog {
    private static final DateTimeFormatter GESPEICHERT = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
    private static final DateTimeFormatter ANZEIGE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public VerlaufFenster(JFrame besitzer, List<Fahrt> fahrten) {
        super(besitzer, "Verlauf", true);

        JPanel haupt = new JPanel(new BorderLayout(10, 10));
        haupt.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        haupt.add(mitTitel("Fahrten", fahrtenTabelle(fahrten)), BorderLayout.CENTER);

        JScrollPane summen = mitTitel("Summe pro Profil", summenTabelle(fahrten));
        summen.setPreferredSize(new Dimension(0, 170));
        haupt.add(summen, BorderLayout.SOUTH);

        add(haupt);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(besitzer);
    }

    private JTable fahrtenTabelle(List<Fahrt> fahrten) {
        // Neueste Fahrt zuerst
        List<Fahrt> sortiert = new ArrayList<>(fahrten);
        sortiert.sort(Comparator.comparing(Fahrt::getDatum).reversed());

        DefaultTableModel model = neuesModel("Datum", "Profil", "Dauer", "Preis pro Minute", "Betrag");
        for (Fahrt f : sortiert) {
            model.addRow(new Object[]{datum(f.getDatum()), f.getName(), dauer(f.getSek()),
                    euro(f.getPreisProMinute()), euro(f.getBetrag())});
        }
        return new JTable(model);
    }

    private JTable summenTabelle(List<Fahrt> fahrten) {
        Map<String, List<Fahrt>> proProfil = new TreeMap<>();
        for (Fahrt f : fahrten) {
            proProfil.computeIfAbsent(f.getName(), name -> new ArrayList<>()).add(f);
        }

        DefaultTableModel model = neuesModel("Profil", "Fahrten", "Dauer", "Summe");
        for (Map.Entry<String, List<Fahrt>> eintrag : proProfil.entrySet()) {
            int sek = 0;
            double summe = 0;
            for (Fahrt f : eintrag.getValue()) {
                sek += f.getSek();
                summe += f.getBetrag();
            }
            model.addRow(new Object[]{eintrag.getKey(), eintrag.getValue().size(), dauer(sek), euro(summe)});
        }
        return new JTable(model);
    }

    private DefaultTableModel neuesModel(String... spalten) {
        return new DefaultTableModel(spalten, 0) {
            @Override
            public boolean isCellEditable(int zeile, int spalte) {
                return false;
            }
        };
    }

    private JScrollPane mitTitel(String titel, JTable tabelle) {
        JScrollPane scroll = new JScrollPane(tabelle);
        scroll.setBorder(BorderFactory.createTitledBorder(titel));
        return scroll;
    }

    private String datum(String gespeichert) {
        try {
            return LocalDateTime.parse(gespeichert, GESPEICHERT).format(ANZEIGE);
        } catch (DateTimeParseException e) {
            return gespeichert;
        }
    }

    private String dauer(int sek) {
        return String.format("%02d:%02d", sek / 60, sek % 60);
    }

    private String euro(double betrag) {
        return String.format("%.2f €", betrag);
    }
}
