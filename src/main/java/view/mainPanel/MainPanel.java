package view.mainPanel;

import controller.Controller;
import java.awt.GridLayout;
import javax.swing.JPanel;

public class MainPanel extends JPanel {
    private final UserView userView;
    private DataView dataView;
    private MapView mapView;
    private GraphView graphView;

    public MainPanel(Controller controller) {
        dataView = new DataView(controller);
        graphView = new GraphView(controller);
        mapView = new MapView(controller);
        userView = new UserView(controller, dataView, graphView, mapView);

        this.setLayout(new GridLayout(2, 2));
        add(userView);
        add(dataView);
        add(mapView);
        add(graphView);
    }

    public void updateList() {
        userView.updateList();
    }
}
