package com.queriosity.application.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class VolGrpServiceTileController {
    @FXML Label serviceName;
    @FXML Label serviceStatus;
    @FXML Label serviceLocation;
    @FXML Label serviceStartDate;
    @FXML Button joinServiceButton;
    @FXML Button viewRecipientsButton;
    @FXML Button viewParticipantsButton;

    public void handleJoin(ActionEvent event){
    }

    @FXML
    public void toRecipientsView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(""));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Create Group");
        stage.show();
    }

    @FXML
    public void toParticipantsView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(""));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Create Group");
        stage.show();
    }

}
