package com.queriosity.application.model.dao;

import com.queriosity.application.model.Membership;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface MembershipDAO {
    List<String> getVolunteerNamesByGroup(String groupId) throws SQLException;

    Map<String, byte[]> getVolunteerProfileImagesByGroup(String groupId) throws SQLException;
}
