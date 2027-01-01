package dissys.ca1dis;

import static dissys.ca1dis.GuiCallbacks.onGui;
import static dissys.ca1dis.GuiCallbacks.onGuiRun;

import generated.grpc.virtualPetService.VirtualPetReply;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import userAndServer.RCPgameClient;

/** Shows the pet's level and credit, loaded as soon as the panel is created. */
class PetPanel extends JPanel {

    private final RCPgameClient client;

    final JButton refresh = Theme.button("Refresh");
    final JLabel message = Theme.message("");
    final JLabel level = Theme.value();
    final JLabel credit = Theme.value();

    PetPanel(RCPgameClient client) {
        this.client = client;

        refresh.addActionListener(e -> loadStatus());

        Theme.card(this,
                Theme.row(Theme.heading("Your pet"), refresh),
                message,
                Theme.columns(
                        Theme.captioned("Level", level),
                        Theme.captioned("Credit", credit)));
        loadStatus();
    }

    private void loadStatus() {
        refresh.setEnabled(false);
        Theme.showMessage(message, "Checking on your pet...");
        client.getVirtualStatus(
                onGui(this::showStatus),
                onGui(this::showFailure),
                onGuiRun(() -> refresh.setEnabled(true)));
    }

    private void showStatus(VirtualPetReply pet) {
        Theme.showMessage(message, "Up to date.");
        level.setText(String.valueOf(pet.getLevel()));
        credit.setText(String.valueOf(pet.getPersonalCredit().getTotalCredit()));
    }

    private void showFailure(Throwable error) {
        Theme.showError(message, GuiCallbacks.errorText(error));
        refresh.setEnabled(true);
    }
}
