package com.queriosity.application.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import com.queriosity.application.model.*;
import javafx.scene.layout.HBox;

import java.sql.Connection;

public class SignUpPageController {

    @FXML
    HBox logSignContainer;

    private Connection connection;

    /**
     * Goes back to Login page
     * @param event
     */
    @FXML
    public void goToLogin(ActionEvent event) {

    }

    /**
     * When button is clicked, insert new volunteer to the DB and move screen to homepage
     * @param event
     */
    @FXML
    public void createAccount(ActionEvent event) {
        //sql statement


    }

    @FXML
    public void initialize() {

    }

    public void setConnection(Connection connection) {
        this.connection = connection;
    }
}
