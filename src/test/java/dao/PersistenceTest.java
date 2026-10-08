package dao;
import static org.junit.jupiter.api.Assertions.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.stream.Stream;
import controller.Controller;
import model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import support.SyntheticData;
class PersistenceTest {
    @TempDir Path temp;
    private Controller controller(Path directory, String name) throws Exception {
        Controller c = new Controller(directory); c.setCurrentUser(new User(name, 30, 70, 180)); return c;
    }
    @Test void saveReloadPreservesProfileActivitiesAndAllPointFields() throws Exception {
        Path directory = temp.resolve("nested/storage");
        Controller source = controller(directory, "Synthetic"); source.setFile(SyntheticData.path().toString(), "Run"); source.save();
        Path saved = directory.resolve("Test_Synthetic.txt"); assertTrue(Files.isRegularFile(saved));
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(saved))) { assertTrue(input.readObject() instanceof User); }
        Controller restored = controller(directory, "Synthetic"); restored.loadFile();
        assertNotSame(source.getCurrentUser(), restored.getCurrentUser());
        assertEquals("Synthetic", restored.getCurrentUser().getName()); assertEquals(30, restored.getCurrentUser().getAge());
        assertEquals(70, restored.getCurrentUser().getWeight()); assertEquals(180, restored.getCurrentUser().getMaxPulse());
        assertEquals(1, restored.getActivites().size()); restored.setCurrentActivity("Run 2026-01-01");
        assertEquals("Run", restored.getCurrentActivity().getName()); assertEquals("Synthetic", restored.getCurrentActivity().getUserName());
        source.setCurrentActivity("Run 2026-01-01");
        for (int i = 0; i < 3; i++) {
            TrackPoint a = source.getActivity().get(i), b = restored.getActivity().get(i);
            assertEquals(a.getDate(), b.getDate()); assertEquals(a.getTime(), b.getTime()); assertEquals(a.getElapsedTime(), b.getElapsedTime());
            assertEquals(a.getLongitude(), b.getLongitude()); assertEquals(a.getLatitude(), b.getLatitude()); assertEquals(a.getAltitude(), b.getAltitude());
            assertEquals(a.getDistance(), b.getDistance()); assertEquals(a.getHeartRate(), b.getHeartRate()); assertEquals(a.getSpeed(), b.getSpeed()); assertEquals(a.getCadence(), b.getCadence());
        }
        assertEquals(300, new Statistics(restored.getActivity()).totalDistance());
        // The stream must be closed on Windows as well as Unix.
        Files.delete(saved); assertFalse(Files.exists(saved));
    }
    @Test void savingAgainOverwritesSameUserFile() throws Exception {
        Controller c = controller(temp, "Synthetic"); c.createTrackPoint(SyntheticData.rows(), "First"); c.save();
        c.createTrackPoint(SyntheticData.rows(), "Second"); c.save();
        Controller restored = controller(temp, "Synthetic"); restored.loadFile(); assertEquals(2, restored.getActivites().size());
        try (Stream<Path> entries = Files.list(temp)) { assertEquals(1, entries.count()); }
    }
    @Test void userFilesRemainSeparate() throws Exception {
        Controller first = controller(temp, "First"), second = controller(temp, "Second");
        first.createTrackPoint(SyntheticData.rows(), "Run"); first.save(); second.save();
        Controller restored = controller(temp, "Second"); restored.loadFile(); assertTrue(restored.getActivites().isEmpty());
        assertTrue(Files.exists(temp.resolve("Test_First.txt"))); assertTrue(Files.exists(temp.resolve("Test_Second.txt")));
    }
    @Test void firstLoginWithoutFileRetainsUserAndDoesNotCreateDirectories() throws Exception {
        Path missing = temp.resolve("absent"); Controller c = controller(missing, "New"); User original = c.getCurrentUser();
        c.loadFile(); assertSame(original, c.getCurrentUser()); assertFalse(Files.exists(missing));
    }
    @Test @ResourceLock("SYSTEM_PROPERTIES") void systemPropertyConfiguresDefaultConstructor() throws Exception {
        String previous = System.getProperty("fitness.data.dir");
        try {
            System.setProperty("fitness.data.dir", temp.resolve("configured").toString());
            Controller c = new Controller(); c.setCurrentUser(new User("Synthetic",30,70,180)); c.save();
            assertTrue(Files.exists(temp.resolve("configured/Test_Synthetic.txt")));
        } finally {
            if (previous == null) System.clearProperty("fitness.data.dir"); else System.setProperty("fitness.data.dir", previous);
        }
    }
    @Test @ResourceLock("SYSTEM_ERR") void corruptDataKeepsCurrentUserAndClosesFile() throws Exception {
        Path saved = temp.resolve("Test_Synthetic.txt"); Files.write(saved, "not a serialized object".getBytes(StandardCharsets.UTF_8));
        Controller c = controller(temp, "Synthetic"); User original = c.getCurrentUser();
        ByteArrayOutputStream errors = new ByteArrayOutputStream(); PrintStream old = System.err;
        try (PrintStream capture = new PrintStream(errors)) {
            System.setErr(capture); c.loadFile();
        } finally { System.setErr(old); }
        assertSame(original, c.getCurrentUser()); assertTrue(errors.toString().contains("StreamCorruptedException"));
        Files.delete(saved); assertFalse(Files.exists(saved));
    }
}
