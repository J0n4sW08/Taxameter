import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HistoryWindow extends JDialog {
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT);

    public HistoryWindow(JFrame owner, List<Ride> rides) {
        super(owner, "History", true);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        main.add(withTitle("Rides", createRidesTable(rides)), BorderLayout.CENTER);

        JScrollPane totals = withTitle("Total per profile", createTotalsTable(rides));
        totals.setPreferredSize(new Dimension(0, 170));
        main.add(totals, BorderLayout.SOUTH);

        add(main);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(owner);
    }

    private JTable createRidesTable(List<Ride> rides) {
        List<Ride> sorted = new ArrayList<>(rides);
        sorted.sort(Comparator.comparing(Ride::getDate).reversed());

        DefaultTableModel model = createModel("Date", "Profile", "Duration", "Price per minute", "Amount");
        for (Ride ride : sorted) {
            model.addRow(new Object[]{formatDate(ride.getDate()), ride.getProfileName(), formatDuration(ride.getSeconds()),
                    formatEuro(ride.getPricePerMinute()), formatEuro(ride.getAmount())});
        }
        return new JTable(model);
    }

    private JTable createTotalsTable(List<Ride> rides) {
        Map<String, List<Ride>> ridesByProfile = new TreeMap<>();
        for (Ride ride : rides) {
            ridesByProfile.computeIfAbsent(ride.getProfileName(), name -> new ArrayList<>()).add(ride);
        }

        DefaultTableModel model = createModel("Profile", "Rides", "Duration", "Total");
        for (Map.Entry<String, List<Ride>> entry : ridesByProfile.entrySet()) {
            int seconds = 0;
            double total = 0;
            for (Ride ride : entry.getValue()) {
                seconds += ride.getSeconds();
                total += ride.getAmount();
            }
            model.addRow(new Object[]{entry.getKey(), entry.getValue().size(), formatDuration(seconds), formatEuro(total)});
        }
        return new JTable(model);
    }

    private DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JScrollPane withTitle(String title, JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
    }

    private String formatDate(String saved) {
        try {
            return LocalDateTime.parse(saved, Ride.DATE_FORMAT).format(DISPLAY_FORMAT);
        } catch (DateTimeParseException e) {
            return saved;
        }
    }

    private String formatDuration(int seconds) {
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }

    private String formatEuro(double amount) {
        return String.format("%.2f €", amount);
    }
}
