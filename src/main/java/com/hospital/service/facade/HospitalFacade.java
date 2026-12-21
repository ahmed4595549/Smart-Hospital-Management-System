package com.hospital.service.facade;

import com.hospital.exception.*;
import com.hospital.model.person.*;
import com.hospital.model.appointment.*;
import com.hospital.model.billing.*;
import com.hospital.model.clinical.*;
import com.hospital.model.pharmacy.*;
import com.hospital.repository.PatientSearchCriteria;
import com.hospital.service.*;
import com.hospital.model.hospital.*;
import com.hospital.service.report.*;
import com.hospital.service.proxy.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;

public class HospitalFacade {
    private final AuthService authService;
    private final PatientOperations patients;
    private final AppointmentOperations appointments;
    private final BillingOperations billing;
    private final DispensingOperations dispensing;
    private DoctorService doctors;
    private DepartmentService departments;
    private InventoryService inventory;
    private DashboardService dashboard;
    private ReportService reports;
    private Session session;

    public HospitalFacade(AuthService authService, PatientOperations patients, AppointmentOperations appointments, BillingOperations billing, DispensingOperations dispensing) {
        this.authService = Objects.requireNonNull(authService);
        this.patients = Objects.requireNonNull(patients);
        this.appointments = Objects.requireNonNull(appointments);
        this.billing = Objects.requireNonNull(billing);
        this.dispensing = Objects.requireNonNull(dispensing);
    }

    public Session login(String username, String password) throws HospitalException {
        logout();
        session = authService.login(username, password);
        return session;
    }

    public void logout() {
        if (session != null) {
            session.invalidate();
        }
        session = null;
    }

    public Session getSession() {
        return session;
    }

    private Session requireSession() throws UnauthorizedException {
        if (session == null || !session.isValid()) {
            throw new UnauthorizedException("Please sign in first.");
        }
        return session;
    }

    public void registerPatient(Patient patient) throws HospitalException {
        new AuthorizedPatientService(patients, requireSession()).register(patient);
    }

    public void updatePatient(Patient patient) throws HospitalException {
        new AuthorizedPatientService(patients, requireSession()).update(patient);
    }

    public void deactivatePatient(Patient patient) throws HospitalException {
        new AuthorizedPatientService(patients, requireSession()).deactivate(patient);
    }

    public Patient getPatientById(String id) throws HospitalException {
        return new AuthorizedPatientService(patients, requireSession()).getById(id);
    }

    public List<Patient> searchPatients(PatientSearchCriteria criteria) throws HospitalException {
        return new AuthorizedPatientService(patients, requireSession()).search(criteria);
    }

    public Appointment bookAppointment(Patient patient, Doctor doctor, LocalDate date, LocalTime start, String reason) throws HospitalException {
        return new AuthorizedAppointmentService(appointments, requireSession()).book(patient, doctor, date, start, reason);
    }

    public void rescheduleAppointment(Appointment appointment, LocalDate newDate, LocalTime newStart) throws HospitalException {
        new AuthorizedAppointmentService(appointments, requireSession()).reschedule(appointment, newDate, newStart);
    }

    public void cancelAppointment(Appointment appointment) throws HospitalException {
        new AuthorizedAppointmentService(appointments, requireSession()).cancel(appointment);
    }

    public List<TimeSlot> getAvailableSlots(Doctor doctor, LocalDate date) throws HospitalException {
        return new AuthorizedAppointmentService(appointments, requireSession()).getAvailableSlots(doctor, date);
    }

    public List<Appointment> getDoctorSchedule(Doctor doctor, LocalDate date) throws HospitalException {
        return new AuthorizedAppointmentService(appointments, requireSession()).getDoctorSchedule(doctor, date);
    }

    public List<Appointment> getWeeklySchedule(Doctor doctor, LocalDate weekStart) throws HospitalException {
        return new AuthorizedAppointmentService(appointments, requireSession()).getWeeklySchedule(doctor, weekStart);
    }

