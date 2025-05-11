package com.queriosity.application.model;

import java.time.LocalDate;

public class Service {
    private String service_id;
    private String serviceName;
    private String serviceType;
    private String location;
    private String group_id;
    private String service_status;
    private LocalDate startDate;
    private LocalDate endDate;
    // TODO add volgroup id variable getters setters

    public Service() {}

    public Service(String service_id, String serviceName, String serviceType,
                   String location, String group_id, String service_status,
                   LocalDate startDate, LocalDate endDate) {
        this.service_id = service_id;
        this.serviceName = serviceName;
        this.serviceType = serviceType;
        this.location = location;
        this.group_id = group_id;
        this.service_status = service_status;
        this.startDate = startDate;
        this.endDate = endDate;
    }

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

    public String getGroup_id() {return group_id;}

    public void setGroup_id(String group_id) {this.group_id = group_id;}

    public String getService_status() {return service_status;}

    public void setService_status(String service_status) {this.service_status = service_status;}

    @Override
    public String toString() {
        return serviceName;
    }

}
