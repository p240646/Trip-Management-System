import gui.LoginFrame;
import services.AuthService;
import services.NotificationService;
import services.TripService;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Initialize services
        AuthService authService = new AuthService();
        NotificationService notificationService = new NotificationService();
        TripService tripService = new TripService(notificationService);

        // Launch GUI
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame(authService, tripService);
            loginFrame.setVisible(true);
        });
    }
}
