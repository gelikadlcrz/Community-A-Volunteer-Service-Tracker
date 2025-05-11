package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.dao.impl.MembershipDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;

public class MembersPageController {
    private final String URL = "jdbc:mysql://localhost:3306/queriosity";
    private final String USER = "root";
    private final String PASSWORD = "Hakdog123";

    @FXML private Button backButton;
    @FXML private TextField searchField;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox membersInnerContainer;
    @FXML private Button searchButton;
    private MembershipDAOImpl membershipDAO;
    private String currentGroupId = "g2"; // Default group ID
    private List<String> allMembers = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            System.out.println("[DEBUG] Starting initialization...");

            // 1. First verify FXML injections
            if (scrollPane == null || membersInnerContainer == null) {
                throw new IllegalStateException("FXML elements not properly injected!");
            }

            // 2. Initialize database connection
            System.out.println("[DEBUG] Connecting to database...");
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DEBUG] Database connected successfully");

            // 3. Verify member-tile FXML exists
            if (getClass().getResource("/com/queriosity/members-tile.fxml") == null) {
                throw new IOException("members-tile.fxml not found in resources");
            }

            // 4. Initialize DAO
            membershipDAO = new MembershipDAOImpl(connection);
            searchButton.setOnAction(event -> {
                handleSearch();
            });
            // 5. Load initial members
            loadMembers(currentGroupId);

            System.out.println("[DEBUG] Initialization completed successfully");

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
    private void loadMembers(String groupId) {
        try {
            membersInnerContainer.getChildren().clear();

            // Get both names and images
            List<String> volunteerNames = membershipDAO.getVolunteerNamesByGroup(groupId);
            Map<String, byte[]> volunteerImages = membershipDAO.getVolunteerProfileImagesByGroup(groupId);

            if (volunteerNames.isEmpty()) {
                showMessage("No members found in this group");
                return;
            }

            // Track names we've already added to prevent duplicates
            Set<String> addedNames = new HashSet<>();

            for (String name : volunteerNames) {
                if (!addedNames.contains(name)) {
                    byte[] image = volunteerImages.get(name);
                    addMemberTile(name, image);
                    addedNames.add(name);
                }
            }

            scrollPane.setContent(membersInnerContainer);

        } catch (SQLException | IOException e) {
            showError("Error loading members: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addMemberTile(String volunteerName,  byte[] profileImage) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/members-tile.fxml"));
            Node memberTile = loader.load();

            MembersTileController controller = loader.getController();
            controller.setMemberData(volunteerName, profileImage); // Update this method in MembersTileController

            // Add styling and spacing
            memberTile.setStyle("-fx-padding: 5; -fx-background-color: #f5f5f5; -fx-background-radius: 5;");
            VBox.setMargin(memberTile, new Insets(5, 0, 0, 10));
            membersInnerContainer.getChildren().add(memberTile);

        } catch (IOException e) {
            System.err.println("Error loading tile for: " + volunteerName);
            Label fallback = new Label(volunteerName);
            fallback.setStyle("-fx-padding: 10; -fx-font-size: 14px;");
            membersInnerContainer.getChildren().add(fallback);
            throw e;
        }
    }

    private void showMessage(String message) {
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.GRAY);
        membersInnerContainer.getChildren().add(label);
    }

    private void showError(String message) {
        Label label = new Label(message);
        label.setFont(Font.font("Century Gothic", 14));
        label.setTextFill(javafx.scene.paint.Color.RED);
        membersInnerContainer.getChildren().add(label);
    }

    public void setGroupId(String groupId) {
        this.currentGroupId = groupId;
        loadMembers(groupId);
    }
    private void reloadAllMembers() throws SQLException, IOException {
        allMembers = membershipDAO.getVolunteerNamesByGroup(currentGroupId);
        displayMembers(allMembers);
    }
    private void handleSearch() {
        String searchText = searchField.getText().trim().toLowerCase();

        // Debug output
        System.out.println("Searching for: " + searchText);
        System.out.println("Total members: " + allMembers.size());

        if (searchText.isEmpty()) {
            // Show all members if search is empty
            displayMembers(allMembers);
            return;
        }

        List<String> filteredMembers = new ArrayList<>();
        for (String name : allMembers) {
            if (name.toLowerCase().contains(searchText)) {
                filteredMembers.add(name);
            }
        }

        if (filteredMembers.isEmpty()) {
            showMessage("No members match: " + searchText);
        } else {
            displayMembers(filteredMembers);
        }
    }

    private void displayMembers(List<String> members) {
        try {
            membersInnerContainer.getChildren().clear();
            Set<String> addedNames = new HashSet<>();

            // Load all images once at the start
            Map<String, byte[]> volunteerImages = membershipDAO.getVolunteerProfileImagesByGroup(currentGroupId);

            for (String name : members) {
                if (!addedNames.contains(name)) {
                    // Get the image for this volunteer (or null if not found)
                    byte[] imageBytes = volunteerImages.get(name);
                    addMemberTile(name, imageBytes);
                    addedNames.add(name);
                }
            }

            // If no members found (after filtering), show message
            if (membersInnerContainer.getChildren().isEmpty()) {
                showMessage("No members to display");
            }

        } catch (SQLException e) {
            showError("Error loading profile images: " + e.getMessage());
            // Fallback: display names without images
            try {
                for (String name : members) {
                    addMemberTile(name, null);
                }
            } catch (IOException ioException) {
                showError("Error displaying fallback members: " + ioException.getMessage());
            }
        } catch (IOException e) {
            showError("Error displaying members: " + e.getMessage());
        }
    }
    private void handleBack(){}


}