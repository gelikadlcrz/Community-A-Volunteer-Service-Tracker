package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HomepageController {
    @FXML private HBox hBoxMainRight;
    @FXML private Button btnActiveService;
    @FXML private Button btnMyHome;
    @FXML private Button btnVolGroups;
    @FXML private Button btnViewProfile;

    private List<Node> homeContent;
    @FXML public void initialize() throws IOException {

        homeContent = new ArrayList<>(hBoxMainRight.getChildren());
        btnActiveService.setOnAction(actionEvent -> {
            try {
                onbtnActiveServiceClick();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        btnMyHome.setOnAction(actionEvent -> {
            try {
                onbtnHomePageClick();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        btnVolGroups.setOnAction(actionEvent -> {
            try {
                onbtnVolGroupClick();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        btnViewProfile.setOnAction(actionEvent -> { // VIEW PROFILE
            try {
                onBtnViewProfile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public void onbtnActiveServiceClick() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/activeservices-page.fxml"));
        Parent content = loader.load();
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }

    public void onbtnHomePageClick() throws IOException {
        hBoxMainRight.getChildren().setAll(homeContent);
    }

    public void onbtnVolGroupClick() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/landingpage/VolunteerGroupLandingPage.fxml"));
        Parent content = loader.load();
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }
    public void onBtnViewProfile() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/userprofile-details.fxml")); // ADD PROFILE FXML HERE
        Parent content = loader.load();
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }


    public void toCreateGroupView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/CreateServiceType.fxml"));
        Parent root = loader.load();

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("Create Group");
        stage.show();
    }
}
