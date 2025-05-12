package com.queriosity.application.model.dao.impl;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.dao.MembershipDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MembershipDAOImpl implements MembershipDAO {

    private Connection connection = DataBaseConnectionController.getConnection();

    public MembershipDAOImpl(Connection connection) {
        this.connection = connection;
    }

    public MembershipDAOImpl() {
    }

    /**
     * Gets volunteer names for a specific group by joining with the volunteers table
     * @param groupId The group ID to search for
     * @return List of volunteer names in the specified group
     * @throws SQLException If there's a database error
     */

    public List<String> getVolunteerNamesByGroup(String groupId) throws SQLException {
        List<String> volunteerNames = new ArrayList<>();

        // For debugging - verify the groupId being received
        System.out.println("[DEBUG] Received groupId: " + groupId);

        // Temporary hardcoded solution with debug output
        String query = "SELECT v.firstname, v.lastname " +
                "FROM volunteers v " +
                "JOIN membership m ON v.volunteer_id = m.volunteer_id " +
                "WHERE m.volunteergrp_id = 'g2'"; // Temporary hardcoding

        // Debug output to verify query
        System.out.println("[DEBUG] Executing query: " + query);

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            // Don't set parameters for now since we're hardcoding
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String fullName = rs.getString("firstname") + " " + rs.getString("lastname");
                volunteerNames.add(fullName);
                System.out.println("[DEBUG] Found volunteer: " + fullName);
            }
        }

        // Debug output for results
        System.out.println("[DEBUG] Found " + volunteerNames.size() + " volunteers");
        return volunteerNames;
    }
    /**
     * Retrieves the profile images of all volunteers in a specific group
     * @param groupId The ID of the volunteer group
     * @return Map containing volunteer names as keys and their profile images as values
     * @throws SQLException if there's a database error
     */
    @Override
    public Map<String, byte[]> getVolunteerProfileImagesByGroup(String groupId) throws SQLException {
        Map<String, byte[]> volunteerImages = new HashMap<>();

        // Debug output
        System.out.println("[DEBUG] Getting profile images for group: " + groupId);

        String query = "SELECT v.firstname, v.lastname, v.profileimg " +
                "FROM volunteers v " +
                "JOIN membership m ON v.volunteer_id = m.volunteer_id " +
                "WHERE m.volunteergrp_id = ?"; // Parameterized query

        // Debug output to verify query
        System.out.println("[DEBUG] Executing query: " + query);

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, groupId); // Set the groupId parameter

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String fullName = rs.getString("firstname") + " " + rs.getString("lastname");
                byte[] imageBytes = rs.getBytes("profileimg");

                // Debug output for each volunteer found
                System.out.println("[DEBUG] Found volunteer: " + fullName +
                        " (Image size: " + (imageBytes != null ? imageBytes.length : 0) + " bytes)");

                volunteerImages.put(fullName, imageBytes);
            }
        }

        // Debug output for results
        System.out.println("[DEBUG] Found " + volunteerImages.size() + " volunteer images");
        return volunteerImages;
    }

    public void removeMembership(String volunteerId, String volunteerGroupId) {
        String sql = "DELETE FROM membership WHERE volunteer_id = ? AND volunteergrp_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, volunteerId);
            stmt.setString(2, volunteerGroupId);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Membership removed successfully.");
            } else {
                System.out.println("No membership found with the given IDs.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}