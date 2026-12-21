package com.hospital.model.hospital;

public class Department {
    private String id;
    private String name;
    private boolean active;

    public Department(String id, String name, boolean active) {
        this.id = id;
        this.name = name;
        this.active = active;
    }

    public void rename(String newName) { this.name = newName; }
    public void deactivate() { this.active = false; }
    public void activate() { this.active = true; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public boolean isActive() { return active; }

    @Override
    public String toString() { return name; }
}

