package com.queriosity.application.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import com.queriosity.application.model.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

public class SignUpPageController {

    @FXML
    HBox logSignContainer;

    /**
     * Goes back to Login page
     * @param event
     */
    @FXML
    public void goToLogin(MouseEvent event) {

    }

    /**
     * When button is clicked, insert new volunteer to the DB and move screen to homepage
     * @param event
     */
    @FXML
    public void createAccount(MouseEvent event) {



        //sql statement


    }

    @FXML
    public void initialize() {

    }

}
