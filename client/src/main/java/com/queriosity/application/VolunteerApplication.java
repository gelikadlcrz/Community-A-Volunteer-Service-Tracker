package com.queriosity.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class VolunteerApplication extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    public void displayMenu() {}

    public void displayAllVolunteerGroups() {}

    public void displayAllJoinedGroups() {}

    public void joinVolunteerGroup() {}

    public void displayServicesOfAVolunteerGroup(String groupName) {}

    public void joinServiceOfVolunteerGroup() {}

    public void createNewVolunteerGroup() {}

    public void leaveGroup() {}

    public void editPersonalInformation() {}

    @Override
    public void start(Stage stage) throws Exception {
        try {
            stage = new Stage();
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com.queriosity/DataBaseConnection.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            stage.setTitle("Server Connection");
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

