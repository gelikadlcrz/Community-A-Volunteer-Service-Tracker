package com.queriosity.application.model.dao.impl;

import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.Volunteer;
import java.sql.*;

import java.util.List;

public class VolunteerDAOImpl implements VolunteerDAO {

    private Connection con;
    public VolunteerDAOImpl() {

    }

    private  VolunteerDAOImpl(Connection connection) {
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
                INSERT INTO volunteers ()
                
                """;
    }

    @Override
    public boolean isAVolunteer(Volunteer vol, String password) {
        return false;
    }
}
