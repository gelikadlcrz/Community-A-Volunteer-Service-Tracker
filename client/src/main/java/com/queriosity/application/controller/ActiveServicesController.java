package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.Border;
import javafx.scene.layout.TilePane;

import java.awt.*;
import java.sql.Connection;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Button;
import java.util.Properties;

public class ActiveServicesController {
    @FXML TilePane tilePaneActiveServicesHome;
    @FXML TextField searchServiceField;
    @FXML Button searchButton;
    @FXML ScrollPane scrollPane;
    @FXML ComboBox statusFilter;
    @FXML ComboBox dateFilter;
    @FXML Button goButton;


    private ServicesDAO servicesDAO;
    private List<Service> allServices = new ArrayList<>(); // for search
    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }
    private Volunteer currentUser;

    public void setCurrentUser(Volunteer user){
        this.currentUser = user;
    }

    public void initialize() {
        Connection conn = connect();
        if (conn == null) {
            System.out.println("Connection failed.");
            return;
        }
        servicesDAO = new ServicesDAOImpl(conn);
        statusFilter.getItems().addAll("All", "Ongoing", "Completed", "Pending", "Cancelled");
        dateFilter.getItems().addAll("All", "Recent", "Oldest");
        loadTiles();
        scrollPane.setBorder(Border.EMPTY);
        searchButton.setOnAction(actionEvent -> searchService());
        goButton.setOnAction(actionEvent -> filterServices());
    }

    public void loadTiles() {
        try {
            System.out.println("Loading service tiles....");
            allServices = servicesDAO.getServicePerVolunteer(currentUser.getVolunteer_id()); // for search
            List<Service> services = servicesDAO.getServicePerVolunteer(currentUser.getVolunteer_id()); // TODO method to return current volId
            System.out.println("Found " + services.size() + " services");

            if (services.isEmpty()) {
                System.out.println("No services found in database");
                return;
            }

            for (Service service : services) {
                try {
                    String serviceTilePath = "/com/queriosity/service-tile.fxml";
                    if (getClass().getResource(serviceTilePath) == null) {
                        System.err.println("service-tile.fxml not found ");
                        continue;
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(serviceTilePath));
                    Parent tile = loader.load();
                    ServiceTileController controller = loader.getController();
                    controller.setService(service);
                    tilePaneActiveServicesHome.getChildren().add(tile);


                } catch (IOException e) {
                    System.err.println("Failed to load tile for service: " + service.getServiceName());
                    System.err.println(e.getMessage());
                    e.printStackTrace();
                }
            }

            if (tilePaneActiveServicesHome.getChildren().isEmpty()) {
                System.err.println("TilePane has no children.");
            } else {
                System.out.println("TilePane successfully populated");
            }
        } catch (Exception e) {
            System.err.println("ERROR in loadTiles(): " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void searchService() {
        String keyword = searchServiceField.getText().toLowerCase().trim();
        tilePaneActiveServicesHome.getChildren().clear();
        for (Service service : allServices) {
            if (service.getServiceName().toLowerCase().contains(keyword)){
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/service-tile.fxml"));
                    Parent tile = loader.load();
                    ServiceTileController controller = loader.getController();
                    controller.setService(service);
                    tilePaneActiveServicesHome.getChildren().add(tile);
                } catch (IOException e) {
                    System.err.println("Failed to load tile for service: " + service.getServiceName());
                    e.printStackTrace();
                }
            }
        }

        if (tilePaneActiveServicesHome.getChildren().isEmpty()) {
            System.out.println("No matching services found.");
        }
    }

    private void filterServices() {
        String selectedStatus = (String) statusFilter.getValue();
        String selectedDate = (String) dateFilter.getValue();

        tilePaneActiveServicesHome.getChildren().clear();

        List<Service> filteredServices = new ArrayList<>(allServices);

        if (selectedStatus != null && !selectedStatus.equals("All")) {
            filteredServices.removeIf(service -> !service.getService_status().equalsIgnoreCase(selectedStatus));
        }

        if (selectedDate != null && !selectedDate.equals("All")) {
            if (selectedDate.equals("Recent")) {
                filteredServices.sort((service1, service2) -> service2.getStartDate().compareTo(service1.getStartDate()));
            } else if (selectedDate.equals("Oldest")) {
                filteredServices.sort((service1, service2) -> service1.getStartDate().compareTo(service2.getStartDate()));
            }
        }

        for (Service service : filteredServices) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/service-tile.fxml"));
                Parent tile = loader.load();
                ServiceTileController controller = loader.getController();
                controller.setService(service);
                tilePaneActiveServicesHome.getChildren().add(tile);
            } catch (IOException e) {
                System.err.println("Failed to load tile for service: " + service.getServiceName());
                e.printStackTrace();
            }
        }

        if (tilePaneActiveServicesHome.getChildren().isEmpty()) {
            System.out.println("No matching services found.");
        }
    }


}

