package com.hospital.repository;

public class PatientSearchCriteria {
    private String name;
    private String patientId;
    private String phone;
    private Boolean activeOnly;

    public PatientSearchCriteria() {
    }

    public PatientSearchCriteria(String name, String patientId, String phone, Boolean activeOnly) {
        this.name = name;
        this.patientId = patientId;
        this.phone = phone;
        this.activeOnly = activeOnly;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Boolean getActiveOnly() {
        return activeOnly;
    }

    public void setActiveOnly(Boolean activeOnly) {
        this.activeOnly = activeOnly;
    }
}