    public List<Appointment> getAppointmentsBetween(LocalDate from, LocalDate to) throws HospitalException {
        return new AuthorizedAppointmentService(appointments, requireSession()).getAppointmentsBetween(from, to);
    }

    public List<Appointment> getPatientAppointments(Patient patient) throws HospitalException {
        return new AuthorizedAppointmentService(appointments, requireSession()).getAppointmentsFor(patient);
    }

    public Invoice generateInvoice(Consultation consultation) throws HospitalException {
        return new AuthorizedBillingService(billing, requireSession()).generateInvoice(consultation);
    }

    public void addServiceToInvoice(Invoice invoice, String description, BigDecimal price) throws HospitalException {
        new AuthorizedBillingService(billing, requireSession()).addServiceToInvoice(invoice, description, price);
    }

    public void applyDiscount(Invoice invoice, DiscountPolicy policy) throws HospitalException {
        new AuthorizedBillingService(billing, requireSession()).applyDiscount(invoice, policy);
    }

    public Payment recordPayment(PaymentRequest request, Accountant accountant) throws HospitalException {
        return new AuthorizedBillingService(billing, requireSession()).recordPayment(request, accountant);
    }

    public List<Invoice> getInvoicesFor(Patient patient) throws HospitalException {
        return new AuthorizedBillingService(billing, requireSession()).getInvoicesFor(patient);
    }

    public List<Invoice> getUnpaidInvoices() throws HospitalException {
        return new AuthorizedBillingService(billing, requireSession()).getUnpaidInvoices();
    }

    public BigDecimal getRevenue(LocalDate from, LocalDate to) throws HospitalException {
        return new AuthorizedBillingService(billing, requireSession()).getRevenue(from, to);
    }

    public List<Prescription> getOpenPrescriptions() throws HospitalException {
        return new AuthorizedDispensingService(dispensing, requireSession()).getOpenPrescriptions();
    }

    public Map<PrescriptionItem, Integer> getAvailability(Prescription prescription) throws HospitalException {
        return new AuthorizedDispensingService(dispensing, requireSession()).getAvailability(prescription);
    }

    public List<DispenseRecord> dispensePrescription(Prescription prescription, Pharmacist pharmacist) throws HospitalException {
        return new AuthorizedDispensingService(dispensing, requireSession()).dispense(prescription, pharmacist);
    }

    public DispenseRecord dispenseItem(Prescription prescription, PrescriptionItem item, int quantity, Pharmacist pharmacist) throws HospitalException {
        return new AuthorizedDispensingService(dispensing, requireSession()).dispenseItem(prescription, item, quantity, pharmacist);
    }

    public void rejectPrescription(Prescription prescription, String reason) throws HospitalException {
        new AuthorizedDispensingService(dispensing, requireSession()).reject(prescription, reason);
    }

    public Payment recordPayment(PaymentRequest request) throws HospitalException {
        User user = requireSession().getUser();
        if (!(user instanceof Accountant)) {
            throw new UnauthorizedException("Accountant access required.");
        }
        return recordPayment(request, (Accountant) user);
    }

    public List<DispenseRecord> dispensePrescription(Prescription prescription) throws HospitalException {
        User user = requireSession().getUser();
        if (!(user instanceof Pharmacist)) {
            throw new UnauthorizedException("Pharmacist access required.");
        }
        return dispensePrescription(prescription, (Pharmacist) user);
    }

    public HospitalFacade(AuthService authService, PatientOperations patients, AppointmentOperations appointments, BillingOperations billing, DispensingOperations dispensing, DoctorService doctors, DepartmentService departments, InventoryService inventory, DashboardService dashboard, ReportService reports) {
        this(authService, patients, appointments, billing, dispensing);
        this.doctors = Objects.requireNonNull(doctors);
        this.departments = Objects.requireNonNull(departments);
        this.inventory = Objects.requireNonNull(inventory);
        this.dashboard = Objects.requireNonNull(dashboard);
        this.reports = Objects.requireNonNull(reports);
    }

