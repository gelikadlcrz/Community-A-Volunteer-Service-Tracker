package com.queriosity.application.model.dao.impl;

import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.Volunteer;
import javafx.scene.control.Alert;

import java.sql.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VolunteerDAOImpl implements VolunteerDAO {

    private Connection con;
    public VolunteerDAOImpl() {

    }

    public  VolunteerDAOImpl(Connection connection) {
        con = connection;
    }

    @Override
    public Volunteer getVolunteer(String contact) {
        try {

            String query = "SELECT contact_num FROM volunteers WHERE contact_num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            rs.next();
            Volunteer volunteer = new Volunteer(rs.getString(1),rs.getString(2),
                    rs.getString(3),rs.getString(4),rs.getString(5),
                    LocalDate.parse(rs.getString(6)));
            rs.close();

            return volunteer;
        } catch (SQLException e) {

            throw new RuntimeException();
        }
    }

    @Override
    public List<Volunteer> getVolunteersOfGroup(String volunteerGrpName) {
        return List.of();
    }

    @Override
    public List<Volunteer> getAllVolunteers() {
        return List.of();
    }

    @Override
    public List<Volunteer> searchVolunteers() {
        return List.of();
    }

    /**
     * Accessed through sign-up. Inserts new volunteer to the db
     * @param vol volunteer to be added to the db
     * @param password password of the new volunteer
     */
    @Override
    public void insertVolunteer(Volunteer vol, String password) {

        String query = """
                INSERT INTO volunteers (volunteer_id, firstname, lastname, contact_num, home_address, birthdate, password)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try {

            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, vol.getVolunteer_id());
            ps.setString(2, vol.getFirstName());
            ps.setString(3, vol.getLastName());
            ps.setString(4, vol.getContactNum());
            ps.setString(5, vol.getHomeAddress());
            ps.setDate(6, Date.valueOf(vol.getBirthDate()));
            ps.setString(7, password);

            ps.execute();
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText(e.getMessage());
        }
    }

    /**
     * Used to iterate through the volunteers table to add new IDs
     * @return number of volunteers in the DB
     */
    public int countVolunteers() {
        try {

            String query = "SELECT COUNT(*) FROM volunteers";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Checks if volunteer's contact number is already in the DB
     * @param contact contact number of the user
     * @return true if the user is already a volunteer, false if otherwise
     */
    @Override
    public boolean isAVolunteer(String contact) {
        try {
            String fetchedContact = null;

            String query = "SELECT contact_num FROM volunteers WHERE contact_num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            rs.next();
            if (!rs.isBeforeFirst() ) {
                fetchedContact = rs.getString(1);;
                return contact.equals(fetchedContact);
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setContentText("Are you sure you are a new volunteer? Contact the admin if you forgot your password");
                alert.show();
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Used to validate the user's password on log in
     * @param contact contact number of user
     * @param pw password of user
     * @return
     */
    @Override
    public boolean passwordCorrect(String contact, String pw) {
        try {

            String query = "SELECT contact_num, password FROM volunteers WHERE contact_num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            rs.next();
            /*Check if rs has not returned a result*/
            if (!rs.isBeforeFirst()) {

                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setContentText("Contact number not found. Please sign-up");
                alert.show();
                return false;
            }

            String fetchedPassword = rs.getString(2);
            rs.close();

            return pw.equals(fetchedPassword);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Volunteer> getVolunteersOfService() {
        List<Volunteer> volunteers = new ArrayList<>();


        return volunteers;
    }
    public String getGroupLeaderId(String groupId) throws SQLException {
        String sql = "SELECT group_lead FROM volunteer_groups WHERE volunteergrp_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, groupId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("group_lead");
            }
        }
        return null;
    }

    public boolean isVolunteerLeader(String volunteerId, String groupId) throws SQLException {
        String leaderId = getGroupLeaderId(groupId);
        return leaderId != null && leaderId.equals(volunteerId);
    }
    public boolean isVolunteerInGroup(String volunteerId, String groupId) throws SQLException {
        String sql = "SELECT 1 FROM membership WHERE volunteer_id = ? AND volunteergrp_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, volunteerId);
            stmt.setString(2, groupId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // Returns true if a record exists
            }
        }
    }
}
