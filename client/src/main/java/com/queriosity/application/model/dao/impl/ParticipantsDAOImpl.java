package com.queriosity.application.model.dao.impl;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.dao.ParticipantsDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParticipantsDAOImpl implements ParticipantsDAO {
    private Connection connection = DataBaseConnectionController.getConnection();

    public ParticipantsDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<String> getParticipantIdsForService(String serviceId) throws SQLException {
        List<String> participantIds = new ArrayList<>();
        String query = "SELECT volunteer_id FROM participation_records WHERE service_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, serviceId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                participantIds.add(rs.getString("volunteer_id"));
            }
        }
        return participantIds;
    }

    @Override
    public List<String> getParticipantNamesForService(String serviceId) throws SQLException {
        List<String> participantNames = new ArrayList<>();
        String query = "SELECT v.firstname, v.lastname " +
                "FROM participation_records p " +
                "JOIN volunteers v ON p.volunteer_id = v.volunteer_id " +
                "WHERE p.service_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, serviceId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                participantNames.add(rs.getString("firstname") + " " + rs.getString("lastname"));
            }
        }
        return participantNames;
    }

    @Override
    public Map<String, String> getParticipantDetailsForService(String serviceId) throws SQLException {
        Map<String, String> participantDetails = new HashMap<>();
        String query = "SELECT v.volunteer_id, v.firstname, v.lastname, v.contact_num " +
                "FROM participation_records p " +
                "JOIN volunteers v ON p.volunteer_id = v.volunteer_id " +
                "WHERE p.service_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, serviceId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String id = rs.getString("volunteer_id");
                String details = String.format("%s %s (%s)",
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("contact_num"));
                participantDetails.put(id, details);
            }
        }
        return participantDetails;
    }
    public Map<String, byte[]> getParticipantImagesForService(String serviceId) throws SQLException {
        Map<String, byte[]> participantImages = new HashMap<>();
        String query = "SELECT v.volunteer_id, v.profileimg " +
                "FROM participation_records p " +
                "JOIN volunteers v ON p.volunteer_id = v.volunteer_id " +
                "WHERE p.service_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, serviceId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String volunteerId = rs.getString("volunteer_id");
                byte[] imageBytes = rs.getBytes("profileimg");
                participantImages.put(volunteerId, imageBytes);
            }
        }
        return participantImages;
    }




}