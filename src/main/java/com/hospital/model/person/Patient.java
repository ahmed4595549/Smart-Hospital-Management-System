package com.hospital.model.person;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Patient extends Person {
    private String emergencyContactName;
    private String emergencyContactPhone;
    private List<String> allergies;
    private boolean active;
    private LocalDateTime registeredAt;

    // loading from a file
    public Patient(String id, String fullName, String phone, String address, LocalDate dateOfBirth,
                   String emergencyContactName, String emergencyContactPhone, List<String> allergies,
                   boolean active, LocalDateTime registeredAt) {
        super(id, fullName, phone, address, dateOfBirth);
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactPhone = emergencyContactPhone;
        this.allergies = allergies == null ? new ArrayList<>() : new ArrayList<>(allergies);
        this.active = active;
        this.registeredAt = registeredAt;
    }

    // patient from the form
    public Patient(String fullName, String phone, String address, LocalDate dateOfBirth,
                   String emergencyContactName, String emergencyContactPhone, List<String> allergies) {
        this(null, fullName, phone, address, dateOfBirth, emergencyContactName, emergencyContactPhone,
                allergies, true, null);
    }

    public void updateContactInfo(String phone, String address) {
        this.phone = phone;
        this.address = address;
    }

    public void deactivate() { this.active = false; }
    public void activate() { this.active = true; }

    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String name) { this.emergencyContactName = name; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public void setEmergencyContactPhone(String phone) { this.emergencyContactPhone = phone; }
    public List<String> getAllergies() { return Collections.unmodifiableList(allergies); }
    public void setAllergies(List<String> allergies) {
        this.allergies = allergies == null ? new ArrayList<>() : new ArrayList<>(allergies);
    }
    public boolean isActive() { return active; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
}
