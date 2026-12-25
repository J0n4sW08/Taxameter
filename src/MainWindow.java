import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainWindow {
    private final JFrame frame = new JFrame("Taximeter");

    private final JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    private final JPanel profilePanel = new JPanel(new GridLayout(1, 5));
    private final JPanel displayPanel = new JPanel(new GridLayout(1, 2));
    private final JPanel pricePanel = new JPanel(new GridLayout(2, 1));
    private final JPanel pricePerMinutePanel = new JPanel(new GridLayout(2, 1));
    private final JPanel controlPanel = new JPanel(new GridLayout(1, 4, 10, 10));

    private final JComboBox<Profile> profileChooser = new JComboBox<>();
    private final JButton newProfileButton = new JButton("New profile");
    private final JButton savePriceButton = new JButton("Save price");
    private final JButton deleteProfileButton = new JButton("Delete profile");
    private final JButton historyButton = new JButton("History");

    private final JLabel timeLabel = new JLabel("00:00");
    private final JLabel priceLabel = new JLabel("0.00 €");
    private final JLabel pricePerMinuteLabel = new JLabel("0.00 € per minute");
    private final JSlider priceSlider = new JSlider(0, 100, 1);

    private final JButton startButton = new JButton("Start");
    private final JButton stopButton = new JButton("Stop");
    private final JButton resetButton = new JButton("Reset");
    private final JButton finishButton = new JButton("Finish ride");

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
        profilePanel.add(profileChooser);
        profilePanel.add(newProfileButton);
        profilePanel.add(savePriceButton);
        profilePanel.add(deleteProfileButton);
        profilePanel.add(historyButton);

        pricePerMinutePanel.add(priceSlider);
        pricePerMinutePanel.add(pricePerMinuteLabel);

        pricePanel.add(priceLabel);
        pricePanel.add(pricePerMinutePanel);

        displayPanel.add(timeLabel);
        displayPanel.add(pricePanel);

        controlPanel.add(startButton);
        controlPanel.add(stopButton);
        controlPanel.add(resetButton);
        controlPanel.add(finishButton);

        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainPanel.add(profilePanel, BorderLayout.NORTH);
        mainPanel.add(displayPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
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
        frame.add(mainPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void startRide() {
        stopwatch.start();
        refreshTimer.start();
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
        String name = JOptionPane.showInputDialog(frame, "Profile name:");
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

        int answer = JOptionPane.showConfirmDialog(frame, "Really delete " + profile.getName() + "?",
                "Delete profile", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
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
        JOptionPane.showMessageDialog(frame, message);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
