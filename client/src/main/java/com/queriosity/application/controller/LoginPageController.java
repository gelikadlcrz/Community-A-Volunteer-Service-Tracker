package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.event.Event;

import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;

import java.io.IOException;

public class LoginPageController {

    @FXML public TextField cnumTextField;
    @FXML public PasswordField pwTextField;
    @FXML public HBox logSignContainer;

    private VolunteerDAOImpl volDAO;

    /**
     * Goes to sign-up page
     * @param event event of the input
     */
    @FXML
    public void goToSignup(MouseEvent event) {

        switchScene("signup-page", event);
    }

    /**
     * before going to the homepage, validate if user is in the db. If user is not in the db or password is wrong,
     * pass an alert or throw an exception
     * @param event event of the input
     */
    @FXML
    public void goToHomepage(MouseEvent event) {

        /* Validation goes here */


        /*----------------------*/

        switchScene("homepage", event);
    }

    @FXML
    public void initialize() {

        //logSignContainer.setStyle("-fx-border-radius: 0 0 0 0;");
    }

    /**
     * Takes the filename of the FXML and the event. The event is used to take the window of the input
     * @param fxmlFileName filename of the FXML
     * @param event event of the input
     */
    private void switchScene(String fxmlFileName, Event event) {

        try {

            Parent root = FXMLLoader.load(getClass().getResource("/com/queriosity/" + fxmlFileName + ".fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {

            System.err.println("Could not find " + fxmlFileName + ".fxml");
            throw new RuntimeException(e);
        }
    }


}
