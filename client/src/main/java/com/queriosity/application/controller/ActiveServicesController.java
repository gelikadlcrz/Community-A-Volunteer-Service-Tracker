package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.TilePane;
import java.sql.Connection;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ActiveServicesController {
    @FXML TilePane tilePaneActiveServicesHome;

    // TESTING ONLY, ALREADY WORKING WHEN CONNECTED TO DATABASE

//    private ServicesDAO servicesDAO;
//
//    private Connection connect() {
//        try {
//            String url = "jdbc:mysql://127.0.0.1:3306/Queriosity";
//            String user = "root";
//            String password = "queriosity123";
//            return DriverManager.getConnection(url, user, password);
//        } catch (SQLException e) {
//            System.err.println("ERROR: Failed to connect to database: " + e.getMessage());
//            e.printStackTrace();
//            return null;
//        }
//    }



    public void initialize() {
//        Connection conn = connect();
//        if (conn == null) {
//            System.out.println("Connection failed.");
//            return;
//        }
//
//        servicesDAO = new ServicesDAOImpl(conn);
        loadTiles();
    }

    private void loadTiles() {
        try {
            System.out.println("Loading service tiles....");

            //List<Service> services = servicesDAO.getAllServices();
            //System.out.println("Found " + services.size() + " services");

//            if (services.isEmpty()) {
//                System.out.println("No services found in database");
//                return;
//            }

//            for (Service service : services) {
//                try {
//                    String serviceTilePath = "/com.queriosity/service-tile.fxml";
//                    if (getClass().getResource(serviceTilePath) == null) {
//                        System.err.println("ServiceTile.fxml not found ");
//                        continue;
//                    }
//                    FXMLLoader loader = new FXMLLoader(getClass().getResource(serviceTilePath));
//                    Parent tile = loader.load();
//                    ServiceTileController controller = loader.getController();
//                    controller.setService(service);
//                    tilePaneActiveServicesHome.getChildren().add(tile);
//
//                } catch (IOException e) {
//                    System.err.println("Failed to load tile for service: " + service.getServiceName());
//                    System.err.println(e.getMessage());
//                    e.printStackTrace();
//                }
//            }

            if (tilePaneActiveServicesHome.getChildren().isEmpty()) {
                System.err.println("TilePanehas no children.");
            } else {
                System.out.println("TilePane successfully populated");
            }
        } catch (Exception e) {
            System.err.println("ERROR in loadTiles(): " + e.getMessage());
            e.printStackTrace();
        }
    }
}

