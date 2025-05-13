package com.queriosity.application.controller;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.dao.impl.ServicesDAOImpl;
import com.queriosity.application.model.dao.impl.VolunteerGroupDAOImpl;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.TilePane;

import java.io.IOException;
import java.sql.Connection;
import java.util.List;

public class ServiceDetailsController {

    @FXML private Label servicenameLabel;
    @FXML private Label groupNameLabel;
    @FXML private Label serviceTypeLabel;
    @FXML private Label loactionLabel;
    @FXML private Label recipientLabel;
    @FXML private Label statusLabel;
    @FXML private Label dateStartLabel;
    @FXML private Label dateEndedLabel;
    @FXML private TilePane participantTilePane;

    private ServicesDAO servicesDAO;
    private VolunteerGroupDAO volunteerGroupDAO;
    private Connection connect() {
        return DataBaseConnectionController.getConnection();
    }
    public void initialize(){
        servicesDAO = new ServicesDAOImpl(connect());
        volunteerGroupDAO = new VolunteerGroupDAOImpl(connect());
    }
    public void setServiceDetails(Service service) {
        servicenameLabel.setText(service.getServiceName());
        serviceTypeLabel.setText(service.getServiceType());
        loactionLabel.setText(service.getLocation());
        statusLabel.setText(service.getService_status());
        dateStartLabel.setText(service.getStartDate().toString());
        dateEndedLabel.setText(service.getEndDate().toString());
        VolunteerGroup volGroup = volunteerGroupDAO.getVolunteerGroup(service.getGroup_id());
        groupNameLabel.setText(volGroup.getGroupName());
        loadParticipantTiles(service.getService_id());
    }

    private void loadParticipantTiles(String serviceID) {
        if (servicesDAO == null) {
            System.err.println("ServicesDAO is null");
            return;
        }

        try {
            List<Volunteer> participants = servicesDAO.getAllServiceParticipants(serviceID);

            for (Volunteer participant : participants) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/queriosity/participant-tile.fxml"));
                Parent tile = loader.load();
                ParticipantTileController controller = loader.getController();
                controller.setParticipantName(participant.getFirstName() + " " + participant.getLastName());
                participantTilePane.getChildren().add(tile);
            }

        } catch (IOException e) {
            System.err.println("Error loading participant tiles: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Failed to retrieve participants: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

