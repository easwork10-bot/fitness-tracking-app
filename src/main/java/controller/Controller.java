package controller;

import dao.DAO;
import java.io.FileNotFoundException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.ToDoubleFunction;
import model.Activity;
import model.Statistics;
import model.TrackPoint;
import model.User;

public class Controller {
    private final DAO dao;
    private List<TrackPoint> points;
    private Statistics stats;
    private User currentUser;
    private Activity currentActivity;

    public Controller() throws FileNotFoundException {
        dao = new DAO(this);
    }

    public Controller(Path dataDirectory) throws FileNotFoundException {
        dao = new DAO(this, dataDirectory);
    }

    public void save() {
        dao.saveFile();
    }

    public void loadFile() {
        dao.loadFile();
    }

    public List<TrackPoint> getTrackPointList() {
        return currentActivity.getActivity();
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        currentUser = user;
    }

    public void setCurrentUser(String name, int age, double weight, double maxPulse) {
        try {
            currentUser = new User(name, age, weight, maxPulse);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void setFile(String path, String name) throws FileNotFoundException {
        dao.scanText(path, name);
    }

    public void createTrackPoint(List<String> rows, String name) {
        points = new ArrayList<>();
        for (String row : rows) {
            points.add(new TrackPoint(row));
        }
        createActivity(points, name);
        createStatics(points);
    }

    // These public course APIs historically use the last imported points, not the argument.
    public void createStatics(List<TrackPoint> tp) {
        stats = new Statistics(points);
    }

    public void createActivity(List<TrackPoint> tp, String name) {
        new Activity(points, name, currentUser);
    }

    public void setCurrentActivity(String activityKey) {
        currentActivity = currentUser.getMap().get(activityKey);
    }

    public Activity getCurrentActivity() {
        return currentActivity;
    }

    public List<TrackPoint> getActivity() {
        return getTrackPointList();
    }

    public Collection<Activity> getActivites() {
        return currentUser.getActivities();
    }

    public String getStartTime() {
        if (currentActivity == null) {
            return "00:00:00";
        }
        return selectedStatistics().startTime();
    }

    public String getEndTime() {
        if (currentActivity == null) {
            return "00:00:00";
        }
        return selectedStatistics().endTime();
    }

    public String getTotalDistance() {
        return formatStatistic(Statistics::totalDistance);
    }

    public String getAveragePulse() {
        return formatStatistic(Statistics::averagePulse);
    }

    public String getMinPulse() {
        return formatStatistic(Statistics::minPulse);
    }

    public String getMaxPulse() {
        return formatStatistic(Statistics::maxPulse);
    }

    public String getAverageSpeed() {
        return formatStatistic(Statistics::averageSpeed);
    }

    public String getMinSpeed() {
        return formatStatistic(Statistics::minSpeed);
    }

    public String getMaxSpeed() {
        return formatStatistic(Statistics::maxSpeed);
    }

    public String getAverageCadence() {
        return formatStatistic(Statistics::averageCadence);
    }

    public String getMinCadence() {
        return formatStatistic(Statistics::minCadence);
    }

    public String getMaxCadence() {
        return formatStatistic(Statistics::maxCadence);
    }

    public void getElapsedTime() {
        if (currentActivity != null) {
            selectedStatistics().elapsedTime();
        }
    }

    private Statistics selectedStatistics() {
        stats = new Statistics(currentActivity.getActivity());
        return stats;
    }

    private String formatStatistic(ToDoubleFunction<Statistics> calculation) {
        if (currentActivity == null) {
            return "0.0";
        }
        return String.format("%,.2f", calculation.applyAsDouble(selectedStatistics()));
    }
}
