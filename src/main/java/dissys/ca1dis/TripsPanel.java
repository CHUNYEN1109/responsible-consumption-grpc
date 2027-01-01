package dissys.ca1dis;

import static dissys.ca1dis.GuiCallbacks.onGui;
import static dissys.ca1dis.GuiCallbacks.onGuiRun;

import generated.grpc.sustainableActivityService.ActivityReply;
import generated.grpc.sustainableActivityService.ActivityRequest;
import generated.grpc.sustainableActivityService.ActivityType;
import io.grpc.stub.StreamObserver;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import userAndServer.RCPgameClient;

/**
 * Logs trips and shows the day's totals. One client stream stays open from the
 * first trip until Finish day.
 */
class TripsPanel extends JPanel {

    private final RCPgameClient client;
    private final Map<ActivityType, Integer> trips = new EnumMap<>(ActivityType.class);
    private StreamObserver<ActivityRequest> stream; // null when no day is in progress

    final JButton walk = Theme.button("Walk");
    final JButton metro = Theme.button("Metro");
    final JButton bus = Theme.button("Bus");
    final JButton finishDay = Theme.primaryButton("Finish day");
    final JLabel message = Theme.message("No trips logged yet.");
    final JLabel date = Theme.value();
    final JLabel totalCredit = Theme.value();
    final JLabel totalCarbon = Theme.value();

    TripsPanel(RCPgameClient client) {
        this.client = client;

        walk.addActionListener(e -> logTrip(ActivityType.WALK));
        metro.addActionListener(e -> logTrip(ActivityType.METRO));
        bus.addActionListener(e -> logTrip(ActivityType.BUS));
        finishDay.addActionListener(e -> finishDay());
        finishDay.setEnabled(false);

        Theme.card(this,
                Theme.heading("Today's trips"),
                Theme.row(Theme.buttons(walk, metro, bus), finishDay),
                message,
                Theme.columns(
                        Theme.captioned("Date", date),
                        Theme.captioned("Total credit", totalCredit),
                        Theme.captioned("Total carbon", totalCarbon)));
    }

    private void logTrip(ActivityType type) {
        if (stream == null) {
            startDay();
        }
        stream.onNext(ActivityRequest.newBuilder().setActivityType(type).build());
        trips.merge(type, 1, Integer::sum);
        Theme.showMessage(message, describeTrips());
    }

    private void startDay() {
        trips.clear();
        date.setText(Theme.NO_VALUE);
        totalCredit.setText(Theme.NO_VALUE);
        totalCarbon.setText(Theme.NO_VALUE);
        finishDay.setEnabled(true);
        stream = client.activityTrack(
                onGui(this::showTotals),
                onGui(this::showFailure),
                onGuiRun(this::allowNewDay));
    }

    private void finishDay() {
        // No new stream can start until this one has ended, so its late
        // callbacks can never affect the next day.
        setTripButtonsEnabled(false);
        finishDay.setEnabled(false);
        stream.onCompleted();
    }

    private void showTotals(ActivityReply reply) {
        date.setText(reply.getDay());
        totalCredit.setText(String.valueOf(reply.getPersonalCredit().getTotalCredit()));
        // one decimal; rounding also hides floating point noise from the sum
        totalCarbon.setText(String.valueOf(Math.round(reply.getSummary().getCarbon() * 10) / 10.0));
    }

    private void showFailure(Throwable error) {
        Theme.showError(message, GuiCallbacks.errorText(error));
        allowNewDay();
    }

    private void allowNewDay() {
        stream = null;
        finishDay.setEnabled(false);
        setTripButtonsEnabled(true);
    }

    private void setTripButtonsEnabled(boolean enabled) {
        walk.setEnabled(enabled);
        metro.setEnabled(enabled);
        bus.setEnabled(enabled);
    }

    /** For example "Walk x2, Metro x1". */
    private String describeTrips() {
        return trips.entrySet().stream()
                .map(trip -> nameOf(trip.getKey()) + " x" + trip.getValue())
                .collect(Collectors.joining(", "));
    }

    private static String nameOf(ActivityType type) {
        switch (type) {
            case WALK:
                return "Walk";
            case METRO:
                return "Metro";
            case BUS:
                return "Bus";
            default:
                return type.name();
        }
    }
}
