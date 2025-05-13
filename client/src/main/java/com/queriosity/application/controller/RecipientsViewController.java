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
            System.out.println("[DEBUG] Starting RecipientsPage initialization...");
            recipientDAO = new RecipientDAOImpl(connection);

            if (scrollPane == null || recipientsInnerContainer == null) {
                throw new IllegalStateException("FXML elements not injected correctly!");
            }

            if (getClass().getResource("/com/queriosity/RecipientsTile.fxml") == null) {
                throw new IOException("RecipientsTile.fxml not found in resources");
            }

            loadParticipants();

            searchButton.setOnAction(event -> handleSearch());

            System.out.println("[DEBUG] RecipientsPage initialization completed successfully");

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
        if(currentServiceId != null){
            loadParticipants();

        }
    }

    private void loadParticipants() {
        try {
            recipientsInnerContainer.getChildren().clear();

            List<String> names = recipientDAO.getRecipientNames(currentServiceId);

            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);

                addRecipientTile(name);
            }

        } catch (SQLException | IOException e) {
            String errorMsg = "Error loading participants: " + e.getMessage();
            System.err.println("[ERROR] " + errorMsg);
            showError(errorMsg);
        }
    }

    private void addRecipientTile(String name) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/RecipientsTile.fxml"));
            Node tile = loader.load();

            RecipientsTileController controller = loader.getController();
            controller.setRecipientData(name);

            tile.setStyle("-fx-padding: 5; -fx-background-color: #f5f5f5; -fx-background-radius: 5;");
            VBox.setMargin(tile, new Insets(5, 0, 0, 20));

            recipientsInnerContainer.getChildren().add(tile);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load recipient tile: " + e.getMessage());
            throw e;
        }
    }

    private void handleSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadParticipants();
            return;
        }

        try {
            List<String> names = recipientDAO.getRecipientNames(currentServiceId);

            recipientsInnerContainer.getChildren().clear();

            for (int i = 0; i < names.size(); i++) {
                String name = names.get(i);
                if (name.toLowerCase().contains(query)) {
                    addRecipientTile(name);
                }
            }

            if (recipientsInnerContainer.getChildren().isEmpty()) {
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
        recipientsInnerContainer.getChildren().add(label);
    }

    private void showError(String message) {
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.RED);
        recipientsInnerContainer.getChildren().add(label);
    }
}
