package com.queriosity.application.model.dao.impl;

import com.mysql.cj.jdbc.CallableStatement;
import com.queriosity.application.controller.DataBaseConnectionController;
import com.queriosity.application.model.ServiceType;
import com.queriosity.application.model.Volunteer;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.Service;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicesDAOImpl implements ServicesDAO {

    private Connection connection = DataBaseConnectionController.getConnection();

    public ServicesDAOImpl() {}

    public ServicesDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Service getService(String serviceID) {
        return null;
    }

    @Override
    public String getServiceName(String serviceID) {

        String name = null;

        String query = "SELECT service_name FROM services WHERE service_id = ?";
        try {
            PreparedStatement ps = connection.prepareStatement(query);
            ps.setString(1, serviceID);
            ResultSet rs = ps.executeQuery();
            rs.next();
            name = rs.getString(1);
            System.out.println(name);
            rs.close();
        } catch (SQLException e) {

            // service not found
        }
        return name;
    }

    @Override
    public List<Service> getAllServices() {
        List<Service> services = new ArrayList<>();

        try (java.sql.CallableStatement stmt = connection.prepareCall("{CALL GetAllServices()}")) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Service service = instantiateService(rs);
                services.add(service);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return services;
    }

    @Override
    public List<Service> getAllServicesByType(String serviceType) {
        return List.of();
    }

    public List<ServiceType> getAllServiceTypes(){
        List<ServiceType> serviceTypes = new ArrayList<>();
        String query = "SELECT * FROM service_types";

        try (PreparedStatement statement = connection.prepareStatement(query);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                String id = resultSet.getString("servicetype_id");
                String name = resultSet.getString("servicetype_name");
                String description = resultSet.getString("description");


                ServiceType serviceType = new ServiceType(id, name, description);
                serviceTypes.add(serviceType);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch service types", e);
        }

        return serviceTypes;
    }

    @Override
    public List<Service> searchServices() {
        return List.of();
    }

    @Override
    public List<Service> getAllServicesByGroup(String groupId) throws Exception {
        CallableStatement statement = null;
        ResultSet result = null;

        String procedureCall = "{CALL GetServicesByGroupId(?)}";

        try {
            statement = (CallableStatement) connection.prepareCall(procedureCall);
            statement.setString(1, groupId);
            result = statement.executeQuery();

            List<Service> services = new ArrayList<>();

            while (result.next()) {
                Service service = instantiateService(result);
                services.add(service);
            }

            return services;
        } catch (SQLException e) {
            throw new Exception(e.getMessage());
        }
    }

    @Override
    public List<Service> getServiceByStatus(String status) {
        List<Service> services = new ArrayList<>();
        CallableStatement statement = null;
        ResultSet result = null;
        String procedureCall = "{CALL GetServicesByStatus(?)}";

        try {
            statement = (CallableStatement) connection.prepareCall(procedureCall);
            statement.setString(1,status);
            result = statement.executeQuery();

            while (result.next()){
            services.add(instantiateService(result));
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return services;
    }

    @Override
    public List<Service> getServicePerVolunteer(String volId) {
        CallableStatement statement = null;
        List<Service> services = new ArrayList<>();
        ResultSet result = null;
        String procedureCall = "{CALL GetServicePerVolunteer(?)}";
        try {
            statement= (CallableStatement) connection.prepareCall(procedureCall);
            statement.setString(1,volId);
            result = statement.executeQuery();
            while (result.next()){
                services.add(instantiateService(result));
            }

        } catch (SQLException e){
            e.printStackTrace();
        }

        return services;
    }

    @Override
    public void createService(Service service) throws SQLException {
        CallableStatement statement = null;
        String procedureCall = "{CALL CreateService(?,?,?,?,?,?,?,?)}";
        try {
            statement = (CallableStatement) connection.prepareCall(procedureCall);
            statement.setString(1,service.getService_id());
            statement.setString(2,service.getServiceName());
            statement.setDate(3, java.sql.Date.valueOf(service.getStartDate()));

            if (service.getEndDate() == null) {
                statement.setNull(4, java.sql.Types.DATE); // for handling null value
            } else {
                statement.setDate(4, java.sql.Date.valueOf(service.getEndDate()));
            }

            statement.setString(5, service.getLocation());
            statement.setString(6, service.getGroup_id());
            statement.setString(7, service.getServiceType());
            statement.setString(8, service.getService_status());

            statement.execute();
        } catch (SQLException e){
            e.printStackTrace();
        }
    }

    @Override
    public void updateService(Service service) throws SQLException {
        CallableStatement statement = null;
        String procedureCall = "{CALL UpdateService(?,?,?,?,?,?,?,?)}";
        try {
            statement = (CallableStatement) connection.prepareCall(procedureCall);
            statement.setString(1,service.getService_id());
            statement.setString(2,service.getServiceName());
            statement.setDate(3, java.sql.Date.valueOf(service.getStartDate()));

            if (service.getEndDate() == null) {
                statement.setNull(4, java.sql.Types.DATE); // for handling null value
            } else {
                statement.setDate(4, java.sql.Date.valueOf(service.getEndDate()));
            }            statement.setString(5, service.getLocation());

            statement.setString(6, service.getGroup_id());
            statement.setString(7, service.getServiceType());
            statement.setString(8, service.getService_status());
            statement.execute();
        } catch (SQLException e){
            e.printStackTrace();
        }

    }

    private Service instantiateService(ResultSet rs) throws SQLException {
        String id = rs.getString("service_id");
        String name = rs.getString("service_name");
        String type = rs.getString("servicetype_id");
        String location = rs.getString("location");
        String groupId = rs.getString("volunteergrp_id");
        String status = rs.getString("service_status");

        Date sqlStartDate = rs.getDate("startdate");
        Date sqlEndDate = rs.getDate("enddate");

        LocalDate startDate = (sqlStartDate != null) ? sqlStartDate.toLocalDate() : null;
        LocalDate endDate = (sqlEndDate != null) ? sqlEndDate.toLocalDate() : null;

        // Optional: use default strings if values are null
        if (name == null) name = "Unnamed";
        if (type == null) type = "Unknown";
        if (location == null) location = "No location";
        if (status == null) status = "Pending";

        return new Service(id, name, type, location, groupId, status, startDate, endDate);
    }


    @Override
    public boolean createServiceType(String serviceTypeName, String description) {
        String sql = "INSERT INTO service_types (servicetype_id, servicetype_name, description) VALUES (?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Generate a new ID (like t1, t2, etc.)
            String newId = generateNewServiceTypeId();

            statement.setString(1, newId);
            statement.setString(2, serviceTypeName);

            if (description == null || description.trim().isEmpty()) {
                statement.setNull(3, java.sql.Types.VARCHAR);
            } else {
                statement.setString(3, description);
            }

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public String generateNewServiceTypeId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(servicetype_id,2) AS UNSIGNED)) FROM service_types";

        try{
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql);

            if(rs.next()){
                int maxId = rs.getInt(1);
                if(!rs.wasNull()){
                    maxId++;
                    return "t" + maxId;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "t1";
    }

    public List<String> getAllServiceStatuses() {
        List<String> serviceTypes = new ArrayList<>();
        String sql = "SELECT DISTINCT service_status FROM services";

        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String statusOption = rs.getString("service_status");
                serviceTypes.add(statusOption);
            }
        } catch (SQLException sqle) {
            sqle.printStackTrace();
        }

        return serviceTypes;
    }

    public List<Volunteer> getAllServiceParticipants(String service_id) {
        List<Volunteer> serviceVolunteers = new ArrayList<>();
        String sql = "SELECT v.volunteer_id, v.firstname, v.lastname, v.profileimg FROM volunteers v " +
                "JOIN participation_records pr ON v.volunteer_id = pr.volunteer_id " +
                "JOIN services s ON pr.service_id = s.service_id WHERE s.service_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, service_id);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Volunteer volunteer = new Volunteer();
                volunteer.setVolunteer_id(rs.getString("volunteer_id"));
                volunteer.setFirstName(rs.getString("firstname"));
                volunteer.setLastName(rs.getString("lastname"));
                volunteer.setVolProfileimg(rs.getBytes("profileimg"));
                serviceVolunteers.add(volunteer);
            }
        } catch (SQLException sqle) {
            sqle.printStackTrace();
        }
        return serviceVolunteers;
    }

    public List<String> getAllServiceRecipients(String service_id) {
        List<String> serviceRecipients = new ArrayList<>();
        String sql = "SELECT recipient_name FROM recipients JOIN service_details USING (recipient_id) JOIN services USING (service_id) WHERE service_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, service_id);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String serviceRecipient = rs.getString("recipient_name");
                serviceRecipients.add(serviceRecipient);
            }
        } catch (SQLException sqle) {
            sqle.printStackTrace();
        }

        return serviceRecipients;
    }

    public String getMembershipTitle(String participant_id, String service_id) {
        String membershipTitle = null;
        String sql = "SELECT " +
                "CASE " +
                "   WHEN v.volunteer_id = (" +
                "       SELECT vg.group_lead FROM services s " +
                "       JOIN volunteer_groups vg ON s.volunteergrp_id = vg.volunteergrp_id WHERE s.service_id = ?" +
                "   ) THEN 'Leader' " +
                "   ELSE 'Member' " +
                "END AS volunteer_title " +
                "FROM volunteers v WHERE v.volunteer_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, service_id);
            pstmt.setString(2, participant_id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                membershipTitle = rs.getString("volunteer_title");
            }
        } catch (SQLException sqle) {
            sqle.printStackTrace();
        }
        return membershipTitle;
    }

    public String generateNewServiceId() {
        // SQL query to fetch the highest number from service_id
        String sql = "SELECT MAX(CAST(SUBSTRING(service_id, 2) AS UNSIGNED)) AS max_number FROM services";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            int nextIdNumber = 1;

            if (rs.next()) {
                // Fetch the max number from the query result
                int maxNumber = rs.getInt("max_number");
                if (rs.wasNull()) {
                    nextIdNumber = 1;
                } else {
                    // Increment the max number by 1
                    nextIdNumber = maxNumber + 1;
                }
            }
            return "s" + nextIdNumber;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    public boolean addVolunteerToService(String volunteerId, String serviceId) throws SQLException {
        String sql = "{CALL AddVolunteerToService(?, ?)}";

        try (CallableStatement cs = (CallableStatement) connection.prepareCall(sql)) {
            cs.setString(1, volunteerId);
            cs.setString(2, serviceId);

            int affectedRows = cs.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) { // MySQL unique constraint violation
                return false;
            }
            throw e;
        }
    }


    public boolean removeVolunteerFromService(String volunteerId, String serviceId) throws SQLException {
        String sql = "{CALL RemoveVolunteerFromService(?, ?)}";

        try (CallableStatement cs = (CallableStatement) connection.prepareCall(sql)) {
            cs.setString(1, volunteerId);
            cs.setString(2, serviceId);
            int affectedRows = cs.executeUpdate();
            return affectedRows > 0;
        }
    }

    public boolean isVolunteerInService(String volunteerId, String serviceId) throws SQLException {
        String sql = "SELECT 1 FROM participation_records WHERE volunteer_id = ? AND service_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, volunteerId);
            ps.setString(2, serviceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    public int countParticipantsByService(String serviceId) {
        String sql = "SELECT COUNT(volunteer_id) FROM participation_records WHERE service_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, serviceId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error counting participants for service " + serviceId, e);
        }

        return 0;
    }
}


