package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ServiceRecipientTileController {

    @FXML private Label recipientName;

    public void setRecipientName(String name) {
        recipientName.setText(name);
    }
}