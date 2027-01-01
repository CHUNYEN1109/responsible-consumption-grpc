package dissys.ca1dis;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import userAndServer.RCPgameClient;

/**
 * The main window: one card per feature.
 *
 * @author brad1109
 */
public class MainServerGui extends JFrame {

    public MainServerGui(RCPgameClient client) {
        super("Responsible Consumption");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel cards = new JPanel();
        cards.setOpaque(false);
        Theme.stack(cards,
                Theme.title("Responsible Consumption"),
                new ProductPanel(client),
                new TripsPanel(client),
                new PetPanel(client));

        JPanel page = Theme.page();
        page.setLayout(new BorderLayout());
        page.add(cards, BorderLayout.NORTH); // extra height stays below the cards
        setContentPane(page);

        pack();
        setSize(Math.max(getWidth(), 640), getHeight());
        setMinimumSize(getSize());
    }
}
