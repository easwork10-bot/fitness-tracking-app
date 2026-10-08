import controller.Controller;
import model.User;
import view.MainFrame;
import view.LogginPanel;
import view.mainPanel.MainPanel;
import java.awt.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.*;

/** Native startup/panel/import smoke check; all saved data is temporary and synthetic. */
public class GuiSmokeProbe {
    private static <T> T find(Container root, Class<T> type) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) return type.cast(child);
            if (child instanceof Container) { T nested = find((Container) child, type); if (nested != null) return nested; }
        }
        return null;
    }
    public static void main(String[] args) throws Exception {
        Path storage = Files.createTempDirectory("fitness-synthetic-gui-");
        Path fixture = Paths.get(args[0]).toAbsolutePath();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> { failure.compareAndSet(null, e); e.printStackTrace(); });
        Executors.newSingleThreadScheduledExecutor().schedule(() -> { System.err.println("FAIL: probe timeout"); System.exit(2); }, 20, TimeUnit.SECONDS);
        SwingUtilities.invokeAndWait(() -> {
            try {
                Controller c = new Controller(storage);
                MainFrame frame = new MainFrame(c);
                LogginPanel login = find(frame, LogginPanel.class);
                if (login == null) throw new AssertionError("Login panel missing");
                login.setUser(); frame.validate();
                MainPanel panel = find(frame, MainPanel.class);
                if (panel == null || panel.getComponentCount() != 4) throw new AssertionError("Expected four initialized main panels");
                System.out.println("Window visible: " + frame.isShowing() + "; main panels: " + panel.getComponentCount());
                Timer importData = new Timer(400, event -> {
                    try {
                        // Same controller entry point used by JFileChooser; the chooser dialogs are not automated.
                        c.setFile(fixture.toString(), "Synthetic GUI run");
                        panel.updateList();
                        JList<?> list = find(panel, JList.class);
                        if (list == null || list.getModel().getSize() != 1) throw new AssertionError("Imported activity missing from list");
                        list.setSelectedIndex(0); frame.validate(); frame.repaint();
                        c.save();
                        Controller reloaded = new Controller(storage);
                        reloaded.setCurrentUser(new User(c.getCurrentUser().getName(), 0, 0, 0)); reloaded.loadFile();
                        if (reloaded.getActivites().size() != 1 || c.getActivity().size() != 3) throw new AssertionError("Synthetic import/persistence failed");
                        Timer finish = new Timer(500, done -> {
                            System.out.println("Selected points: " + c.getActivity().size() + "; reload activities: " + reloaded.getActivites().size());
                            frame.dispose();
                            try {
                                Files.delete(storage.resolve("Test_" + c.getCurrentUser().getName() + ".txt")); Files.delete(storage);
                            } catch (Exception error) { failure.compareAndSet(null, error); error.printStackTrace(); }
                            System.out.println(failure.get() == null ? "PASS: startup, panels, synthetic controller import, selection, save/reload" : "FAIL: startup or paint exception");
                            System.exit(failure.get() == null ? 0 : 1);
                        });
                        finish.setRepeats(false); finish.start();
                    } catch (Throwable error) { error.printStackTrace(); System.exit(2); }
                });
                importData.setRepeats(false); importData.start();
            } catch (Exception error) { throw new RuntimeException(error); }
        });
    }
}
