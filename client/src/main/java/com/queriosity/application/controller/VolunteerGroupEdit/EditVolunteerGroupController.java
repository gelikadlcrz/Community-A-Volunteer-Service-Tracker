package com.queriosity.application.controller.VolunteerGroupEdit;

import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.controller.VolGrpDetailsPageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.ImagePattern;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;

import java.io.ByteArrayInputStream;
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

    private File selectedProfileImageFile;
    private File selectedBannerImageFile;

    private HomepageController homepageController;

    ServicesDAOImpl servicesDAO = new ServicesDAOImpl();
    VolunteerGroupDAOImpl volunteerGroupDAO = new VolunteerGroupDAOImpl();




    Service service;

    Connection connection;

    public EditVolunteerGroupController() {
    }

    public HomepageController getHomepageController() {
        return homepageController;
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }


    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;

        // Set group name
        volunteerGroupTextView.setText(volunteerGroup.getGroupName());

        // Set profile image
        byte[] profileImgBytes = volunteerGroup.getGrpProfileImg();
        if (profileImgBytes != null && profileImgBytes.length > 0) {
            try {
                Image profileImage = new Image(new ByteArrayInputStream(profileImgBytes));
                if (!profileImage.isError()) {
                    groupBannerProfileImage.setFill(new ImagePattern(profileImage));
                }
            } catch (Exception e) {
                System.out.println("Failed to load profile image: " + e.getMessage());
            }
        }

        // Set banner image
        byte[] bannerImgBytes = volunteerGroup.getGrpHeader();
        if (bannerImgBytes != null && bannerImgBytes.length > 0) {
            try {
                Image bannerImage = new Image(new ByteArrayInputStream(bannerImgBytes));
                if (!bannerImage.isError()) {
                    groupBannerImage.setFill(new ImagePattern(bannerImage));
                }
            } catch (Exception e) {
                System.out.println("Failed to load banner image: " + e.getMessage());
            }
        }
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
            if (!image.isError()) {
                groupBannerImage.setFill(new ImagePattern(image));
                selectedBannerImageFile = selectedFile; // store for saving
            }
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
            if (!image.isError()) {
                groupBannerProfileImage.setFill(new ImagePattern(image));
                selectedProfileImageFile = selectedFile; // store for saving
            }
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

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == acceptButton) {
               //save changes and load to prev page
                updateVolunteerGroupFromUI();
                volunteerGroupDAO.updateVolunteerGroup(volunteerGroup);
                toGroupDetails();
            }
        });

    }

    private void updateVolunteerGroupFromUI() {
        // Set updated group name
        String updatedName = volunteerGroupTextView.getText();
        volunteerGroup.setGroupName(updatedName);

        if (selectedProfileImageFile != null) {
            try {
                byte[] bytes = java.nio.file.Files.readAllBytes(selectedProfileImageFile.toPath());
                volunteerGroup.setGrpProfileImg(bytes);
            } catch (IOException e) {
                System.out.println("Failed to read profile image bytes: " + e.getMessage());
            }
        }

        if (selectedBannerImageFile != null) {
            try {
                byte[] bytes = java.nio.file.Files.readAllBytes(selectedBannerImageFile.toPath());
                volunteerGroup.setGrpHeader(bytes);
            } catch (IOException e) {
                System.out.println("Failed to read banner image bytes: " + e.getMessage());
            }
        }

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
                toGroupDetails();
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
            EditVolunteerGroupMembersController membersController = loader.getController();
            membersController.setHomepageController(homepageController);
            membersController.setVolunteerGroup(volunteerGroup);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        switchAnchorPane.getChildren().setAll(childRoot);
    }

    @FXML
    public void switchToServices(ActionEvent event) {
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
            servicesController.setHomepageController(homepageController);
            servicesController.setVolunteerGroup(volunteerGroup);
            servicesController.loadServices();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        switchAnchorPane.getChildren().setAll(childRoot);
    }

    public void loadData(){

        //testing
//        String URL = "jdbc:mysql://localhost:3306/queriosity";
//        String USER = "root";
//        String PASSWORD = "root";
//
//        try {
//            connection = DriverManager.getConnection(URL, USER, PASSWORD);
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
        try {
            services = (ArrayList<Service>) servicesDAO.getAllServicesByGroup(volunteerGroup.getGroup_id());
            System.out.println(services);

            for (Service service : services){
                System.out.println(service.getServiceName());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    public void toGroupDetails(){
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
        Parent content = null;
        try {
            content = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        VolGrpDetailsPageController detailsPageController = loader.getController();
        HBox hBoxMainRight = homepageController.gethBoxMainRight();

        detailsPageController.setCurrentVolunteerGroup(volunteerGroup);
        detailsPageController.setCurrentUser(homepageController.getCurrentUser());
        detailsPageController.setHomepageController(homepageController);
        detailsPageController.loadGroupDetails();
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }


}


