package com.queriosity.application.controller.VolunteerGroupTab;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.controller.HomepageController;
import com.queriosity.application.controller.ServiceTileController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles SEARCH A VOLUNTEER GROUP, DISCOVER section.
 */
public class VolunteerGroupLandingPageController {
    @FXML TilePane discoverServicesTilePane;
    @FXML TextField searchField;
    @FXML Button searchButton;
    private boolean tilesLoaded = false;

    private VolunteerGroupDAO volGroupDAO;
    private HomepageController homepageController;
    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }

    public void initialize() {
        Connection conn = connect();
        if (conn == null) {
            System.out.println("Connection failed.");
            return;
        }
        volGroupDAO = new VolunteerGroupDAOImpl(conn);
//        loadTilesDiscover();
        searchButton.setOnAction(actionEvent -> {
            onSearchClicked();
        });
    }
    public void setHomepageController(HomepageController homepageController){
        this.homepageController = homepageController;
        loadTilesDiscover();
    }

    private void loadTilesDiscover() {
        if (tilesLoaded) return;
        try {
            System.out.println("Loading group tiles....");

            List<VolunteerGroup> groups = volGroupDAO.getAllVolunteerGroups();
            System.out.println("Found " + groups.size() + " groups");

            if (groups.isEmpty()) {
                System.out.println("No groups found in database");
                return;
            }

            for (VolunteerGroup volunteerGroup : groups) {
                try {
                    String vgTilePath = "/com/queriosity/volunteergrp/landingpage/VolunteerGroupTile.fxml";
                    if (getClass().getResource(vgTilePath) == null) {
                        System.err.println("VolunteerGroupTile.fxml not found ");
                        continue;
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(vgTilePath));
                    Parent tile = loader.load();
                    VolunteerGroupTileController controller = loader.getController();
                    controller.setGroup(volunteerGroup);
                    controller.setVolunteerGroup(volunteerGroup);
                    controller.setHomepageController(homepageController);
                    controller.loadDetailsButton();
                    discoverServicesTilePane.getChildren().add(tile);

                } catch (IOException e) {
                    System.err.println("Failed to load tile for vol group: " + volunteerGroup.getGroupName());
                    System.err.println(e.getMessage());
                    e.printStackTrace();
                }
            }

            if (discoverServicesTilePane.getChildren().isEmpty()) {
                System.err.println("TilePane has no children.");
            } else {
                System.out.println("TilePane successfully populated");
            }
        } catch (Exception e) {
            System.err.println("ERROR in loadTiles(): " + e.getMessage());
            e.printStackTrace();
        }
        tilesLoaded = true;
    }


    @FXML
    private void onSearchClicked() {
        String query = searchField.getText().toLowerCase().trim();
        if (query.isEmpty()) {
            loadTilesDiscover(); // ;oad all if empty
            return;
        }

        try {
            discoverServicesTilePane.getChildren().clear();
            List<VolunteerGroup> groups = volGroupDAO.getAllVolunteerGroups();

            for (VolunteerGroup group : groups) {
                if (group.getGroupName().toLowerCase().contains(query)) {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/volunteergrp/landingpage/VolunteerGroupTile.fxml"));
                    Parent tile = loader.load();
                    VolunteerGroupTileController controller = loader.getController();
                    controller.setVolunteerGroup(group);
                    controller.setHomepageController(homepageController);
                    controller.loadDetailsButton();
                    controller.setGroup(group);
                    discoverServicesTilePane.getChildren().add(tile);
                }
            }

            tilesLoaded = false;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }




}
