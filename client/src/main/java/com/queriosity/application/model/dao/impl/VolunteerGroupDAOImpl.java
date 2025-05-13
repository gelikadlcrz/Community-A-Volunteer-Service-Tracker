package com.queriosity.application.model.dao.impl;


import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.dao.VolunteerDAO;
import com.queriosity.application.model.dao.VolunteerGroupDAO;
import com.queriosity.application.model.VolunteerGroup;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VolunteerGroupDAOImpl implements VolunteerGroupDAO {
    private Connection connection = DataBaseConnectionController.getConnection();
    private Volunteer volunteer;


    private VolunteerDAOImpl volunteerDAO = new VolunteerDAOImpl(DataBaseConnectionController.getConnection());


    public VolunteerGroupDAOImpl() {}

    public VolunteerGroupDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public VolunteerGroup getVolunteerGroup(String volunteerGrpID) {
        VolunteerGroup group = null;
        String query = "SELECT * FROM volunteer_groups WHERE volunteergrp_id = ?";

        try {
             PreparedStatement stmt = connection.prepareStatement(query);

            stmt.setString(1, volunteerGrpID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String groupId = rs.getString("volunteergrp_id");
                String groupName = rs.getString("volunteergrp_name");
                String groupService = rs.getString("servicetype_id");
                byte[] grpProfileImg = rs.getBytes("grpprofileimg");
                byte[] grpHeader = rs.getBytes("grpheader");
                Volunteer groupLeader = volunteerDAO.getVolunteerById(rs.getString("group_lead"));
                group = new VolunteerGroup(groupId, groupName, groupLeader, groupService, grpProfileImg, grpHeader);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return group;
    }

    public String getServiceType(String serviceID) {

        String name = null;
        String query = "SELECT servicetype_name FROM service_types WHERE servicetype_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, serviceID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                name = rs.getString("servicetype_name");
                System.out.println(name);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return name;
    }

    @Override
    public List<VolunteerGroup> getAllVolunteerGroups() {
        List<VolunteerGroup> groups = new ArrayList<>();
        String query = "SELECT * FROM volunteer_groups";
        try {
             PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String groupId = rs.getString("volunteergrp_id");
                    String groupName = rs.getString("volunteergrp_name");
                    String groupService = rs.getString("servicetype_id");
                    byte[] grpProfileImg = rs.getBytes("grpprofileimg");
                    byte[] grpHeader = rs.getBytes("grpheader");
                    Volunteer groupLeader = volunteerDAO.getVolunteerById(rs.getString("group_lead"));
                    VolunteerGroup group = new VolunteerGroup(groupId, groupName, groupLeader, groupService, grpProfileImg, grpHeader);
                    groups.add(group);

                System.out.println("Fetched " + group.getGroupName());
                }
        }catch (SQLException e) {
            e.printStackTrace();
        }
        return groups;
    }

    @Override
    public int getTotalMembers(String group_id) throws SQLException {
        int totalMembers = 0;

        if (connection == null || connection.isClosed()) {
            throw new SQLException("Database connection is not available");
        }

        String procedureCall = "{CALL getTotalMembers(?)}";

        try (CallableStatement statement = connection.prepareCall(procedureCall)) {
            statement.setString(1, group_id);

            boolean hasResults = statement.execute();

            if (hasResults) {
                try (ResultSet rs = statement.getResultSet()) {
                    if (rs.next()) {
                        totalMembers = rs.getInt(1);
                        System.out.println("Total members: " + totalMembers);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return totalMembers;
    }

    public int getTotalActiveMembers(String group_id) {
        int count = 0;
        try {
            // SQL query to count active members in the specified group
            String query = "SELECT COUNT(*) FROM membership WHERE volunteergrp_id = ? AND membership_status = 'active'";

            // Prepare the statement
            PreparedStatement pstmt = connection.prepareStatement(query);
            pstmt.setString(1, group_id);

            // Execute the query
            ResultSet rs = pstmt.executeQuery();

            // Get the count
            if (rs.next()) {
                count = rs.getInt(1);
            }

            // Close resources
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return count;
    }


    @Override
    public List<VolunteerGroup> searchVolunteerGroups() {
        return List.of();
    }



    @Override
    public String createVolGroup(String groupName, String serviceTypeId, String creatorVolunteerId,
                                 byte[] profileImageBytes, byte[] coverImageBytes) {
        if (groupName == null || groupName.trim().isEmpty()) {
            throw new IllegalArgumentException("Group name cannot be empty");
        }

        String newGroupId = generateNewGroupId();

        try {
            connection.setAutoCommit(false); // Start transaction

            // 1. Call stored procedure to insert group
            String sql = "{CALL AddVolunteerGroup(?, ?, ?, ?, ?, ?)}";
            try (CallableStatement cs = connection.prepareCall(sql)) {
                cs.setString(1, newGroupId);
                cs.setString(2, groupName);
                cs.setString(3, serviceTypeId);
                cs.setString(4, creatorVolunteerId);

                if (profileImageBytes != null) {
                    cs.setBytes(5, profileImageBytes);
                } else {
                    cs.setNull(5, Types.BLOB);
                }

                if (coverImageBytes != null) {
                    cs.setBytes(6, coverImageBytes);
                } else {
                    cs.setNull(6, Types.BLOB);
                }

                int rows = cs.executeUpdate();
                if (rows == 0) throw new SQLException("No group created");
            }

            // 2. Add creator to membership
            if (!addVolunteerToGroup(creatorVolunteerId, newGroupId, "active")) {
                throw new SQLException("Failed to add creator to group membership");
            }

            connection.commit();
            System.out.println("Group " + groupName + " successfully created with creator as member!");
            return newGroupId;

        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
            throw new RuntimeException("Failed to create volunteer group", e);
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Failed to reset auto-commit: " + e.getMessage());
            }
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
    public boolean addVolunteerToGroup(String volunteerId, String groupId, String status) throws SQLException {
        String sql = "{CALL AddVolunteerToGroup(?, ?, ?)}";

        try (CallableStatement cs = connection.prepareCall(sql)) {
            cs.setString(1, volunteerId);
            cs.setString(2, groupId);
            cs.setString(3, status);

            int affectedRows = cs.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) { // MySQL duplicate violation
                return false;
            }
            throw e;
        }
    }
    public boolean removeVolunteerFromGroup(String volunteerId, String groupId) throws SQLException {
        String sql = "{CALL RemoveVolunteerFromGroup(?, ?)}";
        try (CallableStatement cs = connection.prepareCall(sql)) {
            cs.setString(1, volunteerId);
            cs.setString(2, groupId);
            int affectedRows = cs.executeUpdate();
            return affectedRows > 0;
        }
    }
    public boolean updateVolunteerGroup(VolunteerGroup group) {
        String sql = "{CALL UpdateVolunteerGroup(?, ?, ?, ?, ?)}";

        try (CallableStatement stmt = connection.prepareCall(sql)) {
            stmt.setString(1, group.getGroup_id());
            stmt.setString(2, group.getGroupName());
            stmt.setString(3, group.getGroupService());



            // Set the profile image as binary
            if (group.getGrpProfileImg() != null) {
                stmt.setBinaryStream(4, new ByteArrayInputStream(group.getGrpProfileImg()), group.getGrpProfileImg().length);
            } else {
                stmt.setNull(4, java.sql.Types.BLOB);
            }

            // Set the header image as binary
            if (group.getGrpHeader() != null) {
                stmt.setBinaryStream(5, new ByteArrayInputStream(group.getGrpHeader()), group.getGrpHeader().length);
            } else {
                stmt.setNull(5, java.sql.Types.BLOB);
            }

            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public VolunteerGroup getVolunteerGroupById(String groupId) {
        String sql = "SELECT * FROM volunteer_groups WHERE volunteergrp_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {  // 'connection' is the external variable
            stmt.setString(1, groupId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                VolunteerGroup group = new VolunteerGroup();
                group.setGroup_id(rs.getString("volunteergrp_id"));
                group.setGroupName(rs.getString("volunteergrp_name"));
                group.setGroupService(rs.getString("servicetype_id"));

                String leaderId = rs.getString("group_lead");
                if (leaderId != null) {
                    group.setGroupLeader(new Volunteer(leaderId));
                }

                group.setGrpProfileImg(rs.getBytes("grpprofileimg"));
                group.setGrpHeader(rs.getBytes("grpheader"));

                return group;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }







}

