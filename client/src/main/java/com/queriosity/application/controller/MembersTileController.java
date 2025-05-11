package com.queriosity.application.controller;

import com.queriosity.application.model.dao.impl.MembershipDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerDAOImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.DriverManager;

public class MembersTileController {
    @FXML private AnchorPane tileRoot;
    @FXML private Label nameLabel;
    @FXML private Label statusLabel;
    @FXML private Circle statusCircle;
    @FXML private ImageView profileImageView;

    private VolunteerDAOImpl volunteerDAO;
    private MembershipDAOImpl membershipDAO;
    private final String URL = "jdbc:mysql://localhost:3306/queriosity";
    private final String USER = "root";
    private final String PASSWORD = "Hakdog123";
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
    public void setMemberData(String name, byte[] profileImage) {
        // Always set the name
        nameLabel.setText(name);

        try {
            // Handle profile image
            if (profileImage != null && profileImage.length > 0) {
                Image image = new Image(new ByteArrayInputStream(profileImage));
                profileImageView.setImage(image);
            } else {
                // Set a default image when no profile image exists
                setDefaultImage();
            }
        } catch (Exception e) {
            System.err.println("Error loading profile image for " + name + ": " + e.getMessage());
            setDefaultImage();
        }
    }
    private void setDefaultImage() {
        try {
            // Load default image from resources
            Image defaultImage = new Image(getClass().getResourceAsStream("/com/queriosity/images/profileSample.png"));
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
}