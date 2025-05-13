package com.queriosity.application.controller;

import com.queriosity.application.model.dao.impl.ParticipantsDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;

public class ParticipantsPageController {
    @FXML private Button backButton;
    @FXML private TextField searchField;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox participantsInnerContainer;
    @FXML private Button searchButton;

    private ParticipantsDAOImpl participantsDAO;
    private final String currentServiceId = "s1"; // Replace this with dynamic ID as needed
    private List<String> allParticipantNames = new ArrayList<>();

    // Database connection parameters
    private final String URL = "jdbc:mysql://localhost:3306/queriosity";
    private final String USER = "root";
    private final String PASSWORD = "Hakdog123";
    private Connection connection;

    @FXML
    public void initialize() {
        try {
            System.out.println("[DEBUG] Starting ParticipantsPage initialization...");

            // 1. Establish database connection
            connection = DriverManager.getConnection(URL, USER, PASSWORD);

            // 2. Initialize DAO with connection
            participantsDAO = new ParticipantsDAOImpl(connection);

            // 3. Verify FXML injections
            if (scrollPane == null || participantsInnerContainer == null) {
                throw new IllegalStateException("FXML elements not injected correctly!");
            }

            // 4. Verify tile FXML exists
            if (getClass().getResource("/com/queriosity/ParticipantsTile.fxml") == null) {
                throw new IOException("ParticipantsTile.fxml not found in resources");
            }

            // 5. Load initial participants
            loadParticipants(currentServiceId);

            // 6. Set up search handler
            searchButton.setOnAction(event -> handleSearch());

            System.out.println("[DEBUG] ParticipantsPage initialization completed successfully");

        } catch (SQLException e) {
            String errorMsg = "Database error: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
            e.printStackTrace();
        } catch (IOException e) {
            String errorMsg = "FXML loading error: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
            e.printStackTrace();
        } catch (Exception e) {
            String errorMsg = "Initialization error: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
            e.printStackTrace();
        }
    }

    private void loadParticipants(String serviceId) {
        try {
            participantsInnerContainer.getChildren().clear();

            List<String> names = participantsDAO.getParticipantNamesForService(serviceId);
            List<String> ids = participantsDAO.getParticipantIdsForService(serviceId);
            Map<String, byte[]> images = participantsDAO.getParticipantImagesForService(serviceId);

            allParticipantNames = names;

            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                String id = (i < ids.size()) ? ids.get(i) : "UNKNOWN_ID";
                byte[] image = images.get(id);

                addParticipantTile(id, name, image);
            }

        } catch (SQLException | IOException e) {
            String errorMsg = "Error loading participants: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
        }
    }

    private void addParticipantTile(String id, String name, byte[] profileImage) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/ParticipantsTile.fxml"));
            Node tile = loader.load();

            ParticipantsViewTileController controller = loader.getController();
            controller.setParticipantData(name, profileImage);
            controller.setParticipantId(id);

            tile.setStyle("-fx-padding: 5; -fx-background-color: #f5f5f5; -fx-background-radius: 5;");
            VBox.setMargin(tile, new Insets(5, 0, 0, 20));

            participantsInnerContainer.getChildren().add(tile);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load participant tile: " + e.getMessage());
            throw e;
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadParticipants(currentServiceId);
            return;
        }

        try {
            List<String> names = participantsDAO.getParticipantNamesForService(currentServiceId);
            List<String> ids = participantsDAO.getParticipantIdsForService(currentServiceId);
            Map<String, byte[]> images = participantsDAO.getParticipantImagesForService(currentServiceId);

            participantsInnerContainer.getChildren().clear();

            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                if (name.toLowerCase().contains(query)) {
                    String id = (i < ids.size()) ? ids.get(i) : "UNKNOWN_ID";
                    byte[] image = images.get(id);
                    addParticipantTile(id, name, image);
                }
            }

            if (participantsInnerContainer.getChildren().isEmpty()) {
                showMessage("No participants match: " + query);
            }

        } catch (SQLException | IOException e) {
            String errorMsg = "Error during search: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
        }
    }

    private void showMessage(String message) {
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.GRAY);
        participantsInnerContainer.getChildren().add(label);
    }

    private void showError(String message) {
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.RED);
        participantsInnerContainer.getChildren().add(label);
    }
}