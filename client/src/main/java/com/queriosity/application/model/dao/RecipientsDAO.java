package com.queriosity.application.model.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface RecipientsDAO {
    List<String> getVolunteerIdsFromParticipationRecords() throws SQLException;
    List<String> getVolunteerNamesFromParticipationRecords() throws SQLException;
    List<String> getVolunteerIdsForService(String serviceId) throws SQLException;
    List<String> getVolunteerNamesForService(String serviceId) throws SQLException;
    Map<String, byte[]> getVolunteerProfileImagesForService(String serviceId) throws SQLException;
    List<String> getRecipientNames(String serviceId);
}