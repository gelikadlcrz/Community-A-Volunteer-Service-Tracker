package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class EditVolunteerGroupApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            stage = new Stage(); // change FXML url to anything to test
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/homepage.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            HomepageController homepageController = fxmlLoader.getController();
            homepageController.switchView("/com/queriosity/volunteergrp/editVolunteerGroup.fxml");
            stage.setTitle("SQL Connection");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.show();
        } catch (IOException ioe) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Cannot display Server Connection Screen. Please try again later. Error: " + ioe.getMessage());
            alert.showAndWait();
            ioe.printStackTrace();
        }

    }
}
