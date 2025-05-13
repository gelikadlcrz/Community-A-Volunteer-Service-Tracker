package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.impl.MembershipDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;

public class MembersPageController {
    @FXML private Button backButton;
    @FXML private TextField searchField;
    @FXML private ScrollPane scrollPane;
    @FXML private VBox membersInnerContainer;
    @FXML private Button searchButton;
    private MembershipDAOImpl membershipDAO;
    private String currentGroupId = "g2"; // FOR TESTING
    private List<String> allMembers = new ArrayList<>();
    private Volunteer currentUser;
    private HomepageController homepageController;

    private VolunteerGroup volunteerGroup;

    public void setVolunteerGroup(VolunteerGroup volunteerGroup) {
        this.volunteerGroup = volunteerGroup;
    }

    public void setHomepageController(HomepageController homepageController) {
        this.homepageController = homepageController;
    }

    public void setCurrentUser(Volunteer user){
        this.currentUser = user;
    }

    public void setCurrentGroupId(String currentGroupId){
        this.currentGroupId = currentGroupId;
    }
    @FXML
    public void initialize() {
        try {
            System.out.println("[DEBUG] Starting initialization...");
            // 1. First verify FXML injections
            if (scrollPane == null || membersInnerContainer == null) {
                throw new IllegalStateException("FXML elements not properly injected!");
            }
            // 3. Verify member-tile FXML exists
            if (getClass().getResource("/com/queriosity/members-tile.fxml") == null) {
                throw new IOException("members-tile.fxml not found in resources");
            }

            // 4. Initialize DAO
            membershipDAO = new MembershipDAOImpl();

            // 5. Load initial members
            loadMembers(currentGroupId);

            System.out.println("[DEBUG] Initialization completed successfully");
            reloadAllMembers();
            searchButton.setOnAction(event -> handleSearch());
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

            // Get all data at once
            List<String> volunteerNames = membershipDAO.getVolunteerNamesByGroup(groupId);
            Map<String, byte[]> volunteerImages = membershipDAO.getVolunteerProfileImagesByGroup(groupId);
            List<String> volunteerStatuses = membershipDAO.getMembershipStatusesByGroup(groupId);
            List<String> volunteerIds = membershipDAO.getVolunteerIds(groupId);

            if (volunteerNames.isEmpty()) {
                showMessage("No members found in this group");
                return;
            }

            // Create a map of names to their indices (for handling duplicates)
            Map<String, Integer> nameToIndex = new HashMap<>();
            for (int i = 0; i < volunteerNames.size(); i++) {
                nameToIndex.putIfAbsent(volunteerNames.get(i), i);
            }

            // Process each unique name
            for (Map.Entry<String, Integer> entry : nameToIndex.entrySet()) {
                String name = entry.getKey();
                int index = entry.getValue();

                // Get corresponding data by index
                String volunteerId = index < volunteerIds.size() ? volunteerIds.get(index) : "UNKNOWN_ID";
                byte[] image = volunteerImages.get(name);
                String status = index < volunteerStatuses.size() ? volunteerStatuses.get(index) : "Unknown";

                // Debug output with ID
                System.out.println("[DEBUG] Adding member - ID: " + volunteerId +
                        " | Name: " + name +
                        " | Image: " + (image != null ? "Yes" : "No") +
                        " | Status: " + status);

                // Create member tile with all data including ID
                addMemberTile(volunteerId, name, image, status);
            }

            scrollPane.setContent(membersInnerContainer);

        } catch (SQLException | IOException e) {
            showError("Error loading members: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void addMemberTile(String id, String volunteerName, byte[] profileImage, String status) throws IOException {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/members-tile.fxml"));
            Node memberTile = loader.load();

            MembersTileController controller = loader.getController();
            controller.setMemberData(volunteerName, profileImage, status);
            controller.setVolunteerId(id);
            // Styling and spacing
            memberTile.setStyle("-fx-padding: 5; -fx-background-color: #f5f5f5; -fx-background-radius: 5;");
            VBox.setMargin(memberTile, new Insets(5, 0, 0, 20));
            membersInnerContainer.getChildren().add(memberTile);

        } catch (IOException e) {
            System.err.println("Error loading tile for: " + volunteerName);
            Label fallback = new Label(volunteerName + (status != null ? " (" + status + ")" : ""));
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

    private void reloadAllMembers() throws SQLException, IOException {
        allMembers = membershipDAO.getVolunteerNamesByGroup(currentGroupId);
        displayMembers(allMembers);
    }
    private void handleSearch() {
        String searchText = searchField.getText().trim().toLowerCase();

        if (searchText.isEmpty()) {
            displayMembers(allMembers);
            return;
        }

        try {
            // Get all current data fresh from database
            List<String> currentNames = membershipDAO.getVolunteerNamesByGroup(currentGroupId);
            List<String> currentStatuses = membershipDAO.getMembershipStatusesByGroup(currentGroupId);
            List<String> currentIds = membershipDAO.getVolunteerIds(currentGroupId);
            Map<String, byte[]> currentImages = membershipDAO.getVolunteerProfileImagesByGroup(currentGroupId);

            // Create filtered lists that maintain the indices
            List<String> filteredNames = new ArrayList<>();
            List<String> filteredStatuses = new ArrayList<>();
            List<String> filteredIds = new ArrayList<>();
            Map<String, byte[]> filteredImages = new HashMap<>();

            for (int i = 0; i < currentNames.size(); i++) {
                String name = currentNames.get(i);
                if (name.toLowerCase().contains(searchText)) {
                    filteredNames.add(name);
                    if (i < currentStatuses.size()) {
                        filteredStatuses.add(currentStatuses.get(i));
                    } else {
                        filteredStatuses.add("Unknown");
                    }
                    if (i < currentIds.size()) {
                        filteredIds.add(currentIds.get(i));
                    } else {
                        filteredIds.add("UNKNOWN_ID");
                    }
                    filteredImages.put(name, currentImages.get(name));
                }
            }

            if (filteredNames.isEmpty()) {
                showMessage("No members match: " + searchText);
            } else {
                // Clear and rebuild the display with properly paired data
                membersInnerContainer.getChildren().clear();
                for (int i = 0; i < filteredNames.size(); i++) {
                    addMemberTile(
                            filteredIds.get(i),
                            filteredNames.get(i),
                            filteredImages.get(filteredNames.get(i)),
                            filteredStatuses.get(i)
                    );
                }
            }

        } catch (SQLException | IOException e) {
            showError("Error during search: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void simpleSearchFallback(String searchText) {
        List<String> filteredMembers = new ArrayList<>();
        for (String name : allMembers) {
            if (name.toLowerCase().contains(searchText)) {
                filteredMembers.add(name);
            }
        }
        displayMembers(filteredMembers);
    }

    private void displayMembers(List<String> memberNames) {
        Set<String> addedNames = new HashSet<>(); // Moved to top of method

        try {
            membersInnerContainer.getChildren().clear();

            // Get all necessary data
            Map<String, byte[]> volunteerImages = membershipDAO.getVolunteerProfileImagesByGroup(currentGroupId);
            List<String> volunteerStatuses = membershipDAO.getMembershipStatusesByGroup(currentGroupId);
            List<String> volunteerIds = membershipDAO.getVolunteerIds(currentGroupId);

            // Create name-to-index mapping for proper data association
            Map<String, Integer> nameToIndex = new HashMap<>();
            for (int i = 0; i < memberNames.size(); i++) {
                nameToIndex.putIfAbsent(memberNames.get(i), i);
            }

            // Process each unique member
            for (String name : nameToIndex.keySet()) {
                if (!addedNames.contains(name)) {  // Check for duplicates
                    int index = nameToIndex.get(name);

                    // Get associated data
                    byte[] imageBytes = volunteerImages.get(name);
                    String status = index < volunteerStatuses.size() ? volunteerStatuses.get(index) : "Unknown";
                    String volunteerId = index < volunteerIds.size() ? volunteerIds.get(index) : null;

                    // Create member tile (ID is passed but not displayed)
                    addMemberTile(volunteerId, name, imageBytes, status);
                    addedNames.add(name);
                }
            }

            if (membersInnerContainer.getChildren().isEmpty()) {
                showMessage("No members to display");
            }

        } catch (SQLException e) {
            showError("Error loading member data: " + e.getMessage());
            // Fallback: display names without additional data
            try {
                for (String name : memberNames) {
                    if (!addedNames.contains(name)) {
                        addMemberTile(null, name, null, "N/A");
                        addedNames.add(name);  // Important to add here too
                    }
                }
            } catch (IOException ioException) {
                showError("Error displaying fallback members: " + ioException.getMessage());
            }
        } catch (IOException e) {
            showError("Error displaying members: " + e.getMessage());
        }
    }
    @FXML
    private void handleBack(){toGroupDetails();}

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