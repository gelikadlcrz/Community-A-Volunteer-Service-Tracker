package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.dao.impl.MembershipDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

import javafx.stage.Popup;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MembersTileController {

    public Button deleteMemberButton;
    public Button setNewLeaderButton;
    @FXML private AnchorPane tileRoot;
    @FXML private Label nameLabel;
    @FXML private Label statusLabel;
    @FXML private Circle statusCircle;
    @FXML private ImageView profileImageView;
    @FXML private Node editButton;
    private VolunteerDAOImpl volunteerDAO;
    private MembershipDAOImpl membershipDAO;
    Connection connection = DataBaseConnectionController.getConnection();
    private final String URL = "jdbc:mysql://localhost:3306/queriosity";//FOR TESTING
    private final String USER = "root";
    private final String PASSWORD = "Hakdog123";
    private Popup popup = new Popup();
    private String volunteerId;
    private String groupId = "g2";
    private Volunteer currentUser; // Add this field


    // Add these setter methods
    public void setCurrentUser(Volunteer currentUser) {
        this.currentUser = currentUser;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void initialize() {
        try {
            Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
            volunteerDAO = new VolunteerDAOImpl(connection);
            membershipDAO = new MembershipDAOImpl(connection);
        } catch (Exception e) {
            System.err.println("Error initializing DAOs: " + e.getMessage());
            showErrorState();
        }
    }
    public void setMemberData(String name, byte[] profileImage, String status) {
        // Always set the name first
        nameLabel.setText(name);

        // Set image with improved error handling
        setProfileImage(name, profileImage);

        // Set status with improved handling
        setStatus(status);
    }

    private void setStatus(String status) {
        if (status == null || status.isEmpty()) {
            status = "Unknown";
        }

        statusLabel.setText(status);

        // Apply status-specific styling
        switch (status.toLowerCase()) {
            case "active":
                statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                statusCircle.setFill(Color.GREEN);
                break;
            case "pending":
                statusLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                statusCircle.setFill(Color.ORANGE);
                break;
            case "inactive":
                statusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                statusCircle.setFill(Color.RED);
                break;
            default:
                statusLabel.setStyle("-fx-text-fill: gray;");
                statusCircle.setFill(Color.GRAY);
        }
    }
    private void setProfileImage(String name, byte[] imageBytes) {
        if (imageBytes != null && imageBytes.length > 0) {
            try {
                Image image = new Image(new ByteArrayInputStream(imageBytes));
                profileImageView.setImage(image);
            } catch (Exception e) {
                System.err.println("Error loading image for " + name + ": " + e.getMessage());
                setDefaultImage();
            }
        } else {
            setDefaultImage();
        }
    }
    public void setVolunteerId(String volunteerId) {
        this.volunteerId = volunteerId;
        System.out.println("Popup received volunteer ID: " + volunteerId);
        // You can now use this ID in your popup's operations
    }
    public String getGroupId() {
        return groupId;
    }
    private void setDefaultImage() {
        try {
            // Load default image from resources
            Image defaultImage = new Image(getClass().getResourceAsStream("/com/queriosity/images/member_icon.png"));
            profileImageView.setImage(defaultImage);
        } catch (Exception e) {
            System.err.println("Error loading default image: " + e.getMessage());
            profileImageView.setImage(null); // Clear image view if default fails
        }
    }
    private void showErrorState() {
        nameLabel.setText("Error loading data");
        statusLabel.setText("Unknown");
        statusCircle.setFill(Color.GRAY);
    }
    public void setContext(String volunteerId, String groupId) {
        this.volunteerId = volunteerId;
        this.groupId = groupId;
    }
    @FXML
    private void handleEditButtonClick(ActionEvent event) {
        try {
            // 1. First check if we have a current user
            if (currentUser == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Error",
                        "Not Logged In",
                        "No user session found");
                return;
            }

            // 2. Check if current user is leader of this group
            if (!volunteerDAO.isVolunteerLeader(currentUser.getVolunteer_id(), groupId)) {
                showAlert(Alert.AlertType.WARNING,
                        "Permission Required",
                        "Leader Access Only",
                        "You must be the group leader to edit members.");
                return;
            }

            // 3. Proceed with edit if user is leader
            System.out.println("Editing volunteer ID: " + volunteerId +
                    " by leader: " + currentUser.getVolunteer_id());

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/queriosity/memberPopupTile.fxml")
            );

            AnchorPane popupContent = loader.load();

            // Pass both IDs to the popup controller
            Object controller = loader.getController();
            if (controller instanceof MembersTileController) {
                ((MembersTileController)controller).setVolunteerId(volunteerId);
                ((MembersTileController)controller).setGroupId(groupId);
            }

            Popup popup = new Popup();
            popup.getContent().add(popupContent);
            popup.setAutoHide(true);

            Bounds bounds = editButton.localToScreen(editButton.getBoundsInLocal());
            if (bounds != null) {
                popup.show(editButton.getScene().getWindow(),
                        bounds.getMaxX() - popupContent.getPrefWidth(),
                        bounds.getMaxY());
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Verification Error",
                    "Could not verify leader status",
                    "Database error: " + e.getMessage());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Popup Error",
                    "Failed to load edit popup: " + e.getMessage());
            e.printStackTrace();
        }
    }
    @FXML
    private void handleDeleteMember(ActionEvent event) throws SQLException {
        // Your delete member implementation
        System.out.println("Delete member clicked");
        membershipDAO.deleteVolunteerMembership(volunteerId,groupId);
        ((Popup)((Node)event.getSource()).getScene().getWindow()).hide();
    }

    @FXML
    private void handleSetNewLeader(ActionEvent event) {
        try {
            System.out.println("Setting new leader - Volunteer ID: " + volunteerId + ", Group ID: " + groupId);
            membershipDAO.setNewLeader(groupId, volunteerId);
            ((Popup)((Node)event.getSource()).getScene().getWindow()).hide();

            // Optional: Show success message
            showAlert(Alert.AlertType.INFORMATION, "Success", "Leader Updated",
                    "New group leader has been set successfully.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Database Error",
                    "Failed to set new leader: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}