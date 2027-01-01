package dissys.ca1dis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import userAndServer.RCPgameClient;

/** Clicks through each card of the main window against an in-process server. */
class GuiPanelsTest {

    private Server server;
    private ManagedChannel channel;
    private RCPgameClient client;

    @BeforeEach
    void start() throws Exception {
        String name = InProcessServerBuilder.generateName();
        // directExecutor: a reply is already queued for the GUI thread when a click returns
        server = InProcessServerBuilder.forName(name).directExecutor()
                .addService(new ProducttrackServer())
                .addService(new SustainableTrackServer())
                .addService(new VirtualPetServer())
                .build().start();
        channel = InProcessChannelBuilder.forName(name).directExecutor().build();
        client = new RCPgameClient(channel);
    }

    @AfterEach
    void stop() throws Exception {
        channel.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
        stopServer();
    }

    // ---- product ----

    @Test
    void productDetailsAreShown() throws Exception {
        ProductPanel panel = onGuiThread(() -> new ProductPanel(client));
        lookUp(panel, " A01 ");
        assertEquals("Zara", panel.manufacturer.getText());
        assertEquals("Cotton", panel.material.getText());
        assertEquals("7.8", panel.carbon.getText());
        assertEquals("-7", panel.impactPoints.getText());
        assertTrue(panel.lookUp.isEnabled());
    }

    @Test
    void unknownProductClearsThePreviousResult() throws Exception {
        ProductPanel panel = onGuiThread(() -> new ProductPanel(client));
        lookUp(panel, "A01");
        lookUp(panel, "A99");
        assertEquals("Product A99 not found.", panel.message.getText());
        assertEquals(Theme.NO_VALUE, panel.manufacturer.getText());
        assertTrue(panel.lookUp.isEnabled());
    }

    @Test
    void emptyProductIdAsksForOne() throws Exception {
        ProductPanel panel = onGuiThread(() -> new ProductPanel(client));
        lookUp(panel, "  ");
        assertEquals("Enter a product ID, such as A01.", panel.message.getText());
        assertTrue(panel.lookUp.isEnabled());
    }

    @Test
    void productLookupCanBeRetriedAfterAnError() throws Exception {
        ProductPanel panel = onGuiThread(() -> new ProductPanel(client));
        stopServer();
        lookUp(panel, "A01");
        assertEquals("Couldn't reach the server. Check that it is running.", panel.message.getText());
        assertTrue(panel.lookUp.isEnabled());
    }

    // ---- trips ----

    @Test
    void finishingTheDayShowsTotals() throws Exception {
        TripsPanel panel = onGuiThread(() -> new TripsPanel(client));
        assertFalse(panel.finishDay.isEnabled());

        click(panel.walk);
        click(panel.metro);
        click(panel.bus);
        click(panel.walk);
        assertEquals("Walk x2, Metro x1, Bus x1", panel.message.getText());
        assertEquals(Theme.NO_VALUE, panel.totalCredit.getText());

        click(panel.finishDay);
        assertEquals("5", panel.totalCredit.getText());
        assertEquals("-0.4", panel.totalCarbon.getText());
        assertTrue(panel.date.getText().matches("\\d{2}-\\d{2}-\\d{4}"), panel.date.getText());
        assertFalse(panel.finishDay.isEnabled());
    }

    @Test
    void nextTripAfterFinishStartsANewDay() throws Exception {
        TripsPanel panel = onGuiThread(() -> new TripsPanel(client));
        click(panel.walk);
        click(panel.finishDay);

        click(panel.metro);
        assertEquals("Metro x1", panel.message.getText());
        assertEquals(Theme.NO_VALUE, panel.totalCredit.getText());

        click(panel.finishDay);
        assertEquals("1", panel.totalCredit.getText());
    }

    @Test
    void brokenTripStreamShowsAnErrorAndAllowsANewDay() throws Exception {
        TripsPanel panel = onGuiThread(() -> new TripsPanel(client));
        click(panel.walk);
        stopServer();
        flushGui();
        assertEquals("Couldn't reach the server. Check that it is running.", panel.message.getText());
        assertTrue(panel.walk.isEnabled());
        assertFalse(panel.finishDay.isEnabled());
    }

    // ---- pet ----

    @Test
    void petStatusLoadsWithoutAClick() throws Exception {
        PetPanel panel = onGuiThread(() -> new PetPanel(client));
        assertEquals("7", panel.level.getText());
        assertEquals("5", panel.credit.getText());
        assertTrue(panel.refresh.isEnabled());
    }

    // ---- helpers ----

    private static void lookUp(ProductPanel panel, String id) throws Exception {
        onGuiThread(() -> {
            panel.productId.setText(id);
            return null;
        });
        click(panel.lookUp);
    }

    private static void click(JButton button) throws Exception {
        onGuiThread(() -> {
            button.doClick(0);
            return null;
        });
    }

    /** Runs on the GUI thread, then waits for the callbacks it queued. */
    private static <T> T onGuiThread(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        flushGui();
        return task.get();
    }

    private static void flushGui() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
        });
    }

    private void stopServer() throws Exception {
        server.shutdownNow().awaitTermination(5, TimeUnit.SECONDS);
    }
}
