package com.queriosity.application.controller;

import com.queriosity.application.controller.VolunteerGroupTab.VolunteerGroupLandingPageController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Border;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.stage.Stage;


import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HomepageController {
    @FXML private HBox hBoxMainRight;
    @FXML private Button btnActiveService;
    @FXML private Button btnMyHome;
    @FXML private Button btnVolGroups;
    @FXML private Button btnViewProfile;
    @FXML private TilePane tilePaneMembershipsHome;
    @FXML private ScrollPane scrollPane;
    @FXML private TilePane yourGroupsTilePane;
    @FXML private Label memberTypeLabel;
    @FXML private ImageView userHomeImageView;
    @FXML private Label volNameLabel;

    private VolunteerGroupDAO volunteerGroupDAO;
    private VolunteerDAOImpl volunteerDAO;
    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }
    private Volunteer currentUser;


    public void setCurrentUser(Volunteer currentUser) throws IOException {
        this.currentUser = currentUser;
    }

    public Volunteer getCurrentUser() {
        return currentUser;
    }

    private List<Node> homeContent;
    @FXML public void initialize() throws IOException {
        Connection conn = connect();
        volunteerGroupDAO = new VolunteerGroupDAOImpl(conn);
        volunteerDAO = new VolunteerDAOImpl(conn);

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
                onBtnViewProfile(currentUser.getVolunteer_id());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        scrollPane.setBorder(Border.EMPTY);
        if(currentUser != null){
            loadTiles();
            loadYourGroupTiles();
            try {
                setLabels();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void setLabels() throws SQLException {
        volNameLabel.setText(currentUser.getFirstName() + " " + currentUser.getLastName());
        if(!volunteerDAO.getAllGroupsLedBy(currentUser.getVolunteer_id()).isEmpty()){
            memberTypeLabel.setText("Leader");
        }
        byte[] imageBytes = volunteerDAO.getProfileImage(currentUser.getVolunteer_id());
        if (imageBytes != null) {
            InputStream imageStream = new ByteArrayInputStream(imageBytes);
            Image image = new Image(imageStream);
            userHomeImageView.setImage(image);
        } else {
            System.out.println("No profile image.");
        }


    }

    public void onbtnActiveServiceClick() throws IOException {
        if(currentUser != null){
            loadTiles();
            loadYourGroupTiles();
            try {
                setLabels();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/activeservices-page.fxml"));
        Parent content = null;
        try {
            content = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ActiveServicesController activeServicesController = loader.getController();
        activeServicesController.setCurrentUser(currentUser);
        activeServicesController.loadTiles();
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }

    public void onbtnHomePageClick() throws IOException {
        if(currentUser != null){
            loadTiles();
            loadYourGroupTiles();
            try {
                setLabels();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        hBoxMainRight.getChildren().setAll(homeContent);
    }

    public void onbtnVolGroupClick() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/landingpage/VolunteerGroupLandingPage.fxml"));
        Parent content = loader.load();
        VolunteerGroupLandingPageController controller = loader.getController();
        controller.setHomepageController(this);
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }
    public void onBtnViewProfile(String volunteerId) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/userprofile-details.fxml"));
        Parent content = loader.load();


        UserProfilePageController controller = loader.getController();
        controller.setVolunteerId(volunteerId);
        controller.setHomepageController(this);

        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }


    public void toCreateGroupView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrplead/CreateVolGrp.fxml"));
        Parent root = loader.load();
        CreateVolGrpController controller = loader.getController();
        controller.setHomepageController(this);

        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(root);
    }

    public void toVolGrpDetailsPage(VolunteerGroup volunteerGroup) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/VolGrpDetailsPage.fxml"));
        Parent content = loader.load();

        VolGrpDetailsPageController controller = loader.getController();
        controller.setCurrentUser(currentUser);
        controller.setCurrentVolunteerGroup(volunteerGroup);
        controller.setHomepageController(this);


        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }

    // MEMBERSHIPS
    public void loadTiles() {
        try {
            System.out.println("Loading group tiles....");

            if (volunteerGroupDAO == null) {
                System.err.println("ERROR: volunteerGroupDAO is null. Database connection might have failed.");
                return;
            }

            List<VolunteerGroup> groups = volunteerDAO.getVolunteerGroupJoined(currentUser.getVolunteer_id());
            System.out.println("Found " + groups.size() + " groups");

            if (groups.isEmpty()) {
                System.out.println("No groups found in database");
                return;
            }

            tilePaneMembershipsHome.getChildren().clear();

            for (VolunteerGroup volunteerGroup : groups) {
                if (volunteerGroup == null) {
                    System.err.println("Skipped loading tile: volunteerGroup is null");
                    continue;
                }

                try {
                    String vgTilePath = "/com/queriosity/HomeMembershipsTile.fxml";


                    if (getClass().getResource(vgTilePath) == null) {
                        System.err.println("HomeMembershipsTile.fxml not found at path: " + vgTilePath);
                        continue;
                    }


                    System.out.println("Loading tile for: " + volunteerGroup.getGroupName());
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(vgTilePath));

                    loader.setControllerFactory(controllerClass -> {
                        try {
                            return controllerClass.getDeclaredConstructor().newInstance();
                        } catch (Exception e) {
                            System.err.println("Failed to create controller for " + controllerClass.getName());
                            e.printStackTrace();
                            return null;
                        }
                    });

                    Parent tile = loader.load();

                    HomeMembershipsTileController controller = loader.getController();
                    if (controller == null) {
                        System.err.println("Failed to get controller for tile: " + volunteerGroup.getGroupName());
                        continue;
                    }

                    controller.setVolGroup(volunteerGroup, currentUser);
                    controller.setCurrentUser(currentUser);
                    controller.setHomepageController(this);
                    tilePaneMembershipsHome.getChildren().add(tile);
                    System.out.println("Successfully loaded tile for: " + volunteerGroup.getGroupName());

                } catch (IOException e) {
                    System.err.println("Failed to load tile for group: " + volunteerGroup.getGroupName());
                    System.err.println("Error message: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            if (tilePaneMembershipsHome.getChildren().isEmpty()) {
                System.err.println("TilePane has no children after loading attempts.");
            } else {
                System.out.println("TilePane successfully populated with " +
                        tilePaneMembershipsHome.getChildren().size() + " tiles");
            }
        } catch (Exception e) {
            System.err.println("ERROR in loadTiles(): " + e.getMessage());
            e.printStackTrace();
        }
    }

    // tile pane groups
    public void loadYourGroupTiles() {
        try {
            System.out.println("Loading group tiles....");

            if (volunteerGroupDAO == null) {
                System.err.println("ERROR: volunteerGroupDAO is null. Database connection might have failed.");
                return;
            }

            List<VolunteerGroup> groups = volunteerDAO.getAllGroupsLedBy(currentUser.getVolunteer_id());
            System.out.println("Found " + groups.size() + " groups led");

            if (groups.isEmpty()) {
                System.out.println("No groups found in database");
                return;
            }

            yourGroupsTilePane.getChildren().clear();

            for (VolunteerGroup volunteerGroup : groups) {
                if (volunteerGroup == null) {
                    System.err.println("Skipped loading tile: volunteerGroup is null");
                    continue;
                }

                try {
                    String vgTilePath = "/com/queriosity/your-groups-tile.fxml";


                    if (getClass().getResource(vgTilePath) == null) {
                        System.err.println("your-groups-tile.fxml not found at path: " + vgTilePath);
                        continue;
                    }


                    System.out.println("Loading tile for: " + volunteerGroup.getGroupName());
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(vgTilePath));

                    loader.setControllerFactory(controllerClass -> {
                        try {
                            return controllerClass.getDeclaredConstructor().newInstance();
                        } catch (Exception e) {
                            System.err.println("Failed to create controller for " + controllerClass.getName());
                            e.printStackTrace();
                            return null;
                        }
                    });

                    Parent tile = loader.load();

                    YourGroupsTileController controller = loader.getController();
                    if (controller == null) {
                        System.err.println("Failed to get controller for tile: " + volunteerGroup.getGroupName());
                        continue;
                    }

                    controller.setVolGroup(volunteerGroup);
                    controller.setCurrentUser(currentUser);
                    controller.setHomepageController(this);
                    yourGroupsTilePane.getChildren().add(tile);
                    System.out.println("Successfully loaded tile for: " + volunteerGroup.getGroupName());

                } catch (IOException e) {
                    System.err.println("Failed to load tile for group: " + volunteerGroup.getGroupName());
                    System.err.println("Error message: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            if (yourGroupsTilePane.getChildren().isEmpty()) {
                System.err.println("TilePane has no children after loading attempts.");
            } else {
                System.out.println("TilePane successfully populated with " +
                        yourGroupsTilePane.getChildren().size() + " tiles");
            }
        } catch (Exception e) {
            System.err.println("ERROR in loadTiles(): " + e.getMessage());
            e.printStackTrace();
        }
    }
    public HBox gethBoxMainRight() {
        return hBoxMainRight;
    }

    public void switchView(String path) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(path)); // ADD PROFILE FXML HERE
        Parent content = loader.load();
        hBoxMainRight.getChildren().clear();
        hBoxMainRight.getChildren().add(content);
    }

}
