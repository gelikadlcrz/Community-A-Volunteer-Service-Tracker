package com.queriosity.impl;

import com.queriosity.DataVolunteerManagement;
import com.queriosity.dao.ServicesDAO;
import com.queriosity.model.Service;

import java.sql.Connection;
import java.util.List;

public class ServicesDAOImpl implements ServicesDAO {

    private Connection connection;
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
}
