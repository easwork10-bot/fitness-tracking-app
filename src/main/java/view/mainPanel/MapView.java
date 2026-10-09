package view.mainPanel;

import controller.Controller;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.JPanel;
import view.plot.MapPlotView;

public class MapView extends JPanel {
    private final MapPlotView mapPlotView;

    public MapView(Controller controller) {
        setLayout(new GridLayout(1, 1));
        mapPlotView = new MapPlotView(controller);
        setBackground(Color.ORANGE);
        add(mapPlotView);
    }

    public void updateMap() {
        mapPlotView.repaint();
    }
}
