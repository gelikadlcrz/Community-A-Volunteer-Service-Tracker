package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.ImagePattern;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;


public class EditVolunteerGroupController {
    VolunteerGroup volunteerGroup;
    ArrayList<Service> services;
//    ArrayList<Membership> members;

    @FXML
    private Button cancelButton;

    @FXML
    private Button editBannerButton;

    @FXML
    private Button editGroupNameButton;

    @FXML
    private Button editGroupProfileButton;

    @FXML
    private Button membersButton;

    @FXML
    private Button servicesButton;

    @FXML
    private Rectangle groupBannerImage;

    @FXML
    private Rectangle groupBannerProfileImage;

    @FXML
    private Button saveButton;

    @FXML
    private Text volunteerGroupTextView;

    @FXML
    private AnchorPane switchAnchorPane;

    Service service;

    Connection connection;

    public EditVolunteerGroupController() {
    }

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    @FXML
    void editBanner(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Banner Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            Image image = new Image(selectedFile.toURI().toString());

            if (image.isError()) {
                System.out.println("Image failed to load: " + image.getException());
                return;
            }
            groupBannerImage.setFill(new ImagePattern(image));
        }
    }


    @FXML
    void editGroupName(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog(volunteerGroup != null ? volunteerGroup.getGroupName() : "");
        dialog.setTitle("Edit Group Name");
        dialog.setHeaderText("Change the name of the volunteer group:");
        dialog.setContentText("New group name:");

        dialog.showAndWait().ifPresent(newName -> {
            if (!newName.trim().isEmpty()) {
                volunteerGroupTextView.setText(newName);
                System.out.println("Group name changed to: " + newName);
            }
        });
    }

    @FXML
    void editProfile(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Group Profile Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            Image image = new Image(selectedFile.toURI().toString());

            if (image.isError()) {
                System.out.println("Image failed to load: " + image.getException());
                return;
            }
            groupBannerProfileImage.setFill(new ImagePattern(image));
        }

    }

    @FXML
    void saveGroupEdit(ActionEvent event) {
        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Changes");
            alert.setHeaderText("Save Changes");
            alert.setContentText("Do you want to apply the changes?");

            // Add buttons
            ButtonType acceptButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, cancelButton);

            // Handle button click
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
               //save changes and load to prev page
            }
        });

    }

    @FXML
    void cancelGroupEdit(ActionEvent event) {
        Platform.runLater(() -> {
            // Show confirmation popup
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Cancel Changes");
            alert.setHeaderText("Discard Changes");
            alert.setContentText("This action will discard unsaved edits. Proceed?");

            // Add buttons
            ButtonType acceptButton = new ButtonType("Confirm");
            ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(acceptButton, cancelButton);

            // Handle button click
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
                //save changes and load to prev page
            }
        });


    }

    @FXML
    void switchToMembers(ActionEvent event) {
        //chang button appearance
        membersButton.setStyle("-fx-background-color: #c5c7c9 ; -fx-text-fill:#636060; " +
                "-fx-background-radius: 10; -fx-font-weight: bold; ");
        servicesButton.setStyle("-fx-background-color:transparent ; -fx-text-fill:#636060; " +
                "-fx-background-radius: 10; -fx-font-weight: bold; ");

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-members.fxml"));
        Parent childRoot = null;
        try {
            childRoot = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        switchAnchorPane.getChildren().setAll(childRoot);
    }

    @FXML
    void switchToServices(ActionEvent event) {
        loadData();
        servicesButton.setStyle("-fx-background-color: #c5c7c9 ; -fx-text-fill:#636060;" +
                " -fx-background-radius: 10; -fx-font-weight: bold;");
        membersButton.setStyle("-fx-background-color:transparent ; -fx-text-fill:#636060; " +
                "-fx-background-radius: 10; -fx-font-weight: bold; ");

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/editVolunteerGroup-services.fxml"));
        Parent childRoot;
        try {
            childRoot = loader.load();
            EditVolunteerGroupServices servicesController = loader.getController();
            servicesController.setServiceArrayList(services);
            servicesController.setVolunteerGroup(volunteerGroup);
            servicesController.loadServices();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        switchAnchorPane.getChildren().setAll(childRoot);
    }

    public void loadData(){

        //testing
        String URL = "jdbc:mysql://localhost:3306/queriosity";
        String USER = "root";
        String PASSWORD = "root";

        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        ServicesDAOImpl servicesDAO = new ServicesDAOImpl(connection);
        try {
            services = (ArrayList<Service>) servicesDAO.getAllServicesByGroup("g1");
            System.out.println(services);

            for (Service service : services){
                System.out.println(service.getServiceName());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }


}


