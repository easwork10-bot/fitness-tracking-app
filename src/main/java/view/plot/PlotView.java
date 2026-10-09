package view.plot;

import controller.Controller;
import java.awt.Color;
import java.awt.Graphics;
import java.util.Iterator;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import model.DataFetcher;
import model.TrackPoint;

public class PlotView extends JPanel {
    private final Controller controller;
    private List<TrackPoint> trackPoints;
    private int width;
    private int height;
    private final DataFetcher fetcher;
    private double totalElapsedTime;
    private double minDataValue;
    private double maxDataValue;
    private int[] xPixels;
    private int[] yPixels;

    public PlotView(String title, Controller controller, DataFetcher fetcher) {
        this.controller = controller;
        this.fetcher = fetcher;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder(title));
    }

    public void setTrackPoints() {
        if (controller.getCurrentActivity() != null) {
            this.trackPoints = controller.getTrackPointList();
        }
    }

    private void findLimitsInData() {
        if (trackPoints != null && trackPoints.size() > 1) {
            TrackPoint firstPoint = trackPoints.get(0);
            TrackPoint lastPoint = trackPoints.get(trackPoints.size() - 1);
            minDataValue = maxDataValue = fetcher.fetch(firstPoint);
            totalElapsedTime = lastPoint.getElapsedTime();
            for (TrackPoint tp : trackPoints) {
                double value = fetcher.fetch(tp);
                if (value > maxDataValue) {
                    maxDataValue = value;
                } else if (value < minDataValue) {
                    minDataValue = value;
                }
            }
        }
    }
    // Sample the next available measurement for each horizontal pixel, using elapsed seconds.
    private void createArrays() {
        if (trackPoints != null && trackPoints.size() > 0) {
            findLimitsInData();
            width = getWidth();
            height = getHeight();
            yPixels = new int[width];
            xPixels = new int[width];
            double timeStep = totalElapsedTime / width;
            double yVariation = maxDataValue - minDataValue;
            double yScale = height / yVariation;
            Iterator<TrackPoint> pointIterator = trackPoints.iterator();
            if (pointIterator.hasNext()) {
                TrackPoint tp = pointIterator.next();
                for (int x = 0; x < width; x++) {
                    double time = x * timeStep;
                    while (pointIterator.hasNext() && tp.getElapsedTime() < time) {
                        tp = pointIterator.next();
                    }
                    double value = fetcher.fetch(tp);
                    value = value - minDataValue;
                    yPixels[x] = height - (int) (0.5 + yScale * value);
                    xPixels[x] = x;
                }
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (controller.getCurrentActivity() == null) {
            return;
        }
        setTrackPoints();
        createArrays();
        g.setColor(Color.ORANGE);
        g.drawPolyline(xPixels, yPixels, width);
    }
}
