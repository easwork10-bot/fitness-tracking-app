package view.mainPanel;

import controller.Controller;
import java.awt.Color;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import model.Activity;

public class UserView extends JPanel {
    private final Controller controller;
    private JLabel userName = new JLabel("Användare");
    private JPanel activities = new JPanel();
    private JList<Activity> activityList = new JList<Activity>();
    private JPanel buttons = new JPanel();
    private JButton addActivity = new JButton("Lägg till aktivitet");
    private JButton changeActivity = new JButton("Ändra namn på aktivitet");
    private JLabel name = new JLabel();
    private JLabel age = new JLabel();
    private JLabel weight = new JLabel();
    private JLabel maxPuls = new JLabel();
    private JScrollPane scrollPane = new JScrollPane(activityList);

    private final DataView dataView;
    private final GraphView graphView;
    private final MapView mapView;

    public UserView(
            Controller controller, DataView dataView, GraphView graphView, MapView mapView) {
        this.controller = controller;
        this.dataView = dataView;
        this.graphView = graphView;
        this.mapView = mapView;
        setLayout(new GridLayout(1, 2));
        setBackground(Color.LIGHT_GRAY);
        if (controller.getCurrentUser() != null) {
            activityList.setListData(new Vector<>(controller.getActivites()));
        }
        activityList.addListSelectionListener(e -> listChanged());

        activities.setLayout(new GridLayout(1, 2));
        activities.add(scrollPane);

        addActivity.addActionListener(
                e -> {
                    try {
                        chooseFile();
                    } catch (FileNotFoundException e1) {
                        JOptionPane.showMessageDialog(
                                new JOptionPane(),
                                "Ett oväntat fel inträffade, vänligen försök igen!");
                        e1.printStackTrace();
                    } catch (NullPointerException e2) {
                        JOptionPane.showMessageDialog(
                                new JOptionPane(),
                                "Ett oväntat fel inträffade, vänligen försök igen!");
                        e2.printStackTrace();
                    }
                });

        add(activities);
        buttons.setLayout(new GridLayout(7, 1));
        buttons.add(userName);
        name.setText("Namn: " + controller.getCurrentUser().getName());
        buttons.add(name);
        age.setText("Ålder: " + controller.getCurrentUser().getAge());
        buttons.add(age);
        weight.setText("Vikt: " + controller.getCurrentUser().getWeight());
        buttons.add(weight);
        maxPuls.setText("Maxpuls: " + controller.getCurrentUser().getMaxPulse());
        buttons.add(maxPuls);
        buttons.add(changeActivity);
        buttons.add(addActivity);
        activities.add(buttons);
    }

    public void chooseFile() throws FileNotFoundException, NullPointerException {
        JFileChooser chooser = new JFileChooser();
        chooser.showOpenDialog(null);
        File file = chooser.getSelectedFile();
        String filepath = file.getAbsolutePath();
        String fileName = JOptionPane.showInputDialog("Activityname: ");

        controller.setFile(filepath, fileName);
        updateList();
    }

    public void updateList() {
        activityList.setListData(new Vector<>(controller.getActivites()));
    }

    public void listChanged() {
        String activity = String.valueOf(activityList.getSelectedValue());
        controller.setCurrentActivity(activity);
        dataView.updateView();
        graphView.updatePlot();
        mapView.updateMap();
    }
}
