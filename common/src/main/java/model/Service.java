package model;

import dao.ServicesDAO;

import java.time.LocalDate;
import java.util.List;

public class Service implements ServicesDAO {
    private String service_id;
    private String serviceName;
    private String serviceType;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;

    public Service() {}

    public String getService_id() {
        return service_id;
    }

    public void setService_id(String service_id) {
        this.service_id = service_id;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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
