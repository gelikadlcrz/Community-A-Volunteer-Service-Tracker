package com.queriosity.application.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;

import java.sql.Connection;

public class VolGrpDetailsPageController {
    @FXML private ImageView groupCoverImg;
    @FXML private ImageView groupProfileImg;
    @FXML private TextField groupName;

    @FXML private Button leaveLeaderButton;
    @FXML private Button editButton;
    @FXML private Button joinButton;
    @FXML private Button leaveButton;
    private Connection connection;

    public void initialize(){

    }
    public void loadGroupDetails(){

    }

    @FXML
    public void toEditPage(ActionEvent event){

    }

    @FXML
    public void handleLeaveLeader(ActionEvent event){

    }

    @FXML
    public void handleJoin(ActionEvent event){

    }

    @FXML
    public void handleLeave(ActionEvent event){

    }

}
