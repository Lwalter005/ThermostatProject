package org.fooddoodsinc.thermostatproject;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Set;

public class ThermostatApplication extends Application {
    private volatile Process recognitionProcess;
    private volatile boolean closing;

    @Override
    public void start(Stage stage) throws IOException {
        // Load the UI xml file
        FXMLLoader loader = new FXMLLoader(
                ThermostatApplication.class.getResource("thermostat-view.fxml"));
        Parent view = loader.load();
        // Load the controller class
        ThermostatController controller = loader.getController();

        stage.setScene(new Scene(view));
        applyStatus("STARTING", stage, view, controller);
        stage.show();
// Creates the thread the python will run on
        Thread recognitionThread = new Thread(() -> {
            try {
                Path root = Path.of(System.getProperty("user.dir")).toAbsolutePath();
                boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
                Path python = root.resolve(windows ? ".venv/Scripts/python.exe" : ".venv/bin/python");
                Process process = new ProcessBuilder(
                        python.toString(), "-u", root.resolve("face_recognition.py").toString())
                        .directory(root.toFile())
                        .redirectError(ProcessBuilder.Redirect.INHERIT)
                        .start();
                recognitionProcess = process;
                if (closing) {
                    process.destroyForcibly();
                    return;
                }
// Creates the statuses for locking the thermostat
                Set<String> statuses = Set.of("STARTING", "WHITELISTED", "UNKNOWN",
                        "BLACKLISTED", "NO_FACE", "ERROR", "STOPPED");
                try (BufferedReader output = new BufferedReader(new InputStreamReader(
                        process.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = output.readLine()) != null) {
                        String status = line.trim();
                        if (statuses.contains(status)) {
                            Platform.runLater(() -> applyStatus(status, stage, view, controller));
                        } else {
                            System.err.println("DeepFace: " + line);
                        }
                    }
                }
            } catch (IOException error) {
                System.err.println("Could not run face recognition: " + error.getMessage());
                System.err.println("Check the project working directory and run the Python setup in SETUP.md.");
            } finally {
                if (!closing) {
                    Platform.runLater(() -> applyStatus("STOPPED", stage, view, controller));
                }
            }
        }, "face-recognition-reader");
        recognitionThread.setDaemon(true);
        recognitionThread.start();
    }
// Applies the status to the thermostat
    private void applyStatus(String status, Stage stage, Parent view, ThermostatController controller) {
        if (closing) return;
        boolean locked = !status.equals("WHITELISTED") && !status.equals("UNKNOWN");
        controller.setAccessLocked(locked);
        view.setDisable(locked);
        stage.setTitle("Thermostat - " + (locked ? "Locked: " : "Unlocked: ")
                + status.replace('_', ' '));
    }
// kills the  recognition process
    @Override
    public void stop() {
        closing = true;
        Process process = recognitionProcess;
        if (process != null) process.destroyForcibly();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
