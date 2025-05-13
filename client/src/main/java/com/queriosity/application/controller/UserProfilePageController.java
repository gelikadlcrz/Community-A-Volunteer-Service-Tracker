package com.queriosity.application.controller;

import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.awt.event.MouseEvent;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

import javafx.scene.control.Label;

import javafx.scene.image.ImageView;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;
import javafx.stage.FileChooser;
import java.nio.file.Files;
public class UserProfilePageController implements Initializable {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField contactField;
    @FXML private TextField addressField;
    @FXML private Label nameLabel;
    @FXML private Label positionLabel;
    @FXML private Label locationLabel;
    private String volunteerId;
    @FXML private HBox parentHbox;
    @FXML private ImageView profileImageView;

    private HomepageController homepageController;
    private VolunteerDAOImpl volunteerDAO = new VolunteerDAOImpl(DataBaseConnectionController.getConnection());
    public void setVolunteerId(String volunteerId) {
        this.volunteerId = volunteerId;
        if (volunteerDAO != null) {
            Volunteer v = loadVolunteer();
            if (v != null) {
                nameLabel.setText(v.getFirstName() + " " + v.getLastName());
                locationLabel.setText(v.getHomeAddress());
                positionLabel.setText(positionLabel.getText()); // Keep as-is if placeholder
                loadProfileImage();
            }
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        volunteerDAO = new VolunteerDAOImpl(connect());
    }

    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }
    private Connection con = DataBaseConnectionController.getConnection();

