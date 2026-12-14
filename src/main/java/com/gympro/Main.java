package com.gympro;

import com.gympro.repository.FileGymRepository;
import com.gympro.service.GymService;
import com.gympro.ui.GymManagementFrame;

import javax.swing.*;
import java.nio.file.Path;

// This starts the GymPro application, and it then
// connects the data storage, gym service and user interface.
public class Main {
    public static void main(String[] args) {

        // this runs the application on the Swing Event Dispatch thread.
        SwingUtilities.invokeLater(() -> {
            try {
                // this now loads the gym data and initializes the gym service
                GymService service = new GymService(new FileGymRepository(Path.of("data", "gympro.properties")));
                new GymManagementFrame(service).setVisible(true);
            } catch (Exception e) {
                // shows an error if need be
                JOptionPane.showMessageDialog(null, e.getMessage(), "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
