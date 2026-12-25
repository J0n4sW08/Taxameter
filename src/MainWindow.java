import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainWindow {
    private final JFrame frame = new JFrame("Taximeter");

    private final JComboBox<Profile> profileChooser = new JComboBox<>();
    private final JButton newProfileButton = new RoundedButton("New profile", RoundedButton.Style.SECONDARY);
    private final JButton savePriceButton = new RoundedButton("Save price", RoundedButton.Style.SECONDARY);
    private final JButton deleteProfileButton = new RoundedButton("Delete profile", RoundedButton.Style.DANGER);
    private final JButton historyButton = new RoundedButton("History", RoundedButton.Style.SECONDARY);

    private final JLabel statusLabel = Theme.label("Ready", Font.BOLD, 14, Theme.TEXT_MUTED);
    private final JLabel priceLabel = Theme.label("0.00 €", Font.BOLD, 84, Theme.ACCENT);
    private final JLabel timeLabel = Theme.label("00:00", Font.BOLD, 34, Theme.TEXT);
    private final JLabel pricePerMinuteLabel = Theme.label("0.00 € per minute", Font.BOLD, 18, Theme.TEXT);
    private final JSlider priceSlider = new JSlider(0, 100, 1);

    private final JButton startButton = new RoundedButton("Start", RoundedButton.Style.PRIMARY);
    private final JButton stopButton = new RoundedButton("Stop", RoundedButton.Style.SECONDARY);
    private final JButton resetButton = new RoundedButton("Reset", RoundedButton.Style.SECONDARY);
    private final RoundedButton finishButton = new RoundedButton("Finish ride", RoundedButton.Style.SECONDARY);

    private final Stopwatch stopwatch = new Stopwatch();
    private final Timer refreshTimer = new Timer(200, e -> updateDisplay());

    private final ProfileManager profileManager;
    private final RideManager rideManager;

    public MainWindow(ProfileManager profileManager, RideManager rideManager) {
        this.profileManager = profileManager;
        this.rideManager = rideManager;

        buildLayout();
        connectListeners();
        updatePrice();
        showFrame();
        loadProfiles();
    }

    private void buildLayout() {
        ModernComboBoxUI.apply(profileChooser);
        priceSlider.setUI(new ModernSliderUI(priceSlider));
        priceSlider.setOpaque(false);

        JPanel settingsAndControls = createPanel(new BorderLayout(0, 16));
        settingsAndControls.add(createSettingsPanel(), BorderLayout.CENTER);
        settingsAndControls.add(createControlPanel(), BorderLayout.SOUTH);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));
        mainPanel.add(createHeader(), BorderLayout.NORTH);
        mainPanel.add(createMeterPanel(), BorderLayout.CENTER);
        mainPanel.add(settingsAndControls, BorderLayout.SOUTH);
        frame.setContentPane(mainPanel);
    }

    private JPanel createHeader() {
        JPanel header = createPanel(new BorderLayout());
        header.add(Theme.label("Taximeter", Font.BOLD, 26, Theme.TEXT), BorderLayout.WEST);
        header.add(historyButton, BorderLayout.EAST);
        return header;
    }

    private JPanel createMeterPanel() {
        JPanel values = createPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        values.add(statusLabel, constraints);
        values.add(priceLabel, constraints);
        values.add(timeLabel, constraints);

        JPanel meter = new RoundedPanel(new BorderLayout());
        meter.add(values, BorderLayout.CENTER);
        return meter;
    }

    private JPanel createSettingsPanel() {
        JPanel profileButtons = createPanel(new GridLayout(1, 2, 10, 0));
        profileButtons.add(newProfileButton);
        profileButtons.add(deleteProfileButton);

        JPanel profileRow = createPanel(new BorderLayout(10, 0));
        profileRow.add(profileChooser, BorderLayout.CENTER);
        profileRow.add(profileButtons, BorderLayout.EAST);

        JPanel priceRow = createPanel(new BorderLayout(16, 0));
        pricePerMinuteLabel.setPreferredSize(new Dimension(190, 42));
        priceRow.add(pricePerMinuteLabel, BorderLayout.WEST);
        priceRow.add(priceSlider, BorderLayout.CENTER);
        priceRow.add(savePriceButton, BorderLayout.EAST);

        JPanel settings = new RoundedPanel(new GridLayout(2, 1, 0, 14));
        settings.add(profileRow);
        settings.add(priceRow);
        return settings;
    }

    private JPanel createControlPanel() {
        JPanel controls = createPanel(new GridLayout(1, 4, 12, 0));
        for (JButton button : List.of(startButton, stopButton, resetButton, finishButton)) {
            button.setFont(Theme.font(Font.BOLD, 16));
            button.setPreferredSize(new Dimension(150, 54));
            controls.add(button);
        }
        return controls;
    }

    private JPanel createPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    private void connectListeners() {
        profileChooser.addActionListener(e -> applyProfile());
        newProfileButton.addActionListener(e -> createProfile());
        savePriceButton.addActionListener(e -> savePrice());
        deleteProfileButton.addActionListener(e -> deleteProfile());
        historyButton.addActionListener(e -> showHistory());

        priceSlider.addChangeListener(e -> updatePrice());

        startButton.addActionListener(e -> startRide());
        stopButton.addActionListener(e -> stopRide());
        resetButton.addActionListener(e -> resetRide());
        finishButton.addActionListener(e -> finishRide());
    }

    private void showFrame() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(860, 660);
        frame.setMinimumSize(new Dimension(760, 600));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void startRide() {
        stopwatch.start();
        refreshTimer.start();
        updateDisplay();
    }

    private void stopRide() {
        stopwatch.stop();
        refreshTimer.stop();
        updateDisplay();
    }

    private void resetRide() {
        stopwatch.reset();
        refreshTimer.stop();
        updateDisplay();
    }

    private void finishRide() {
        stopRide();
        int seconds = stopwatch.getSeconds();
        if (seconds > 0) {
            Profile profile = getSelectedProfile();
            String profileName = profile != null ? profile.getName() : "No profile";
            double amount = Math.round(calculatePrice(seconds) * 100) / 100.0;
            try {
                rideManager.save(new Ride(profileName, seconds, getPricePerMinute(), amount));
            } catch (IOException e) {
                showError("Could not save ride: " + e.getMessage());
                return;
            }
        }
        resetRide();
    }

    private void updatePrice() {
        pricePerMinuteLabel.setText(String.format("%.2f € per minute", getPricePerMinute()));
        updateDisplay();
    }

    private void updateDisplay() {
        int seconds = stopwatch.getSeconds();
        timeLabel.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
        priceLabel.setText(String.format("%.2f €", calculatePrice(seconds)));
        updateControls(seconds);
    }

    private void updateControls(int seconds) {
        boolean running = stopwatch.isRunning();
        boolean started = running || seconds > 0;

        startButton.setText(started ? "Resume" : "Start");
        startButton.setEnabled(!running);
        stopButton.setEnabled(running);
        resetButton.setEnabled(started);
        finishButton.setEnabled(started);
        finishButton.setStyle(running ? RoundedButton.Style.PRIMARY : RoundedButton.Style.SECONDARY);

        statusLabel.setText(running ? "Running" : started ? "Paused" : "Ready");
        statusLabel.setForeground(running ? Theme.SUCCESS : Theme.TEXT_MUTED);
    }

    private double getPricePerMinute() {
        return priceSlider.getValue() / 10.0;
    }

    private double calculatePrice(int seconds) {
        return seconds / 60.0 * getPricePerMinute();
    }

    private void loadProfiles() {
        profileChooser.removeAllItems();
        try {
            for (Profile profile : profileManager.loadAll()) {
                profileChooser.addItem(profile);
            }
            warnAboutUnreadableFiles(profileManager.getUnreadableFiles());
        } catch (IOException e) {
            showError("Could not load profiles: " + e.getMessage());
        }
    }

    private void applyProfile() {
        Profile profile = getSelectedProfile();
        if (profile != null) {
            priceSlider.setValue((int) Math.round(profile.getPricePerMinute() * 10));
        }
    }

    private void createProfile() {
        String name = Dialogs.askText(frame, "New profile", "Profile name", "Create");
        if (name == null) {
            return;
        }
        name = name.trim();
        try {
            if (profileManager.exists(name)) {
                showMessage("The profile \"" + name + "\" already exists.");
                return;
            }
            profileManager.save(new Profile(name, getPricePerMinute()));
            loadProfiles();
            selectProfile(name);
        } catch (IllegalArgumentException e) {
            showMessage("Invalid name. Allowed are letters, digits, spaces, _ and -.");
        } catch (IOException e) {
            showError("Could not save profile: " + e.getMessage());
        }
    }

    private void savePrice() {
        Profile profile = getSelectedProfile();
        if (profile == null) {
            return;
        }
        try {
            profileManager.save(new Profile(profile.getName(), getPricePerMinute()));
            loadProfiles();
            selectProfile(profile.getName());
        } catch (IOException e) {
            showError("Could not save price: " + e.getMessage());
        }
    }

    private void deleteProfile() {
        Profile profile = getSelectedProfile();
        if (profile == null) {
            return;
        }
        if (stopwatch.isRunning() || stopwatch.getSeconds() > 0) {
            showMessage("Please finish the ride first.");
            return;
        }

        if (!Dialogs.confirm(frame, "Delete profile", "Really delete " + profile.getName() + "?", "Delete")) {
            return;
        }
        try {
            profileManager.delete(profile);
            loadProfiles();
        } catch (IOException e) {
            showError("Could not delete profile: " + e.getMessage());
        }
    }

    private Profile getSelectedProfile() {
        return (Profile) profileChooser.getSelectedItem();
    }

    private void selectProfile(String name) {
        for (int i = 0; i < profileChooser.getItemCount(); i++) {
            if (profileChooser.getItemAt(i).getName().equals(name)) {
                profileChooser.setSelectedIndex(i);
                return;
            }
        }
    }

    private void showHistory() {
        try {
            List<Ride> rides = rideManager.loadAll();
            warnAboutUnreadableFiles(rideManager.getUnreadableFiles());
            new HistoryWindow(frame, rides).setVisible(true);
        } catch (IOException e) {
            showError("Could not load history: " + e.getMessage());
        }
    }

    private void warnAboutUnreadableFiles(List<String> files) {
        if (!files.isEmpty()) {
            showError("These files are damaged and were skipped:\n" + String.join("\n", files));
        }
    }

    private void showMessage(String message) {
        Dialogs.showMessage(frame, "Taximeter", message);
    }

    private void showError(String message) {
        Dialogs.showMessage(frame, "Error", message);
    }
}
