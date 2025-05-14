package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class RecipientsTileController {

    @FXML private Label nameLabel;

    private String recipientId;

    public void setRecipientId(String id) {
        this.recipientId = id;
    }

    public void setRecipientData(String name) {
        nameLabel.setText(name);
    }
}