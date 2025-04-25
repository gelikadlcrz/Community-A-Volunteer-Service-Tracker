package com.queriosity.dao;

import com.queriosity.model.Service;

import java.util.List;

public interface ServicesDAO {
    Service getService(String serviceID);

    List<Service> getAllServices();

    List<Service> getAllServicesByType(String serviceType);

    List<Service> searchServices();
}

