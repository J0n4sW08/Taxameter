import javax.swing.*;
import java.awt.*;

public final class Dialogs {

    private Dialogs() {
    }

    public static void showMessage(Frame owner, String title, String message) {
        JDialog dialog = new JDialog(owner, title, true);
        JButton okButton = createButton(dialog, "OK", RoundedButton.Style.PRIMARY, () -> { });
        show(dialog, createText(message), okButton, okButton);
    }

    public static boolean confirm(Frame owner, String title, String message, String confirmText) {
        JDialog dialog = new JDialog(owner, title, true);
        boolean[] confirmed = {false};
        JButton cancelButton = createButton(dialog, "Cancel", RoundedButton.Style.SECONDARY, () -> { });
        JButton confirmButton = createButton(dialog, confirmText, RoundedButton.Style.DANGER,
                () -> confirmed[0] = true);
        show(dialog, createText(message), cancelButton, cancelButton, confirmButton);
        return confirmed[0];
    }

    public static String askText(Frame owner, String title, String message, String confirmText) {
        JDialog dialog = new JDialog(owner, title, true);
        String[] result = {null};

        JTextField field = new JTextField(24);
        field.setFont(Theme.font(Font.PLAIN, 16));
        field.setForeground(Theme.TEXT);
        field.setBackground(Theme.SURFACE_RAISED);
        field.setCaretColor(Theme.ACCENT);
        field.setSelectionColor(Theme.ACCENT);
        field.setSelectedTextColor(Theme.ON_ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(createText(message), BorderLayout.NORTH);
        content.add(field, BorderLayout.CENTER);

        JButton cancelButton = createButton(dialog, "Cancel", RoundedButton.Style.SECONDARY, () -> { });
        JButton confirmButton = createButton(dialog, confirmText, RoundedButton.Style.PRIMARY,
                () -> result[0] = field.getText());
        show(dialog, content, confirmButton, cancelButton, confirmButton);
        return result[0];
    }

    private static void show(JDialog dialog, JComponent content, JButton defaultButton, JButton... buttons) {
        JPanel buttonPanel = new JPanel(new GridLayout(1, 0, 10, 0));
        buttonPanel.setOpaque(false);
        for (JButton button : buttons) {
            buttonPanel.add(button);
        }

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(buttonPanel, BorderLayout.EAST);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(Theme.SURFACE);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));
        mainPanel.add(content, BorderLayout.CENTER);
        mainPanel.add(footer, BorderLayout.SOUTH);

        JRootPane rootPane = dialog.getRootPane();
        rootPane.setDefaultButton(defaultButton);
        rootPane.registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setContentPane(mainPanel);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(dialog.getOwner());
        dialog.setVisible(true);
    }

    private static JButton createButton(JDialog dialog, String text, RoundedButton.Style style, Runnable action) {
        JButton button = new RoundedButton(text, style);
        button.addActionListener(e -> {
            action.run();
            dialog.dispose();
        });
        return button;
    }

    private static JTextArea createText(String message) {
        JTextArea text = new JTextArea(message);
        text.setFont(Theme.font(Font.PLAIN, 15));
        text.setForeground(Theme.TEXT);
        text.setOpaque(false);
        text.setEditable(false);
        text.setFocusable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setBorder(BorderFactory.createEmptyBorder());
        text.setSize(360, Short.MAX_VALUE);
        text.setPreferredSize(new Dimension(360, text.getPreferredSize().height));
        return text;
    }
}
