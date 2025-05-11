package com.queriosity.application.model.dao.impl;

import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.Volunteer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VolunteerDAOImpl implements VolunteerDAO {
    private Connection connection;

    public VolunteerDAOImpl() {}

    public VolunteerDAOImpl(Connection connection) {
        this.connection = connection;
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

    @Override
    public List<Volunteer> getVolunteersOfService() {
        List<Volunteer> volunteers = new ArrayList<>();


        return volunteers;
    }
    public String getGroupLeaderId(String groupId) throws SQLException {
        String sql = "SELECT group_lead FROM volunteer_groups WHERE volunteergrp_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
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
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, volunteerId);
            stmt.setString(2, groupId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // Returns true if a record exists
            }
        }
    }
}
