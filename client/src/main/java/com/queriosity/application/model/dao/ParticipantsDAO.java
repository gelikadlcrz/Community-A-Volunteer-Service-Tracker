package com.queriosity.application.model.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface ParticipantsDAO {
    List<String> getParticipantIdsForService(String serviceId) throws SQLException;
    List<String> getParticipantNamesForService(String serviceId) throws SQLException;
    Map<String, String> getParticipantDetailsForService(String serviceId) throws SQLException;

    Map<String, byte[]> getParticipantImagesForService(String serviceId) throws SQLException;
}