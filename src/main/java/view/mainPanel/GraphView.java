package view.mainPanel;

import controller.Controller;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JPanel;
import model.TrackPoint;
import view.plot.PlotView;

public class GraphView extends JPanel {
    private final PlotView heartRatePlot;
    private final PlotView speedPlot;
    private final PlotView altitudePlot;

    public GraphView(Controller controller) {
        setLayout(new GridLayout(3, 1));
        heartRatePlot = new PlotView("Puls", controller, TrackPoint::getHeartRate);
        speedPlot = new PlotView("Hastighet", controller, TrackPoint::getSpeed);
        altitudePlot = new PlotView("Altitude", controller, TrackPoint::getAltitude);
        add(heartRatePlot);
        add(speedPlot);
        add(altitudePlot);
        setBackground(Color.WHITE);
    }

    public void updatePlot() {
        heartRatePlot.repaint();
        speedPlot.repaint();
        altitudePlot.repaint();
    }
}
