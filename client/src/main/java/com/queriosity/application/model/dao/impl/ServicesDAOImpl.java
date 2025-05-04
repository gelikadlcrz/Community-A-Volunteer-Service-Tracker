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
    public List<Service> getAllServices() {
        return List.of();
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
