package com.queriosity.application.controller.VolunteerGroupTab;

import com.queriosity.application.controller.ServiceTileController;
import com.queriosity.application.model.Service;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

/**
 * Handles SEARCH A VOLUNTEER GROUP, DISCOVER and ACTIVE SERVICES section.
 */
public class VolunteerGroupLandingPageController {
    @FXML TilePane discoverServicesTilePane;
    @FXML TilePane activeServicesTilePane;

    // DB Testing
    private VolunteerGroupDAO volGroupDAO;
    private Connection connect() {
        try {
            String url = "jdbc:mysql://127.0.0.1:3306/queriosity";
            String user = "root";
            String password = "queriosity123";
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.err.println("ERROR: Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    public void initialize() {
        Connection conn = connect();
        if (conn == null) {
            System.out.println("Connection failed.");
            return;
        }
        volGroupDAO = new VolunteerGroupDAOImpl(conn);
        loadTilesDiscover();
    }

    private void loadTilesDiscover() {
        try {
            System.out.println("Loading group tiles....");

            List<VolunteerGroup> groups = volGroupDAO.getAllVolunteerGroups(); // change to more specific one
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
    }

    // Load Active Servixes to be added

}
