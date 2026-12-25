import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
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

        JButton closeButton = new RoundedButton("Close", RoundedButton.Style.SECONDARY);
        closeButton.addActionListener(e -> dispose());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(Theme.label("History", Font.BOLD, 22, Theme.TEXT), BorderLayout.WEST);
        header.add(closeButton, BorderLayout.EAST);

        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(Theme.BACKGROUND);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        main.add(header, BorderLayout.NORTH);
        main.add(createCard("Rides", createRidesTable(rides)), BorderLayout.CENTER);

        JPanel totals = createCard("Total per profile", createTotalsTable(rides));
        totals.setPreferredSize(new Dimension(0, 200));
        main.add(totals, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        setContentPane(main);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(780, 620);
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
        JTable table = createTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(170);
        return table;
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
        return createTable(model);
    }

    private DefaultTableModel createModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(Theme.font(Font.PLAIN, 14));
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.SURFACE);
        table.setSelectionForeground(Theme.TEXT);
        table.setSelectionBackground(Theme.SURFACE_RAISED);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, createCellRenderer(Theme.TEXT, Font.PLAIN));

        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(createCellRenderer(Theme.TEXT_MUTED, Font.BOLD));
        header.setBackground(Theme.SURFACE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));
        return table;
    }

    private DefaultTableCellRenderer createCellRenderer(Color color, int fontStyle) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, false, row, column);
                setFont(Theme.font(fontStyle, 14));
                setForeground(color);
                setBackground(selected ? Theme.SURFACE_RAISED : Theme.SURFACE);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                setHorizontalAlignment(isText(table.getColumnName(column)) ? LEFT : RIGHT);
                return this;
            }
        };
    }

    private boolean isText(String columnName) {
        return columnName.equals("Date") || columnName.equals("Profile");
    }

    private JPanel createCard(String title, JTable table) {
        JPanel card = new RoundedPanel(new BorderLayout(0, 10));
        card.add(Theme.label(title, Font.BOLD, 18, Theme.TEXT), BorderLayout.NORTH);
        if (table.getRowCount() == 0) {
            card.add(Theme.label("No rides yet", Font.PLAIN, 14, Theme.TEXT_MUTED), BorderLayout.CENTER);
            return card;
        }

        JScrollPane scrollPane = new JScrollPane(table);
        ModernScrollBarUI.apply(scrollPane);
        scrollPane.setBackground(Theme.SURFACE);
        scrollPane.getViewport().setBackground(Theme.SURFACE);
        scrollPane.setColumnHeaderView(table.getTableHeader());
        scrollPane.getColumnHeader().setBackground(Theme.SURFACE);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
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
