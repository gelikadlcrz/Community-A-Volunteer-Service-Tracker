package com.queriosity.application.model.dao.impl;

import com.queriosity.application.model.dao.ServicesDAO;
import com.queriosity.application.model.Service;

import java.sql.Connection;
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
}