    private void loadProfileImage() {
        try (Connection con = connect()) {
            byte[] imageData = volunteerDAO.getProfileImage(volunteerId);
            if (imageData != null && imageData.length > 0) {
                Image image = new Image(new ByteArrayInputStream(imageData));
                if (profileImageView != null) {
                    profileImageView.setImage(image);
                    javafx.application.Platform.runLater(() -> {
                        double radius = Math.min(profileImageView.getFitWidth(), profileImageView.getFitHeight()) / 2;
                        Circle clip = new Circle(
                                profileImageView.getFitWidth() / 2,
                                profileImageView.getFitHeight() / 2,
                                radius
                        );
                        profileImageView.setClip(clip);
                    });
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEditImage(ActionEvent event) {
        if (volunteerId == null) {
            showAlert("Error", "No Volunteer Selected", "Please load a volunteer profile first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File file = fileChooser.showOpenDialog(((Node) event.getSource()).getScene().getWindow());

        if (file != null) {
            try {
                byte[] imageBytes = Files.readAllBytes(file.toPath());
                boolean updated = volunteerDAO.updateProfileImage(volunteerId, imageBytes);

                if (updated) {
                    showAlert("Success", "Image Updated", "Profile image updated successfully.");
                    loadProfileImage(); // Refresh image
                } else {
                    showAlert("Error", "Update Failed", "Could not update profile image.");
                }
            } catch (IOException | SQLException e) {
                e.printStackTrace();
                showAlert("Error", "File Error", "Unable to load image: " + e.getMessage());
            }
        }
    }

    @FXML
    private void toEditProfile(ActionEvent event) {
        try {
            URL fxmlUrl = getClass().getResource("/com/queriosity/userprofile-details.fxml");
            if (fxmlUrl == null) {
                throw new IllegalStateException("Cannot find userprofile-details.fxml in the expected location");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent editProfileRoot = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();
            double currentX = stage.getX();
            double currentY = stage.getY();
            boolean maximized = stage.isMaximized();

            Scene scene = new Scene(editProfileRoot);
            stage.setScene(scene);

            if (!maximized) {
                stage.setWidth(currentWidth);
                stage.setHeight(currentHeight);
                stage.setX(currentX);
                stage.setY(currentY);
            } else {
                stage.setMaximized(true);
            }

        } catch (IOException | IllegalStateException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load profile editor", e.getMessage());
        }
    }

    private Volunteer loadVolunteer() {
        String sql = """
            SELECT
              volunteer_id,
              firstname,
              lastname,
              home_address,
              CASE
                WHEN EXISTS (
                  SELECT 1 FROM volunteer_groups vg WHERE vg.group_lead = volunteers.volunteer_id
                )
                THEN 'Leader'
                ELSE 'Member'
              END AS position
            FROM volunteers
            WHERE volunteer_id = ?
        """;

        try (Connection con = connect();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, this.volunteerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                this.volunteerId = rs.getString("volunteer_id");
                String fullName = rs.getString("firstname") + " " + rs.getString("lastname");
                String homeAddr = rs.getString("home_address");
                String position = rs.getString("position");

                nameLabel.setText(fullName);
                locationLabel.setText(homeAddr);
                positionLabel.setText(position);

                Volunteer volunteer = new Volunteer();
                volunteer.setVolunteer_id(this.volunteerId);
                volunteer.setFirstName(rs.getString("firstname"));
                volunteer.setLastName(rs.getString("lastname"));
                volunteer.setHomeAddress(homeAddr);
                return volunteer;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void handleEditInformation(ActionEvent actionEvent) {
        String newFirst = firstNameField.getText().trim();
        String newLast = lastNameField.getText().trim();
        String newContact = contactField.getText().trim();
        String newAddr = addressField.getText().trim();

        if (newFirst.isEmpty() && newLast.isEmpty() && newContact.isEmpty() && newAddr.isEmpty()) {
            showAlert("Error", "No Changes", "Please modify at least one field.");
            return;
        }

        if (volunteerId == null) {
            showAlert("Error", "Cannot Update", "Volunteer ID is not set.");
            return;
        }

        if (!newContact.isEmpty() && !newContact.matches("\\d{10,15}")) {
            showAlert("Error", "Invalid Contact", "Contact number must be 10-15 digits.");
            return;
        }

        StringBuilder updateSql = new StringBuilder("UPDATE volunteers SET ");
        boolean needsComma = false;

        if (!newFirst.isEmpty()) {
            updateSql.append("firstname = ?");
            needsComma = true;
        }
        if (!newLast.isEmpty()) {
            if (needsComma) updateSql.append(", ");
            updateSql.append("lastname = ?");
            needsComma = true;
        }
        if (!newContact.isEmpty()) {
            if (needsComma) updateSql.append(", ");
            updateSql.append("contact_num = ?");
            needsComma = true;
        }
        if (!newAddr.isEmpty()) {
            if (needsComma) updateSql.append(", ");
            updateSql.append("home_address = ?");
        }

        updateSql.append(" WHERE volunteer_id = ?");

        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(updateSql.toString())) {

            int paramIndex = 1;
            if (!newFirst.isEmpty()) ps.setString(paramIndex++, newFirst);
            if (!newLast.isEmpty()) ps.setString(paramIndex++, newLast);
            if (!newContact.isEmpty()) ps.setString(paramIndex++, newContact);
            if (!newAddr.isEmpty()) ps.setString(paramIndex++, newAddr);
            ps.setString(paramIndex, volunteerId);

            int updated = ps.executeUpdate();

            if (updated == 1) {
                if (!newFirst.isEmpty() || !newLast.isEmpty()) {
                    nameLabel.setText(newFirst + " " + newLast);
                }
                if (!newAddr.isEmpty()) {
                    locationLabel.setText(newAddr);
                }

                showAlert("Success", "Update Complete", "Profile updated successfully!");
                toProfilePage(actionEvent);
            } else {
                showAlert("Error", "Update Failed", "No changes made to the record.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Update Failed", "Error: " + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void showAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void toProfilePage(ActionEvent event) throws IOException {
        // Your actual navigation logic if any
    }

    @FXML
    private void backButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/homepage.fxml"));
            Parent homepageView = loader.load();

            HomepageController homepageController = loader.getController();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(homepageView);

            stage.setWidth(stage.getWidth());
            stage.setHeight(stage.getHeight());

            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load homepage", e.getMessage());
        }
    }
}




