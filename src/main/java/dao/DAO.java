package dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import controller.Controller;
import model.User;

public class DAO {
    private final Controller controller;
    private final Path dataDirectory;

    public DAO(Controller controller) throws FileNotFoundException {
        this(controller, Paths.get(System.getProperty("fitness.data.dir", "data")));
    }

    public DAO(Controller controller, Path dataDirectory) throws FileNotFoundException {
        this.controller = controller;
        this.dataDirectory = dataDirectory;
    }

    private File userFile() {
        // Keep the original filename and serialized User object graph for compatibility.
        return dataDirectory.resolve("Test_" + controller.getCurrentUser().getName() + ".txt").toFile();
    }

    public void saveFile() {
        try {
            Files.createDirectories(dataDirectory);
            try (FileOutputStream fileOut = new FileOutputStream(userFile());
                 ObjectOutputStream objOut = new ObjectOutputStream(fileOut)) {
                objOut.writeObject(controller.getCurrentUser());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFile() {
        if (controller.getCurrentUser() != null) {
            File file = userFile();
            // First login has no saved profile yet; retain the in-memory user.
            if (Files.notExists(file.toPath())) {
                return;
            }
            try (FileInputStream fileIn = new FileInputStream(file);
                 ObjectInputStream objIn = new ObjectInputStream(fileIn)) {
                User currUser = (User) objIn.readObject();
                controller.setCurrentUser(currUser);
            } catch (IOException | ClassNotFoundException | NullPointerException e) {
                e.printStackTrace();
            }
        }
    }

    public void scanText(String file, String name) throws FileNotFoundException {
        File activityFile = new File(file);
        try (Scanner scanner = new Scanner(activityFile, StandardCharsets.UTF_8.name())) {
            scanner.nextLine(); // Original CSV format has a header row.
            List<String> linesList = new ArrayList<String>();
            while (scanner.hasNext()) {
                linesList.add(scanner.nextLine());
            }
            controller.createTrackPoint(linesList, name);
        }
    }
}
