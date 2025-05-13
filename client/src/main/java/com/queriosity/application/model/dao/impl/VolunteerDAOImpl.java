package com.queriosity.application.model.dao.impl;

import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.VolunteerGroup;
import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.Volunteer;
import javafx.scene.control.Alert;

import java.sql.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VolunteerDAOImpl implements VolunteerDAO {

    private Connection con = DataBaseConnectionController.getConnection();
    public VolunteerDAOImpl() {

    }

    public  VolunteerDAOImpl(Connection connection) {
        con = connection;
    }

    @Override
    public Volunteer getVolunteer(String contact) {
        Volunteer volunteer = null;
        try {

            String query = "SELECT * FROM volunteers WHERE contact_num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            rs.next();
            volunteer = new Volunteer(rs.getString(1),rs.getString(2),
                    rs.getString(3),rs.getString(4),rs.getString(5),
                    LocalDate.parse(rs.getString(6)));
            rs.close();
            System.out.println(volunteer.getFirstName());

        } catch (SQLException e) {
            e.printStackTrace();
            // if it caught this exception, that would mean no volunteer was returned.
        }
        return volunteer;
    }
    public Volunteer getVolunteerById(String volunteerId) {
        String sql = "SELECT * FROM volunteers WHERE volunteer_id = ?";
        Volunteer volunteer = null;

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, volunteerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                volunteer = new Volunteer(
                        rs.getString("volunteer_id"),
                        rs.getString("firstname"),
                        rs.getString("lastname"),
                        rs.getString("contact_num"),
                        rs.getString("home_address"),
                        rs.getDate("birthdate").toLocalDate(),
                        rs.getBytes("profileimg"),
                        rs.getString("password")
                );
            }
        } catch (SQLException e){
            e.printStackTrace();
        }

        return volunteer;
    }
    @Override
    public List<Volunteer> getVolunteersOfGroup(String volunteerGrpId)  {
        List<Volunteer> volunteers = new ArrayList<>();

        // First SQL query gets all volunteer IDs in the group
        String sql = "SELECT volunteer_id FROM membership WHERE volunteergrp_id = ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, volunteerGrpId);
            ResultSet rs = stmt.executeQuery();

            // For each volunteer ID found, get their full details
            while (rs.next()) {
                String volunteerId = rs.getString("volunteer_id");
                Volunteer volunteer = getVolunteerById(volunteerId);
                if (volunteer != null) {
                    volunteers.add(volunteer);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return volunteers;
    }
    public List<VolunteerGroup> getAllGroupsLedBy(String volId) {
        List<VolunteerGroup> groups = new ArrayList<>();
        String sql = "SELECT * FROM volunteer_groups WHERE group_lead = ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, volId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String groupId = rs.getString("volunteergrp_id");
                String groupName = rs.getString("volunteergrp_name");
                String groupService = rs.getString("servicetype_id");
                byte[] grpProfileImg = rs.getBytes("grpprofileimg");
                byte[] grpHeader = rs.getBytes("grpheader");

                // Fetch the full Volunteer object for the group leader
                Volunteer groupLeader = getVolunteerById(volId);

                VolunteerGroup group = new VolunteerGroup(groupId, groupName, groupLeader, groupService, grpProfileImg, grpHeader);
                groups.add(group);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return groups;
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
            alert.show();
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
            if (rs.isBeforeFirst() ) {

                fetchedContact = rs.getString(1);
                return contact.equals(fetchedContact);
            } else {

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
            String query = "SELECT password FROM volunteers WHERE contact_num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            rs.next();
            /*Check if rs has not returned a result*/
            if (rs.isBeforeFirst()) {

                return false;
            }


            String fetchedPassword = rs.getString(1);
            System.out.println("input: "+pw);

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
    public List<VolunteerGroup> getVolunteerGroupJoined(String volId) {
        List<VolunteerGroup> groups = new ArrayList<>();
        String query = "SELECT volunteergrp_id, volunteergrp_name, servicetype_id, group_lead, grpprofileimg, grpheader FROM volunteer_groups NATURAL JOIN membership WHERE volunteer_id = ?";

        try {
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, volId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String groupId = rs.getString("volunteergrp_id");

                // Get group leader details using your existing method
                String leaderId = getGroupLeaderId(groupId);
                Volunteer groupLeader = new Volunteer();
                groupLeader.setVolunteer_id(leaderId);

                // Create the VolunteerGroup with all fields
                VolunteerGroup group = new VolunteerGroup(
                        groupId,
                        rs.getString("volunteergrp_name"),
                        groupLeader,
                        rs.getString("servicetype_id"),
                        rs.getBytes("grpprofileimg"),
                        rs.getBytes("grpheader")
                );

                groups.add(group);
                System.out.println("Fetched group: " + group.getGroupName() +
                        " with leader: " + leaderId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return groups;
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
    @Override
    public byte[] getProfileImage(String volunteerId) throws SQLException {
        String sql = "SELECT profileimg FROM volunteers WHERE volunteer_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, volunteerId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getBytes("profileimg");
            }
        }
        return null;
    }
    @Override
    public boolean updateProfileImage(String volunteerId, byte[] imageBytes) throws SQLException {
        String sql = "UPDATE volunteers SET profileimg = ? WHERE volunteer_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setBytes(1, imageBytes);
            stmt.setString(2, volunteerId);
            return stmt.executeUpdate() > 0;
        }
    }


    public List<Volunteer> getVolunteersByGroupId(String groupId) {
        List<Volunteer> volunteers = new ArrayList<>();

        String sql = "SELECT * FROM volunteers v " +
                "JOIN membership m ON v.volunteer_id = m.volunteer_id " +
                "WHERE m.volunteergrp_id = ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, groupId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Volunteer volunteer = new Volunteer();
                    volunteer.setVolunteer_id(rs.getString("volunteer_id"));
                    volunteer.setFirstName(rs.getString("firstname"));
                    volunteer.setLastName(rs.getString("lastname"));
                    volunteer.setContactNum(rs.getString("contact_num"));
                    volunteer.setHomeAddress(rs.getString("home_address"));

                    Date birthdate = rs.getDate("birthdate");
                    if (birthdate != null) {
                        volunteer.setBirthDate(birthdate.toLocalDate());
                    }

                    Blob imgBlob = rs.getBlob("profileimg");
                    if (imgBlob != null) {
                        volunteer.setVolProfileimg(imgBlob.getBytes(1, (int) imgBlob.length()));
                    }

                    volunteer.setPassword(rs.getString("password"));

                    volunteers.add(volunteer);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // You can log this properly in production
        }

        return volunteers;
    }

}
