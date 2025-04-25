package com.queriosity.dao;

import com.queriosity.model.VolunteerGroup;

import java.util.List;

public interface VolunteerGroupDAO {
    VolunteerGroup getVolunteerGroup(String volunteerGrpID);

    List<VolunteerGroup> getAllVolunteerGroups();

    List<VolunteerGroup> searchVolunteerGroups();

    void createVolGroup(String groupName, String serviceTypeId, String creatorVolunteerId);
}

