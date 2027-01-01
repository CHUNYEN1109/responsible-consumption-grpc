package dissys.ca1dis;

import static dissys.ca1dis.GuiCallbacks.onGui;
import static dissys.ca1dis.GuiCallbacks.onGuiRun;

import com.formdev.flatlaf.FlatClientProperties;
import generated.grpc.productTrackService.ProductReply;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import userAndServer.RCPgameClient;

/** Looks up a product by ID and shows its impact. */
class ProductPanel extends JPanel {

    private final RCPgameClient client;

    final JTextField productId = Theme.input(new JTextField());
    final JButton lookUp = Theme.primaryButton("Look up");
    final JLabel message = Theme.message("Enter a product ID, such as A01.");
    final JLabel manufacturer = Theme.value();
    final JLabel material = Theme.value();
    final JLabel carbon = Theme.value();
    final JLabel impactPoints = Theme.value();

    ProductPanel(RCPgameClient client) {
        this.client = client;

        productId.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Product ID");
        productId.getAccessibleContext().setAccessibleName("Product ID");
        productId.addActionListener(e -> lookUp.doClick());
        lookUp.addActionListener(e -> lookUpProduct());

        Theme.card(this,
                Theme.heading("Product impact"),
                Theme.row(productId, lookUp),
                message,
                Theme.columns(
                        Theme.captioned("Manufacturer", manufacturer),
                        Theme.captioned("Material", material),
                        Theme.captioned("Carbon", carbon),
                        Theme.captioned("Impact points", impactPoints)));
    }

    private void lookUpProduct() {
        String id = productId.getText().trim();
        clearValues();
        if (id.isEmpty()) {
            Theme.showError(message, "Enter a product ID, such as A01.");
            return;
        }
        lookUp.setEnabled(false);
        Theme.showMessage(message, "Looking up " + id + "...");
        client.productTrack(id,
                onGui(this::showProduct),
                onGui(this::showFailure),
                onGuiRun(() -> lookUp.setEnabled(true)));
    }

    private void showProduct(ProductReply product) {
        if (!product.getFound()) {
            Theme.showError(message, "Product " + product.getProductId() + " not found.");
            return;
        }
        Theme.showMessage(message, "Showing " + product.getProductId() + ".");
        manufacturer.setText(product.getManufacturer());
        material.setText(product.getDescription());
        carbon.setText(String.valueOf(product.getCarbon()));
        impactPoints.setText(String.valueOf(product.getImpactPoint()));
    }

    private void showFailure(Throwable error) {
        Theme.showError(message, GuiCallbacks.errorText(error));
        lookUp.setEnabled(true);
    }

    private void clearValues() {
        manufacturer.setText(Theme.NO_VALUE);
        material.setText(Theme.NO_VALUE);
        carbon.setText(Theme.NO_VALUE);
        impactPoints.setText(Theme.NO_VALUE);
    }
}
