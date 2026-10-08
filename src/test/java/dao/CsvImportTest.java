package dao;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.NoSuchElementException;
import controller.Controller;
import model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.SyntheticData;
class CsvImportTest {
    @TempDir Path temp;
    private Controller controller() throws Exception { Controller c = new Controller(); c.setCurrentUser(new User("Synthetic",30,70,180)); return c; }
    private Path csv(String content) throws Exception { Path p = temp.resolve("synthetic.csv"); Files.write(p, content.getBytes(StandardCharsets.UTF_8)); return p; }
    @Test void fullFixtureImportsMultipleRowsWithoutDialogs() throws Exception {
        Controller c = controller(); c.setFile(SyntheticData.path().toString(), "Synthetic run");
        c.setCurrentActivity("Synthetic run 2026-01-01");
        assertEquals(3, c.getActivity().size()); assertEquals(400, c.getActivity().get(2).getDistance());
    }
    @Test void emptyFileKeepsOriginalNoHeaderFailure() throws Exception {
        Controller c = controller(); Path p = csv(""); assertThrows(NoSuchElementException.class, () -> c.setFile(p.toString(), "Empty"));
    }
    @Test void headerOnlyKeepsOriginalEmptyActivityFailure() throws Exception {
        Controller c = controller(); Path p = csv("header\n"); assertThrows(IndexOutOfBoundsException.class, () -> c.setFile(p.toString(), "Empty"));
    }
    @Test void incompleteRowKeepsOriginalFailure() throws Exception {
        Controller c = controller(); Path p = csv("header\ndate;time;0\n"); assertThrows(ArrayIndexOutOfBoundsException.class, () -> c.setFile(p.toString(), "Bad"));
    }
    @Test void malformedNumericRowDoesNotRegisterActivity() throws Exception {
        Controller c = controller(); Path p = csv("header\ndate;time;bad;1;2;3;4;5;6;7\n");
        assertThrows(NumberFormatException.class, () -> c.setFile(p.toString(), "Bad")); assertTrue(c.getActivites().isEmpty());
    }
    @Test void utf8TextAndSelectedPathArePreserved() throws Exception {
        Controller c = controller();
        Path p = csv("header\nsynthetic-åäö;10:00:00;0;17;60;1;2;3;4;5\n");
        c.setFile(p.toString(), "Syntetisk löpning"); c.setCurrentActivity("Syntetisk löpning synthetic-åäö");
        assertNotNull(c.getCurrentActivity()); assertEquals("synthetic-åäö", c.getActivity().get(0).getDate());
    }
}
