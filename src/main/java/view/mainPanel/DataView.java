package view.mainPanel;

import controller.Controller;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DataView extends JPanel {
    private static final Font VALUE_FONT = new Font("Sans-serif", Font.BOLD, 30);
    private final Controller controller;
    private final JLabel currentDistance;
    private final JLabel currentStartTime = new JLabel("17:27:41");
    private final JLabel currentEndTime = new JLabel("18:13:24");
    private final JLabel currentSpeed = new JLabel("6.03 min/sek");
    private final JLabel currentCadence = new JLabel("4 steg/sek");
    private final JLabel currentPulse = new JLabel("120 slag/min");
    private final JLabel minMaxSpeed = new JLabel();
    private final JLabel minMaxCadence = new JLabel();
    private final JLabel minMaxPulse = new JLabel();

    public DataView(Controller controller) {
        this.controller = controller;
        setBackground(Color.PINK);
        setLayout(new GridLayout(2, 3));
        currentDistance = new JLabel(controller.getTotalDistance());
        add(valuePanel("Distans", currentDistance));
        add(valuePanel("Starttid", currentStartTime));
        add(valuePanel("Sluttid", currentEndTime));
        minMaxSpeed.setText(range(controller.getMinSpeed(), controller.getMaxSpeed()));
        add(metricPanel("Medelhastighet", currentSpeed, minMaxSpeed));
        minMaxCadence.setText(range(controller.getMinCadence(), controller.getMaxCadence()));
        add(metricPanel("Medelkadens", currentCadence, minMaxCadence));
        minMaxPulse.setText(range(controller.getMinPulse(), controller.getMaxPulse()));
        add(metricPanel("Medelpuls", currentPulse, minMaxPulse));
    }

    public void updateView() {
        currentDistance.setText(controller.getTotalDistance());
        currentStartTime.setText(controller.getStartTime());
        currentEndTime.setText(controller.getEndTime());
        currentSpeed.setText(controller.getAverageSpeed() + " min/km");
        minMaxSpeed.setText(range(controller.getMinSpeed(), controller.getMaxSpeed()));
        currentCadence.setText(controller.getAverageCadence());
        minMaxCadence.setText(range(controller.getMinCadence(), controller.getMaxCadence()));
        currentPulse.setText(controller.getAveragePulse());
        minMaxPulse.setText(range(controller.getMinPulse(), controller.getMaxPulse()));
    }

    private JPanel valuePanel(String title, JLabel value) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        panel.add(new JLabel(title), constraints);
        constraints.gridy = 1;
        value.setFont(VALUE_FONT);
        panel.add(value, constraints);
        return panel;
    }

    private JPanel metricPanel(String title, JLabel value, JLabel range) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 2;
        constraints.gridy = 0;
        constraints.gridwidth = 2;
        panel.add(new JLabel(title), constraints);
        constraints.gridy = 2;
        value.setFont(VALUE_FONT);
        panel.add(value, constraints);
        constraints.gridy = 6;
        panel.add(range, constraints);
        return panel;
    }

    private String range(String minimum, String maximum) {
        return "Min: " + minimum + "    Max: " + maximum;
    }
}
