package com.queriosity.application.controller;

import com.queriosity.application.model.dao.impl.RecipientDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class RecipientsViewController {
    @FXML private TextField searchField;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox recipientsInnerContainer;
    @FXML private Button searchButton;

    private RecipientDAOImpl recipientDAO;
    private String currentServiceId;

    private Connection connection = DataBaseConnectionController.getConnection();

    @FXML
    public void initialize() {
        try {
            System.out.println("[DEBUG] Initializing RecipientsViewController...");
            recipientDAO = new RecipientDAOImpl(connection);
            System.out.println("[DEBUG] RecipientDAO initialized.");

            if (scrollPane == null || recipientsInnerContainer == null) {
                throw new IllegalStateException("FXML elements not injected correctly!");
            }

            if (getClass().getResource("/com/queriosity/RecipientsTile.fxml") == null) {
                throw new IOException("RecipientsTile.fxml not found in resources");
            }

            System.out.println("[DEBUG] FXML elements successfully loaded. Loading recipients...");
            loadRecipients();

            searchButton.setOnAction(event -> handleSearch());
            System.out.println("[DEBUG] Search button handler set.");

            System.out.println("[DEBUG] RecipientsViewController initialized successfully.");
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

    public void setCurrentServiceId(String currentServiceId) {
        this.currentServiceId = currentServiceId;
        System.out.println("[DEBUG] Current service ID set to: " + currentServiceId);

        if (currentServiceId != null) {
            System.out.println("[DEBUG] Loading recipients for service ID: " + currentServiceId);
            loadRecipients();
        } else {
            System.out.println("[DEBUG] Provided service ID is null. Skipping load.");
        }
    }

    private void loadRecipients() {
        try {
            System.out.println("[DEBUG] Clearing previous recipient tiles...");
            recipientsInnerContainer.getChildren().clear();

            List<String> names = recipientDAO.getRecipientNames(currentServiceId);
            System.out.println("[DEBUG] Retrieved " + names.size() + " recipient(s) from DAO.");
            System.out.println("[DEBUG] Current service ID: " + currentServiceId);

            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                System.out.println("[DEBUG] Loading recipient tile for: " + name);
                addRecipientTile(name);
            }

            System.out.println("[DEBUG] All recipient tiles loaded.");
        } catch (SQLException | IOException e) {
            String errorMsg = "Error loading participants: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
        }
    }

    private void addRecipientTile(String name) throws IOException {
        try {
            System.out.println("[DEBUG] Loading FXML for recipient tile...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/RecipientsTile.fxml"));
            Node tile = loader.load();

            RecipientsTileController controller = loader.getController();
            controller.setRecipientData(name);
            System.out.println("[DEBUG] Set recipient name: " + name);

            tile.setStyle("-fx-padding: 5; -fx-background-color: #f5f5f5; -fx-background-radius: 5;");
            VBox.setMargin(tile, new Insets(5, 0, 0, 20));

            recipientsInnerContainer.getChildren().add(tile);
            System.out.println("[DEBUG] Recipient tile added to container.");
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load recipient tile: " + e.getMessage());
            throw e;
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim().toLowerCase();
        System.out.println("[DEBUG] Search query: '" + query + "'");

        if (query.isEmpty()) {
            System.out.println("[DEBUG] Search field is empty. Reloading all recipients.");
            loadRecipients();
            return;
        }

        try {
            List<String> names = recipientDAO.getRecipientNames(currentServiceId);
            System.out.println("[DEBUG] Filtering " + names.size() + " recipient(s) by search query.");

            recipientsInnerContainer.getChildren().clear();
            int matchCount = 0;

            for (String name : names) {
                if (name.toLowerCase().contains(query)) {
                    System.out.println("[DEBUG] Match found: " + name);
                    addRecipientTile(name);
                    matchCount++;
                }
            }

            if (matchCount == 0) {
                System.out.println("[DEBUG] No matches found for query: '" + query + "'");
                showMessage("No participants match: " + query);
            } else {
                System.out.println("[DEBUG] " + matchCount + " match(es) found and displayed.");
            }

        } catch (SQLException | IOException e) {
            String errorMsg = "Error during search: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
        }
    }

    private void showMessage(String message) {
        System.out.println("[DEBUG] Showing message to user: " + message);
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.GRAY);
        recipientsInnerContainer.getChildren().add(label);
    }

    private void showError(String message) {
        System.err.println("[DEBUG] Showing error to user: " + message);
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.RED);
        recipientsInnerContainer.getChildren().add(label);
    }
}
