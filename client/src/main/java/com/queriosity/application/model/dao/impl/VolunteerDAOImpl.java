package com.queriosity.application.model.dao.impl;

import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.Volunteer;
import javafx.scene.control.Alert;

import java.sql.*;

import java.time.LocalDate;
import java.util.List;

public class VolunteerDAOImpl implements VolunteerDAO {

    private Connection con;
    public VolunteerDAOImpl() {

    }

    public  VolunteerDAOImpl(Connection connection) {
        con = connection;
    }
    @Override
    public Volunteer getVolunteer(String volunteerID) {
        return null;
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
     * @param vol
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

    @Override
    public boolean isAVolunteer(String contact) {
        try {

            String query = "SELECT contact_num FROM volunteers WHERE contact_num = ?";
            PreparedStatement stmt = con.prepareStatement(query);
            stmt.setString(1, contact);
            ResultSet rs = stmt.executeQuery();

            rs.next();
            String fetchedContact = rs.getString(1);
            rs.close();

            return contact.equals(fetchedContact);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
