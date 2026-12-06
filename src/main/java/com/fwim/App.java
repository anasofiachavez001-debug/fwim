package com.fwim;

import com.fwim.controller.DashboardController;
import com.fwim.database.DatabaseManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        DatabaseManager.initializeDatabase();

        DashboardController controller = new DashboardController();
        Scene scene = new Scene(controller.getView(), 1100, 650);

        URL cssUrl = getClass().getResource("/com/fwim/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            System.err.println("Warning: style.css not found in resources.");
        }

        stage.setTitle("Food Waste Inventory Manager (FWIM)");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
