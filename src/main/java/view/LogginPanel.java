package view;

import controller.Controller;
import java.awt.Color;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class LogginPanel extends JPanel {
    private JLabel label, header;
    private JComboBox<String> username;
    private JButton button;
    private MainFrame mainFrame;
    private String[] konton = {"Alex", "Robin", "Sam"};
    private final Controller controller;

    public LogginPanel(MainFrame mainFrame, Controller controller) {
        this.mainFrame = mainFrame;
        this.controller = controller;
        setLayout(null);
        header = new JLabel("<html><h1><strong><i>Gizmo2020</i></strong></h1><hr></html>");
        header.setBounds(550, 100, 200, 30);
        add(header);
        label = new JLabel("Demo profile (synthetic values):");
        label.setBounds(550, 250, 230, 20);
        add(label);
        username = new JComboBox<>(konton);
        username.setBounds(550, 300, 193, 28);
        username.setSelectedIndex(0);
        add(username);
        button = new JButton("Login");
        button.setBounds(550, 350, 90, 25);
        button.setForeground(Color.WHITE);
        button.setBackground(Color.BLACK);
        button.addActionListener(e -> setUser());
        add(button);
    }

    public void setUser() {
        this.setVisible(false);
        String user = (String) this.username.getSelectedItem();
        if ("Alex".equals(user)) {
            controller.setCurrentUser(user, 27, 65, 178);
        } else if ("Robin".equals(user)) {
            controller.setCurrentUser(user, 27, 86, 200);
        } else {
            controller.setCurrentUser(user, 21, 78, 180);
        }
        mainFrame.createMainPanel();
    }
}
