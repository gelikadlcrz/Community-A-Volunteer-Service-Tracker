package com.queriosity.application.model.dao;

import com.queriosity.application.model.VolunteerGroup;

import java.rmi.Remote;
import java.util.List;

public interface VolunteerGroupDAO extends Remote {
    VolunteerGroup getVolunteerGroup(String volunteerGrpID);

    List<VolunteerGroup> getAllVolunteerGroups();

    List<VolunteerGroup> searchVolunteerGroups();

    void createVolGroup(String groupName, String serviceTypeId, String creatorVolunteerId);
}

