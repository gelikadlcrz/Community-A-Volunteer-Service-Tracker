package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.ByteArrayInputStream;

public class ParticipantsViewTileController {

    @FXML private Label nameLabel;
    @FXML private ImageView profileImageView;

    private String participantId;

    public void setParticipantId(String id) {
        this.participantId = id;
    }

    public void setParticipantData(String name, byte[] imageBytes) {
        nameLabel.setText(name);
        setProfileImage(imageBytes);
    }

    private void setProfileImage(byte[] imageBytes) {
        if (imageBytes != null && imageBytes.length > 0) {
            try {
                Image image = new Image(new ByteArrayInputStream(imageBytes));
                profileImageView.setImage(image);
            } catch (Exception e) {
                System.err.println("Error loading image: " + e.getMessage());
                setDefaultImage();
            }
        } else {
            setDefaultImage();
        }
    }

    private void setDefaultImage() {
        try {
            Image defaultImage = new Image(getClass().getResourceAsStream("/com/queriosity/images/member_icon.png"));
            profileImageView.setImage(defaultImage);
        } catch (Exception e) {
            System.err.println("Error loading default image: " + e.getMessage());
            profileImageView.setImage(null);
        }
    }
}
