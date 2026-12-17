package dashboard;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Entry point for the Sales Dashboard application.
 * Loads the UI layout and initializes the main window.
 */
public class DashboardApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the FXML layout and set up the scene
            Parent root = FXMLLoader.load(getClass().getResource("Dashboard.fxml"));
            Scene scene = new Scene(root, 900, 600);

            // Configure the stage
            primaryStage.setTitle("Sales Dashboard");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace(); // Log errors if FXML fails to load
        }
    }

    /**
     * Launches the application.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
