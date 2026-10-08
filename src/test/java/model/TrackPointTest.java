package model;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import support.SyntheticData;
class TrackPointTest {
    @Test void mapsAllTenFieldsAndDecimalCommas() throws Exception {
        TrackPoint p = new TrackPoint(SyntheticData.rows().get(1));
        assertAll(() -> assertEquals("2026-01-01", p.getDate()), () -> assertEquals("10:01:00", p.getTime()),
            () -> assertEquals(60, p.getElapsedTime()), () -> assertEquals(17.2, p.getLongitude()),
            () -> assertEquals(60.2, p.getLatitude()), () -> assertEquals(30, p.getAltitude()),
            () -> assertEquals(220, p.getDistance()), () -> assertEquals(140, p.getHeartRate()),
            () -> assertEquals(4, p.getSpeed()), () -> assertEquals(80, p.getCadence()));
    }
    @Test void alsoAcceptsDecimalDots() throws Exception {
        TrackPoint p = new TrackPoint(SyntheticData.rows().get(0).replace(',', '.'));
        assertEquals(17.1, p.getLongitude()); assertEquals(60.1, p.getLatitude());
    }
    @Test void incompleteRowKeepsOriginalIndexFailure() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> new TrackPoint("2026-01-01;10:00:00;0;17;60"));
    }
    @Test void emptyRowKeepsOriginalIndexFailure() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> new TrackPoint(""));
    }
    @Test void malformedNumberKeepsOriginalNumberFailure() {
        assertThrows(NumberFormatException.class, () -> new TrackPoint("date;time;not-a-number;17;60;1;2;3;4;5"));
    }
    @Test void dateStringsAndExtraColumnsAreNotValidated() {
        TrackPoint p = new TrackPoint("synthetic-date;synthetic-time;0;17;60;1;2;3;4;5;ignored");
        assertEquals("synthetic-date", p.getDate()); assertEquals("synthetic-time", p.getTime()); assertEquals(5, p.getCadence());
    }
}
