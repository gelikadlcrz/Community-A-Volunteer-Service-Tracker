package com.queriosity.application.model.dao.impl;

import com.mysql.cj.jdbc.CallableStatement;
import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.Service;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    public List<Service> getAllServices() { // TODO Add other fields, CLean code
        List<Service> services = new ArrayList<>();

        try (java.sql.CallableStatement stmt = connection.prepareCall("{CALL GetAllServices()}")) {
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Service service = new Service();
                service.setServiceName(rs.getString("service_name"));
                service.setLocation(rs.getString("location"));
                service.setStartDate(rs.getDate("startdate").toLocalDate());
                service.setService_status(rs.getString("service_status"));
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
    public void createService(Service service) throws SQLException {
        CallableStatement statement = null;
        String procedureCall = "{CALL CreateService(?,?,?,?,?,?,?,?)}";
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
        Service service = new Service();
        service.setService_id(rs.getString("service_id"));
        service.setServiceName(rs.getString("service_name"));
        service.setStartDate(rs.getDate("startdate").toLocalDate());
        service.setEndDate(rs.getDate("enddate").toLocalDate());
        service.setLocation(rs.getString("location"));
        service.setGroup_id(rs.getString("volunteergrp_id"));
        service.setServiceType(rs.getString("servicetype_id"));
        service.setService_status(rs.getString("service_status"));
        return service;
    }
}
