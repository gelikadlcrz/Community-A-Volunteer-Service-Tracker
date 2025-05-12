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

        System.out.println("[DEBUG] Received groupId: " + groupId);

        String query = "SELECT v.firstname, v.lastname " +
                "FROM volunteers v " +
                "JOIN membership m ON v.volunteer_id = m.volunteer_id " +
                "WHERE m.volunteergrp_id = ?";

        System.out.println("[DEBUG] Executing query: " + query);

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, groupId);  // Proper parameter binding
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String fullName = rs.getString("firstname") + " " + rs.getString("lastname");
                volunteerNames.add(fullName);
                System.out.println("[DEBUG] Found volunteer: " + fullName);
            }
        }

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


    /**
     * Retrieves the membership status of volunteers in a specific group
     * @param groupId The ID of the volunteer group
     * @return Map containing volunteer names as keys and their status as values
     * @throws SQLException if there's a database error
     */
    @Override
    public List<String> getMembershipStatusesByGroup(String groupId) throws SQLException {
        List<String> statuses = new ArrayList<>();

        System.out.println("[DEBUG] Getting membership statuses for group: " + groupId);

        String query = "SELECT m.membership_status " +
                "FROM membership m " +
                "WHERE m.volunteergrp_id = ?";

        System.out.println("[DEBUG] Executing query: " + query);

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, groupId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String status = rs.getString("membership_status");
                statuses.add(status);
                System.out.println("[DEBUG] Found status: " + status);
            }
        }

        System.out.println("[DEBUG] Found " + statuses.size() + " status records");
        return statuses;
    }
    @Override
    public void deleteVolunteerMembership(String volunteerId, String groupId) throws SQLException {
        String query = "DELETE FROM membership WHERE volunteer_id = ? AND volunteergrp_id = ?";

        System.out.println("[DEBUG] Deleting membership for Volunteer ID: " + volunteerId + ", Group ID: " + groupId);

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, volunteerId);
            stmt.setString(2, groupId);
            int affectedRows = stmt.executeUpdate();
            System.out.println("[DEBUG] Deleted " + affectedRows + " membership(s)");
        }
    }
    @Override
    public void setNewLeader(String groupId, String newVolunteerId) throws SQLException {
        // 1. First verify the volunteer is in the group
        String checkQuery = "SELECT 1 FROM membership WHERE volunteer_id = ? AND volunteergrp_id = ?";

        // 2. Then update the group leader
        String updateQuery = "UPDATE volunteer_groups SET group_lead = ? WHERE volunteergrp_id = ?";

        System.out.println("[DEBUG] Attempting to set new leader - Group: " + groupId +
                ", New Leader: " + newVolunteerId);

        try (
                PreparedStatement checkStmt = connection.prepareStatement(checkQuery);
                PreparedStatement updateStmt = connection.prepareStatement(updateQuery)
        ) {
            // Check membership
            checkStmt.setString(1, newVolunteerId);
            checkStmt.setString(2, groupId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                throw new SQLException("Volunteer " + newVolunteerId + " is not a member of group " + groupId);
            }

            // Update leader
            updateStmt.setString(1, newVolunteerId);
            updateStmt.setString(2, groupId);
            int updated = updateStmt.executeUpdate();

            if (updated == 0) {
                System.out.println("[WARNING] No group found with ID: " + groupId);
            } else {
                System.out.println("[SUCCESS] Group " + groupId + " leader changed to " + newVolunteerId);
            }
        }
    }
    @Override
    public List<String> getVolunteerIds(String groupId) throws SQLException {
        String query = "SELECT volunteer_id FROM membership WHERE volunteergrp_id = ?";
        List<String> volunteerIds = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, groupId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                volunteerIds.add(rs.getString("volunteer_id"));
            }

            System.out.println("[DEBUG] Found " + volunteerIds.size() + " volunteer IDs for group: " + groupId);
            return volunteerIds;
        }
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