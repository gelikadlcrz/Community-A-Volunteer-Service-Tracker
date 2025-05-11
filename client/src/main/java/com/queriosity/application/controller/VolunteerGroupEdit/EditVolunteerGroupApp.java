package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class EditVolunteerGroupApp extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {

        //testing
        String URL = "jdbc:mysql://localhost:3306/queriosity";
        String USER = "root";
        String PASSWORD = "root";

        Connection connection;
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        VolunteerGroupDAOImpl volunteerGrp = new VolunteerGroupDAOImpl(connection);

        VolunteerGroup volgrp = volunteerGrp.getVolunteerGroupById("g1");

        try {
            stage = new Stage(); // change FXML url to anything to test
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/queriosity/homepage.fxml"));
            Scene scene = new Scene(fxmlLoader.load());
            HomepageController homepageController = fxmlLoader.getController();
            HBox hBoxMainRight = homepageController.gethBoxMainRight();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup.fxml"));

            Parent content = null;
            try {
                content = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }


            EditVolunteerGroupController editVolGrp = loader.getController();
            editVolGrp.setVolunteerGroup(volgrp);
            editVolGrp.setHomepageController(homepageController);
            hBoxMainRight.getChildren().clear();
            hBoxMainRight.getChildren().add(content);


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
