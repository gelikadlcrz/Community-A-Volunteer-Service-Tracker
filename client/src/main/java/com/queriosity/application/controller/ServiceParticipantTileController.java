package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

public class ServiceParticipantTileController {

    @FXML private ImageView participantImage;
    @FXML private Label participantName;
    @FXML private Label participantTitle;

    @FXML public void initialize() {
        participantImage.setFitWidth(50);
        participantImage.setFitHeight(50);
    }

    public void setParticipantImage(Image image) {
        participantImage.setImage(image);
        Circle clip = new Circle(participantImage.getFitWidth() / 2,
                participantImage.getFitHeight() / 2,
                Math.min(participantImage.getFitWidth(), participantImage.getFitHeight()) / 2);
        participantImage.setClip(clip);
        participantImage.setPreserveRatio(true);
    }

    public void setParticipantName(String name) {
        participantName.setText(name);
    }

    public void setParticipantTitle(String title) {
        participantTitle.setText(title);
    }
}