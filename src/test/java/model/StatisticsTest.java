package model;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import support.SyntheticData;
class StatisticsTest {
    @Test void distanceIsLastMinusFirstReading() throws Exception { assertEquals(300, new Statistics(SyntheticData.points()).totalDistance()); }
    @Test void pulseMinimumMaximumAndMean() throws Exception {
        Statistics s = new Statistics(SyntheticData.points());
        assertEquals(100, s.minPulse()); assertEquals(140, s.maxPulse()); assertEquals(120, s.averagePulse());
    }
    @Test void speedMinimumMaximumAndMean() throws Exception {
        Statistics s = new Statistics(SyntheticData.points());
        assertEquals(2, s.minSpeed()); assertEquals(4, s.maxSpeed()); assertEquals(3, s.averageSpeed());
    }
    @Test void cadenceMinimumMaximumAndMean() throws Exception {
        Statistics s = new Statistics(SyntheticData.points());
        assertEquals(60, s.minCadence()); assertEquals(80, s.maxCadence()); assertEquals(70, s.averageCadence());
    }
    @Test void coordinateAndAltitudeArraysPreservePointOrder() throws Exception {
        Statistics s = new Statistics(SyntheticData.points());
        assertArrayEquals(new double[]{17.1,17.2,17.3}, s.longitude());
        assertArrayEquals(new double[]{60.1,60.2,60.3}, s.latitude());
        assertArrayEquals(new double[]{10,30,20}, s.altitude());
    }
    @Test void startAndEndTimeComeFromEndpoints() throws Exception {
        Statistics s = new Statistics(SyntheticData.points());
        assertEquals("10:00:00", s.startTime()); assertEquals("10:02:00", s.endTime());
    }
    @Test void onePointHasZeroDistanceAndSameEndpoints() throws Exception {
        Statistics s = new Statistics(Collections.singletonList(SyntheticData.points().get(0)));
        assertEquals(0, s.totalDistance()); assertEquals(s.startTime(), s.endTime()); assertEquals(100, s.averagePulse());
    }
    @Test void emptyInputCharacterizesExistingUnsupportedStatistics() {
        Statistics s = new Statistics(Collections.emptyList());
        assertTrue(Double.isNaN(s.averagePulse())); assertTrue(Double.isNaN(s.averageSpeed())); assertTrue(Double.isNaN(s.averageCadence()));
        assertThrows(IndexOutOfBoundsException.class, s::totalDistance);
        assertThrows(IndexOutOfBoundsException.class, s::startTime);
        assertArrayEquals(new double[0], s.latitude());
    }
    @Test void calculationsDoNotAccumulateAcrossCalls() throws Exception {
        Statistics s = new Statistics(SyntheticData.points());
        assertEquals(120, s.averagePulse()); assertEquals(3, s.averageSpeed()); assertEquals(120, s.averagePulse());
    }
}
