package com.hospital.model.person;

import java.time.LocalDate;

public class Doctor  extends  User{
    public static final int DEFAULT_DURATION_MINUTES = 30;
    private String specialty;
    private BigDecimal consultationFee = BigDecimal.ZERO;
    private int appointmentDurationMinutes = DEFAULT_DURATION_MINUTES;
    private Department department;
    private WorkingSchedule schedule = new WorkingSchedule();//composition
    public Doctor(String id, String fullName, String phone, String address, LocalDate dateOfBirth,
                  String username, String passwordHash, boolean active) {
        super(id, fullName, phone, address, dateOfBirth, username, passwordHash, active);
    }
    public Doctor(String id, String fullName, String phone, String address, LocalDate dateOfBirth,
                  String username, String passwordHash, boolean active,
                  String specialty, BigDecimal consultationFee, int appointmentDurationMinutes,
                  Department department) {
        this(id, fullName, phone, address, dateOfBirth, username, passwordHash, active);
        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.appointmentDurationMinutes = appointmentDurationMinutes;
        this.department = department;
    }
    @Override
    public Role getRole() {
        return Role.DOCTOR;
    }
    public boolean isWorkingAt(DayOfWeek day, LocalTime start, LocalTime end) {
        return schedule.isWithinWorkingHours(day, start, end);
    }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }
    public int getAppointmentDurationMinutes() { return appointmentDurationMinutes; }
    public void setAppointmentDurationMinutes(int minutes) { this.appointmentDurationMinutes = minutes; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public WorkingSchedule getSchedule() { return schedule; }
    public void setSchedule(WorkingSchedule schedule) { this.schedule = schedule; }

}
