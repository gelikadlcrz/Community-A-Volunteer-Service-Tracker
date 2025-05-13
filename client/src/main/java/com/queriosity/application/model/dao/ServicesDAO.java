package com.queriosity.application.model.dao;

import com.queriosity.application.model.Service;
import com.queriosity.application.model.ServiceType;
import com.queriosity.application.model.Volunteer;

import java.rmi.Remote;
import java.sql.SQLException;
import java.util.List;

public interface ServicesDAO extends Remote {
    Service getService(String serviceID);

    String getServiceName(String serviceID);

    List<Service> getAllServices();

    List<Service> getAllServicesByType(String serviceType);

    List<Service> searchServices();

    List<Service> getAllServicesByGroup(String groupId) throws Exception;

    List<Service> getServiceByStatus(String status);

    List<Service> getServicePerVolunteer(String volId);

    List<String> getAllServiceStatuses();

    List<Volunteer> getAllServiceParticipants(String service_id);

    List<String> getAllServiceRecipients(String service_id);

    String getMembershipTitle(String participant_id, String volunteer_id);

    void createService(Service service) throws SQLException;

    void updateService(Service service) throws SQLException;

    boolean createServiceType(String serviceTypeName, String description);

    List<ServiceType> getAllServiceTypes();
}

