package com.queriosity.application.model.dao;

import com.queriosity.application.model.Service;

import java.rmi.Remote;
import java.util.List;

public interface ServicesDAO extends Remote {
    Service getService(String serviceID);

    List<Service> getAllServices();

    List<Service> getAllServicesByType(String serviceType);

    List<Service> searchServices();

    List<Service> getAllServicesByGroup(String groupId) throws Exception;
}

