package com.queriosity.application.model.dao.impl;


import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.VolunteerGroup;

import java.sql.*;
import java.util.List;

public class VolunteerGroupDAOImpl implements VolunteerGroupDAO {
    private Connection connection;

    public VolunteerGroupDAOImpl() {}

    public VolunteerGroupDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public VolunteerGroup getVolunteerGroup(String volunteerGrpID) {
        return null;
    }

    @Override
    public List<VolunteerGroup> getAllVolunteerGroups() {
        return List.of();
    }

    @Override
    public List<VolunteerGroup> searchVolunteerGroups() {
        return List.of();
    }

    @Override
    public void createVolGroup(String groupName, String serviceTypeId, String creatorVolunteerId){
        if (groupName == null || groupName.trim().isEmpty()) {
            throw new IllegalArgumentException("Group name cannot be empty");
        }

        String newGroupId = generateNewGroupId();

        String sql = "INSERT INTO volunteer_groups (volunteergrp_id, volunteergrp_name, servicetype_id, group_lead, grpprofileimg, grpheader) \n" +
                "VALUES(?, ?, ?, ?, ?, ?)";

        try{
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setString(1, newGroupId);
            ps.setString(2, groupName);
            ps.setString(3, serviceTypeId);
            ps.setString(4, creatorVolunteerId);
            //code for adding images

            int affectedrows = ps.executeUpdate();
            if(affectedrows == 0){
                throw new SQLException("Creating group failed, no rows affected");
            }
            System.out.println("Group " + groupName + " successfully created!");

        }catch (Exception e){
            e.printStackTrace();
        }
    }

    public String generateNewGroupId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(volunteergrp_id,2) AS UNSIGNED)) FROM volunteer_groups";

        try{
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql);

            if(rs.next()){
                int maxId = rs.getInt(1);
                if(!rs.wasNull()){
                    maxId++;
                    return "g" + maxId;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "g1";
    }


}

