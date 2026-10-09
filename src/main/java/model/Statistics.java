package model;

import java.util.ArrayList;
import java.util.List;

public class Statistics {
    private final List<TrackPoint> trackPoints;

    public Statistics(List<TrackPoint> points) {
        trackPoints = new ArrayList<>(points);
    }

    public double[] longitude() {
        return values(TrackPoint::getLongitude);
    }

    public double[] latitude() {
        return values(TrackPoint::getLatitude);
    }

    public double[] altitude() {
        return values(TrackPoint::getAltitude);
    }

    public void elapsedTime() {
        int elapsed = trackPoints.get(trackPoints.size() - 1).getElapsedTime();
        int seconds = elapsed % 60;
        int totalMinutes = elapsed / 60;
        int minutes = totalMinutes % 60;
        int hours = totalMinutes / 60;
        System.out.println(elapsed + "s tid");
        System.out.println(hours + ":" + minutes + ":" + seconds);
    }

    public double totalDistance() {
        double startDistance = trackPoints.get(0).getDistance();
        double endDistance = trackPoints.get(trackPoints.size() - 1).getDistance();
        double distance = endDistance - startDistance;
        System.out.println(distance + " total distance");
        return distance;
    }

    public String startTime() {
        String start = trackPoints.get(0).getTime();
        System.out.println(start + " startTime");
        return start;
    }

    public String endTime() {
        String end = trackPoints.get(trackPoints.size() - 1).getTime();
        System.out.println(end + " endTime");
        return end;
    }

    public double averagePulse() {
        double value = average(TrackPoint::getHeartRate);
        System.out.println(value + " average pulse");
        return value;
    }

    public double minPulse() {
        double value = minimum(TrackPoint::getHeartRate);
        System.out.println(value + " lowest pulse");
        return value;
    }

    public double maxPulse() {
        double value = maximum(TrackPoint::getHeartRate);
        System.out.println(value + " highest pulse");
        return value;
    }

    public double averageSpeed() {
        double value = average(TrackPoint::getSpeed);
        System.out.println(value + " average speed");
        return value;
    }

    public double minSpeed() {
        double value = minimum(TrackPoint::getSpeed);
        System.out.println(value + " lowest speed");
        return value;
    }

    public double maxSpeed() {
        double value = maximum(TrackPoint::getSpeed);
        System.out.println(value + " highest speed");
        return value;
    }

    public double averageCadence() {
        double value = average(TrackPoint::getCadence);
        System.out.println(value + " average cadence");
        return value;
    }

    public double minCadence() {
        double value = minimum(TrackPoint::getCadence);
        System.out.println(value + " lowest cadence");
        return value;
    }

    public double maxCadence() {
        double value = maximum(TrackPoint::getCadence);
        System.out.println(value + " highest cadence");
        return value;
    }

    private double[] values(DataFetcher fetcher) {
        double[] values = new double[trackPoints.size()];
        for (int i = 0; i < trackPoints.size(); i++) {
            values[i] = fetcher.fetch(trackPoints.get(i));
        }
        return values;
    }

    private double average(DataFetcher fetcher) {
        double total = 0.0;
        for (TrackPoint point : trackPoints) {
            total += fetcher.fetch(point);
        }
        return total / trackPoints.size();
    }

    // Preserve the original empty-input sentinels and comparison behavior (including NaN).
    private double minimum(DataFetcher fetcher) {
        double minimum = Integer.MAX_VALUE;
        for (TrackPoint point : trackPoints) {
            double value = fetcher.fetch(point);
            if (value < minimum) {
                minimum = value;
            }
        }
        return minimum;
    }

    private double maximum(DataFetcher fetcher) {
        double maximum = 0.0;
        for (TrackPoint point : trackPoints) {
            double value = fetcher.fetch(point);
            if (value > maximum) {
                maximum = value;
            }
        }
        return maximum;
    }
}
