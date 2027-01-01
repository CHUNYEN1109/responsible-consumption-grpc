package dissys.ca1dis;

import io.grpc.Status;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/**
 * gRPC calls back on its own threads, but Swing may only be touched on the GUI
 * thread. Wrap every callback given to RCPgameClient with these.
 */
final class GuiCallbacks {

    private GuiCallbacks() {
    }

    static <T> Consumer<T> onGui(Consumer<T> action) {
        return value -> SwingUtilities.invokeLater(() -> action.accept(value));
    }

    static Runnable onGuiRun(Runnable action) {
        return () -> SwingUtilities.invokeLater(action);
    }

    static String errorText(Throwable error) {
        Status.Code code = Status.fromThrowable(error).getCode();
        if (code == Status.Code.UNAVAILABLE) {
            return "Couldn't reach the server. Check that it is running.";
        }
        return "Something went wrong (" + code + "). Please try again.";
    }
}