    private <T> T requireService(T service) throws BusinessRuleException {
        if (service == null) {
            throw new BusinessRuleException("This module is not configured.");
        }
        return service;
    }

    private void requireDoctorDirectory() throws UnauthorizedException {
        Session current = requireSession();
        if (!current.can(Permission.MANAGE_DOCTORS) && !current.can(Permission.VIEW_SCHEDULES)) {
            throw new UnauthorizedException("Doctor directory access denied.");
        }
    }

    public void addDoctor(Doctor doctor, String rawPassword) throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        requireService(doctors).addDoctor(doctor, rawPassword);
    }

    public void editDoctor(Doctor doctor) throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        requireService(doctors).editDoctor(doctor);
    }

    public void deactivateDoctor(Doctor doctor) throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        requireService(doctors).deactivateDoctor(doctor);
    }

    public void setDoctorSchedule(Doctor doctor, WorkingSchedule schedule) throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        requireService(doctors).setSchedule(doctor, schedule);
    }

    public List<Doctor> getDoctors() throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        return requireService(doctors).getAllDoctors();
    }

    public List<Doctor> getActiveDoctors() throws HospitalException {
        requireDoctorDirectory();
        return requireService(doctors).getActiveDoctors();
    }

    public List<Doctor> getDoctorsByDepartment(Department department) throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        return requireService(doctors).getDoctorsByDepartment(department);
    }

    public List<Department> getDepartments() throws HospitalException {
        requireSession().require(Permission.MANAGE_DOCTORS);
        return requireService(departments).getAllDepartments();
    }

    public Department addDepartment(String name) throws HospitalException {
        requireSession().require(Permission.MANAGE_DEPARTMENTS);
        return requireService(departments).addDepartment(name);
    }

    public void renameDepartment(Department department, String name) throws HospitalException {
        requireSession().require(Permission.MANAGE_DEPARTMENTS);
        requireService(departments).renameDepartment(department, name);
    }

    public void deactivateDepartment(Department department) throws HospitalException {
        requireSession().require(Permission.MANAGE_DEPARTMENTS);
        requireService(departments).deactivateDepartment(department);
    }

    public void addStock(Medication medication, int quantity) throws HospitalException {
        requireSession().require(Permission.MANAGE_INVENTORY);
        requireService(inventory).addStock(medication, quantity);
    }

    public void setReorderLevel(Medication medication, int level) throws HospitalException {
        requireSession().require(Permission.MANAGE_INVENTORY);
        requireService(inventory).setReorderLevel(medication, level);
    }

    public Medication addMedication(String id, String name, String category, BigDecimal price, int initialQty, int reorderLevel) throws HospitalException {
        requireSession().require(Permission.MANAGE_INVENTORY);
        return requireService(inventory).addMedication(id, name, category, price, initialQty, reorderLevel);
    }

    public List<StockItem> getAllStock() throws HospitalException {
        requireSession().require(Permission.MANAGE_INVENTORY);
        return requireService(inventory).getAllStock();
    }

    public List<StockItem> getLowStockItems() throws HospitalException {
        requireSession().require(Permission.MANAGE_INVENTORY);
        return requireService(inventory).getLowStockItems();
    }

    public DashboardSummary getDashboard(LocalDate date) throws HospitalException {
        requireSession().require(Permission.VIEW_DASHBOARD);
        return requireService(dashboard).getSummary(date);
    }

    public List<DailyStat> getWeeklyStats(LocalDate weekStart) throws HospitalException {
        requireSession().require(Permission.VIEW_DASHBOARD);
        return requireService(dashboard).getWeeklyStats(weekStart);
    }

    public ReportResult runReport(String name, ReportCriteria criteria) throws HospitalException {
        requireSession().require(Permission.VIEW_REPORTS);
        return requireService(reports).run(name, criteria);
    }

    public List<String> getReportNames() throws HospitalException {
        requireSession().require(Permission.VIEW_REPORTS);
        return requireService(reports).getReportNames();
    }
}
