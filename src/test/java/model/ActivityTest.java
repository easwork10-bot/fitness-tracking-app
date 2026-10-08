package model;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import controller.Controller;
import org.junit.jupiter.api.Test;
import support.SyntheticData;
class ActivityTest {
    private User user() throws Exception { return new User("Synthetic", 30, 70, 180); }
    @Test void constructionRegistersWithOriginalHashMapKey() throws Exception {
        User u = user(); Activity a = new Activity(SyntheticData.points(), "Run", u);
        assertTrue(u.getMap() instanceof HashMap);
        assertSame(a, u.getMap().get("Run 2026-01-01")); assertEquals("Run", a.getName());
        assertEquals("2026-01-01", a.getDate()); assertEquals("Synthetic", a.getUserName());
        assertEquals(3, a.getActivity().size()); assertEquals("Run 2026-01-01", a.toString());
    }
    @Test void multipleNamesCoexistAndBareNameIsNotTheKey() throws Exception {
        User u = user(); Activity run = new Activity(SyntheticData.points(), "Run", u), ride = new Activity(SyntheticData.points(), "Ride", u);
        assertEquals(2, u.getActivities().size()); assertTrue(u.getActivities().contains(run)); assertTrue(u.getActivities().contains(ride));
        assertNull(u.getMap().get("Run"));
    }
    @Test void sameNameAndDateReplacesOriginalActivity() throws Exception {
        User u = user(); new Activity(SyntheticData.points(), "Run", u);
        Activity replacement = new Activity(Collections.singletonList(SyntheticData.points().get(0)), "Run", u);
        assertEquals(1, u.getActivities().size()); assertSame(replacement, u.getMap().get("Run 2026-01-01"));
    }
    @Test void sameNameDifferentDatesCoexist() throws Exception {
        User u = user(); new Activity(SyntheticData.points(), "Run", u);
        TrackPoint later = new TrackPoint(SyntheticData.rows().get(0).replace("2026-01-01", "2026-01-02"));
        new Activity(Collections.singletonList(later), "Run", u);
        assertEquals(2, u.getMap().size()); assertTrue(u.getMap().containsKey("Run 2026-01-02"));
    }
    @Test void controllerSelectsFullDisplayedKey() throws Exception {
        Controller c = new Controller(); c.setCurrentUser(user()); c.createTrackPoint(SyntheticData.rows(), "Run");
        c.setCurrentActivity("Run 2026-01-01"); assertNotNull(c.getCurrentActivity()); assertEquals(3, c.getTrackPointList().size());
        c.setCurrentActivity("missing"); assertNull(c.getCurrentActivity()); assertEquals("00:00:00", c.getStartTime());
    }
    @Test void emptyActivityFailsBeforeRegistration() throws Exception {
        User u = user(); assertThrows(IndexOutOfBoundsException.class, () -> new Activity(Collections.emptyList(), "empty", u));
        assertTrue(u.getActivities().isEmpty());
    }
    @Test void activityCopiesInputListButKeepsPointObjects() throws Exception {
        List<TrackPoint> input = SyntheticData.points(); TrackPoint first = input.get(0);
        Activity a = new Activity(input, "Run", user()); input.clear();
        assertEquals(3, a.getActivity().size()); assertSame(first, a.getActivity().get(0));
    }
}
