package com.queriosity.application.model;




public class Membership {
    private String volunteerId;
    private String volunteerGroupId;
    private String membershipStatus;

    public Membership() {}

    public Membership(String volunteerId, String volunteerGroupId, String membershipStatus) {
        this.volunteerId = volunteerId;
        this.volunteerGroupId = volunteerGroupId;
        this.membershipStatus = membershipStatus;
    }

    public String getVolunteerId() {
        return volunteerId;
    }

    public void setVolunteerId(String volunteerId) {
        this.volunteerId = volunteerId;
    }

    public String getVolunteerGroupId() {
        return volunteerGroupId;
    }

    public void setVolunteerGroupId(String volunteerGroupId) {
        this.volunteerGroupId = volunteerGroupId;
    }

    public String getMembershipStatus() {
        return membershipStatus;
    }

    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }

    @Override
    public String toString() {
        return "Membership{" +
                "volunteerId='" + volunteerId + '\'' +
                ", volunteerGroupId='" + volunteerGroupId + '\'' +
                ", membershipStatus='" + membershipStatus + '\'' +
                '}';
    }
}
