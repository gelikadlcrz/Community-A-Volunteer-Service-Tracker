package com.queriosity.application.model.dao;

import com.queriosity.application.model.VolunteerGroup;

import java.io.InputStream;
import java.rmi.Remote;
import java.sql.SQLException;
import java.util.List;

public interface VolunteerGroupDAO extends Remote {
    VolunteerGroup getVolunteerGroup(String volunteerGrpID);

    List<VolunteerGroup> getAllVolunteerGroups();

    int getTotalMembers(String group_id) throws SQLException;

    List<VolunteerGroup> searchVolunteerGroups();

    List<VolunteerGroup> getVolunteerGroupJoined(String volId);

    List<VolunteerGroup> getAllGroupsLedBy(String volId);

    String createVolGroup(String groupName, String serviceTypeId, String creatorVolunteerId, byte[] profileImageStream, byte[] coverImageStream);


}

