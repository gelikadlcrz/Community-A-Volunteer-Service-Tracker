package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

public class LoginPageController {

    @FXML public TextField fNameTextField;
    @FXML public TextField lNameTextField;
    @FXML public PasswordField pwTextField;
    @FXML public HBox logSignContainer;

    /**
     * Goes to sign-up page
     * @param event
     */
    @FXML
    public void goToSignup(MouseEvent event) {

    }

    /**
     * before going to the homepage, validate if user is in the db. If user is not in the db or password is wrong
     * pass an alert or throw an exception
     * @param event
     */
    @FXML
    public void goToHomepage(MouseEvent event) {

    }

    @FXML
    public void initialize() {

        logSignContainer.setStyle("-fx-border-radius: 18 18 18 18;");
    }

}
