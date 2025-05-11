package com.queriosity.application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class ParticipantTileController {
    @FXML
    Label participantName;

    public void setParticipantName(String name) {
        participantName.setText(name);
    }


}
