package dissys.ca1dis;

import java.awt.GridBagLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import userAndServer.RCPgameClient;

/**
 * The login window. Opens the main window after a successful login.
 *
 * @author brad1109
 */
public class LoginSystemGui extends JFrame {

    static {
        Theme.install(); // this is the first window, so the theme is set here
    }

    private final RCPgameClient client;

    private final JTextField userId = Theme.input(new JTextField(22));
    private final JPasswordField password = Theme.input(new JPasswordField(22));
    private final JButton logIn = Theme.primaryButton("Log in");
    private final JLabel message = Theme.message("Responsible Consumption");

    public LoginSystemGui(RCPgameClient client) {
        super("Responsible Consumption");
        this.client = client;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        logIn.addActionListener(e -> logIn());
        getRootPane().setDefaultButton(logIn); // Enter logs in

        JPanel card = new JPanel();
        Theme.card(card,
                Theme.title("Welcome back"),
                message,
                Theme.captioned("User ID", userId),
                Theme.captioned("Password", password),
                logIn);

        JPanel page = Theme.page();
        page.setLayout(new GridBagLayout()); // centres the card
        page.add(card);
        setContentPane(page);

        pack();
        setSize(480, 480);
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void logIn() {
        String id = userId.getText().trim();
        // passwords are not trimmed: spaces can be part of a password
        String secret = new String(password.getPassword());
        logIn.setEnabled(false);
        logIn.setText("Logging in...");

        // loginfunction blocks until the server answers, so keep it off the GUI thread
        new Thread(() -> {
            boolean success = client.loginfunction(id, secret);
            SwingUtilities.invokeLater(() -> finishLogin(success));
        }).start();
    }

    private void finishLogin(boolean success) {
        if (success) {
            MainServerGui main = new MainServerGui(client);
            main.setLocationRelativeTo(null);
            main.setVisible(true);
            dispose();
            return;
        }
        logIn.setEnabled(true);
        logIn.setText("Log in");
        password.setText("");
        password.requestFocusInWindow();
        // the client reports a wrong password and an unreachable server the same way
        Theme.showError(message, "<html>Couldn't log in. Check your details<br>and that the server is running.</html>");
    }

    /** Same as running RCPgameClient. */
    public static void main(String[] args) throws Exception {
        RCPgameClient.main(args);
    }
}
