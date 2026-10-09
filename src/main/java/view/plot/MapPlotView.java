package view.plot;

import controller.Controller;
import java.awt.Color;
import java.awt.Graphics;
import java.util.List;
import javax.swing.JPanel;
import model.TrackPoint;

public class MapPlotView extends JPanel {
    private final Controller controller;
    private double minLat;
    private double minLong;
    private double maxLat;
    private double maxLong;
    private List<TrackPoint> trackPoints;

    public MapPlotView(Controller controller) {
        this.controller = controller;
    }

    public void setTrackPoints() {
        if (controller.getCurrentActivity() != null) {
            this.trackPoints = controller.getActivity();
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (controller.getCurrentActivity() != null) {
            setTrackPoints();
            findMaxMinLongLat();
            int[] xArray = new int[trackPoints.size()];
            int[] yArray = new int[trackPoints.size()];
            int i = 0;
            for (TrackPoint tp : trackPoints) {
                xArray[i] = getXPixValue(tp);
                yArray[i] = getYPixValue(tp);
                i++;
            }
            g.setColor(Color.ORANGE);
            g.drawPolyline(xArray, yArray, xArray.length);
        }
    }

    private void findMaxMinLongLat() {
        minLat = trackPoints.get(0).getLatitude();
        minLong = trackPoints.get(0).getLongitude();
        maxLat = trackPoints.get(trackPoints.size() - 1).getLatitude();
        maxLong = trackPoints.get(trackPoints.size() - 1).getLongitude();

        for (TrackPoint tp : trackPoints) {
            double lon = tp.getLongitude();
            double lat = tp.getLatitude();
            if (lon > maxLong) {
                maxLong = lon;
            } else if (lon < minLong) {
                minLong = lon;
            }
            if (lat > maxLat) {
                maxLat = lat;
            } else if (lat < minLat) {
                minLat = lat;
            }
        }
    }
    // Scale geographic coordinates into the existing panel coordinate system.
    private int getXPixValue(TrackPoint tp) {
        return (int) (((tp.getLongitude() - minLong) / (maxLong - minLong)) * getWidth());
    }

    private int getYPixValue(TrackPoint tp) {
        return (int) (((tp.getLatitude() - minLat) / (maxLat - minLat)) * getHeight());
    }
}
