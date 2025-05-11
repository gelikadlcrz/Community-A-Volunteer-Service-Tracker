package com.queriosity.application.model.dao.impl;

import com.mysql.cj.jdbc.CallableStatement;
import com.queriosity.application.model.ServiceType;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.Service;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServicesDAOImpl implements ServicesDAO {

    private Connection connection;

    public ServicesDAOImpl() {}

    public ServicesDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Service getService(String serviceID) {
        return null;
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
            statement.setDate(4, java.sql.Date.valueOf(service.getEndDate()));
            statement.setString(5, service.getLocation());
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

    public List<String> getAllServiceParticipants(String service_id) {
        List<String> serviceParticipants = new ArrayList<>();
        String sql = "SELECT CONCAT(firstname, ' ', lastname) AS full_name FROM volunteers JOIN participation_records USING (volunteer_id) JOIN services USING (service_id) WHERE service_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, service_id);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String serviceparticipant = rs.getString("full_name");
                serviceParticipants.add(serviceparticipant);
            }
        } catch (SQLException sqle) {
            sqle.printStackTrace();
        }

        return serviceParticipants;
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
        String sql = "INSERT INTO participation_records (volunteer_id, service_id) VALUES (?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, volunteerId);
            ps.setString(2, serviceId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            if (e.getSQLState().equals("23505")) { // Unique constraint violation (already participating)
                return false;
            }
            throw e;
        }
    }

    public boolean removeVolunteerFromService(String volunteerId, String serviceId) throws SQLException {
        String sql = "DELETE FROM participation_records WHERE volunteer_id = ? AND service_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, volunteerId);
            ps.setString(2, serviceId);
            int affectedRows = ps.executeUpdate();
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
            // Handle exception (log it or wrap in a custom exception)
            throw new RuntimeException("Error counting participants for service " + serviceId, e);
        }

        return 0;
    }
}


