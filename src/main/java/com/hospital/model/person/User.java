package com.hospital.model.person;

import java.time.LocalDate;

public abstract class User extends Person {
    private String username;
    private String passwordHash;
    private boolean active;

    protected User(String id, String fullName, String phone, String address, LocalDate dateOfBirth,
                   String username, String passwordHash, boolean active) {
        super(id, fullName, phone, address, dateOfBirth);
        this.username = username;
        this.passwordHash = passwordHash;
        this.active = active;
    }
    public abstract Role getRole();
    public boolean hasPermission(Permission permission) {
        return getRole().getPermissions().contains(permission);
    }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public boolean isActive() { return active; }
    public void deactivate() { this.active = false; }
    public void activate() { this.active = true; }



}
