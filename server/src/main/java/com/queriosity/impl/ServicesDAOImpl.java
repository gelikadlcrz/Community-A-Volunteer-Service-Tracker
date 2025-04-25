package com.queriosity.impl;

import dao.ServicesDAO;
import model.Service;

import java.util.List;

public class ServicesDAOImpl implements ServicesDAO {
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
