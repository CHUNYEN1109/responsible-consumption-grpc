package dissys.ca1dis;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Collections;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;

/**
 * The look of the whole GUI: colours, spacing and the building blocks the
 * screens are made of. Change styling here, not in the screens.
 */
final class Theme {

    private static final String ACCENT = "#2f6b4f";
    private static final String BACKGROUND = "#eef1ef";
    private static final String CARD = "#ffffff";
    private static final String TEXT = "#1d2822";
    private static final String MUTED = "#5d6b63";
    private static final String ERROR = "#b3261e";

    private static final int CORNER = 8;
    private static final int GAP = 14;
    private static final int PADDING = 24;

    /** Shown in place of a value that has not been loaded. */
    static final String NO_VALUE = "\u2013";

    private Theme() {
    }

    /** Must run before the first window is created. */
    static void install() {
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", ACCENT));
        FlatLightLaf.setup();
        UIManager.put("Button.arc", CORNER);
        UIManager.put("Component.arc", CORNER);
        UIManager.put("TextComponent.arc", CORNER);
    }

    // ---- containers ----

    /** The window background. */
    static JPanel page() {
        JPanel page = new JPanel();
        page.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        style(page, "background: " + BACKGROUND);
        return page;
    }

    /** Turns a panel into a white card with the rows stacked inside it. */
    static void card(JPanel panel, JComponent... rows) {
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING, PADDING, PADDING, PADDING));
        style(panel, "background: " + CARD + "; arc: " + 2 * CORNER);
        stack(panel, rows);
    }

    /** Stacks rows from top to bottom, each as wide as the panel. */
    static void stack(JPanel panel, JComponent... rows) {
        panel.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        for (JComponent row : rows) {
            panel.add(row, c);
            c.insets = new Insets(GAP, 0, 0, 0);
        }
    }

    /** A row with one component that stretches and one on the right that does not. */
    static JPanel row(JComponent main, JComponent right) {
        JPanel row = new JPanel(new BorderLayout(GAP, 0));
        row.setOpaque(false);
        row.add(main, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    /** Buttons side by side, starting at the left edge. */
    static JPanel buttons(JButton... buttons) {
        JPanel group = new JPanel(new GridLayout(1, 0, GAP / 2, 0));
        group.setOpaque(false);
        for (JButton button : buttons) {
            group.add(button);
        }
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(group);
        return left;
    }

    /** Equal columns, used for a line of facts. */
    static JPanel columns(JComponent... columns) {
        JPanel row = new JPanel(new GridLayout(1, 0, GAP, 0));
        row.setOpaque(false);
        for (JComponent column : columns) {
            row.add(column);
        }
        return row;
    }

    /** A small caption above a value or an input field. */
    static JPanel captioned(String caption, JComponent content) {
        JLabel label = new JLabel(caption);
        label.setLabelFor(content);
        style(label, "foreground: " + MUTED);
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(label, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    // ---- components ----

    /** The heading of a window. */
    static JLabel title(String text) {
        return label(text, "h1");
    }

    /** The heading of a card. */
    static JLabel heading(String text) {
        return label(text, "h3");
    }

    /** A value that is filled in later. */
    static JLabel value() {
        return label(NO_VALUE, "h4");
    }

    static JLabel message(String text) {
        JLabel label = new JLabel();
        showMessage(label, text);
        return label;
    }

    static void showMessage(JLabel label, String text) {
        style(label, "foreground: " + MUTED);
        label.setText(text);
    }

    static void showError(JLabel label, String text) {
        style(label, "foreground: " + ERROR);
        label.setText(text);
    }

    static <T extends JTextField> T input(T field) {
        style(field, "margin: 6,10,6,10");
        return field;
    }

    static JButton button(String text) {
        JButton button = new JButton(text);
        style(button, "margin: 6,16,6,16");
        return button;
    }

    /** The main action of a card. */
    static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        style(button, "margin: 6,16,6,16; borderWidth: 0; background: " + ACCENT + "; foreground: " + CARD);
        return button;
    }

    private static JLabel label(String text, String typography) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE_CLASS, typography);
        style(label, "foreground: " + TEXT);
        return label;
    }

    private static void style(JComponent component, String style) {
        component.putClientProperty(FlatClientProperties.STYLE, style);
    }
}
