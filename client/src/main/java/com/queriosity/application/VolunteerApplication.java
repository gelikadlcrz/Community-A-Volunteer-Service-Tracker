package com.queriosity.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class VolunteerApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/signup-page.fxml"));
            Scene scene = new Scene(fxmlLoader.load());

            stage.setTitle("Queriosity Volunteer Application");
            stage.setResizable(false);
            stage.setScene(scene);

            stage.show();


        } catch (IOException ioe) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Server Connection Screen. Please try again later. Error: " + ioe.getMessage());
            alert.showAndWait();
        }

    }
}

