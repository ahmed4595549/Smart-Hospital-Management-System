package com.hospital.gui.screen;

import com.hospital.gui.Notifier;
import com.hospital.gui.Theme;
import com.hospital.gui.component.DateField;
import com.hospital.gui.component.EmptyStateTable;
import com.hospital.gui.component.FormField;
import com.hospital.gui.component.StyledButton;
import com.hospital.gui.table.AppointmentTableModel;
import com.hospital.model.appointment.Appointment;
import com.hospital.model.appointment.TimeSlot;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Patient;
import com.hospital.model.person.Permission;
import com.hospital.model.queue.Priority;
import com.hospital.repository.PatientSearchCriteria;
import com.hospital.service.facade.HospitalFacade;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Appointments: day or week view, free slots, book, reschedule, cancel, check in. Member 2. */
public class AppointmentsScreen extends AbstractScreen {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final String DAY = "Day";
    private static final String WEEK = "Week";
    private static final String ALL_DOCTORS = "All doctors";

    private final AppointmentTableModel model = new AppointmentTableModel();
    private final EmptyStateTable table = new EmptyStateTable(model, "No appointments for this period.");
    private final DateField dateField = new DateField(LocalDate.now());
    private final JComboBox<Object> doctorBox = new JComboBox<>();
    private final JComboBox<String> viewBox = new JComboBox<>(new String[]{DAY, WEEK});
    private final DefaultListModel<TimeSlot> slotModel = new DefaultListModel<>();
    private final JList<TimeSlot> slotList = new JList<>(slotModel);
    private final JLabel slotHint = new JLabel(" ");
    private final StyledButton bookButton = StyledButton.primary("Book appointment");
    private final StyledButton rescheduleButton = StyledButton.secondary("Reschedule");
    private final StyledButton cancelButton = StyledButton.danger("Cancel appointment");
    private final StyledButton checkInButton = StyledButton.secondary("Check in");
    private boolean loading;

    public AppointmentsScreen(HospitalFacade facade, Notifier notifier) {
        super(facade, notifier);
        buildUi();
    }

    @Override public String getTitle() { return "Appointments"; }
    @Override public Permission getRequiredPermission() { return Permission.VIEW_SCHEDULES; }

    private void buildUi() {
        styleTable(table, AppointmentTableModel.STATUS_COLUMN);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());

        StyledButton prev = StyledButton.secondary("<");
        StyledButton next = StyledButton.secondary(">");
        StyledButton today = StyledButton.secondary("Today");
        prev.getAccessibleContext().setAccessibleName("Previous");
        next.getAccessibleContext().setAccessibleName("Next");
        prev.addActionListener(e -> shift(-1));
        next.addActionListener(e -> shift(1));
        today.addActionListener(e -> dateField.setDate(LocalDate.now()));
        dateField.addChangeListener(e -> reload());
        doctorBox.addActionListener(e -> {
            if (!loading) reload();
        });
        viewBox.addActionListener(e -> reload());

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        bar.setOpaque(false);
        bar.add(prev);
        bar.add(new FormField("Date", dateField));
        bar.add(next);
        bar.add(today);
        bar.add(new FormField("Doctor", doctorBox));
        bar.add(new FormField("View", viewBox));

        JPanel top = new JPanel(new BorderLayout(0, Theme.SPACING));
        top.setOpaque(false);
        top.add(header("Appointments", "Book, move and cancel visits"), BorderLayout.NORTH);
        top.add(bar, BorderLayout.CENTER);

        slotList.setFont(Theme.fontBody());
        slotList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean f) {
                super.getListCellRendererComponent(l, v, i, sel, f);
                TimeSlot s = (TimeSlot) v;
                setText(s.getStart().format(TIME) + " - " + s.getEnd().format(TIME) + (s.isAvailable() ? "   free" : "   booked"));
                if (!sel) setForeground(s.isAvailable() ? Theme.SUCCESS : Theme.MUTED);
                return this;
            }
        });
        slotHint.setFont(Theme.fontSmall());
        slotHint.setForeground(Theme.MUTED);
        JPanel slots = new JPanel(new BorderLayout(0, Theme.SPACING_SMALL));
        slots.setOpaque(false);
        JLabel slotTitle = new JLabel("Time slots");
        slotTitle.setFont(Theme.fontHeading());
        slots.add(slotTitle, BorderLayout.NORTH);
        slots.add(scroll(slotList), BorderLayout.CENTER);
        slots.add(slotHint, BorderLayout.SOUTH);
        slots.setPreferredSize(new Dimension(220, 100));

        bookButton.addActionListener(e -> openBookDialog(null));
        rescheduleButton.addActionListener(e -> reschedule());
        cancelButton.addActionListener(e -> cancel());
        checkInButton.addActionListener(e -> checkIn());

        JPanel center = new JPanel(new BorderLayout(Theme.SPACING, 0));
        center.setOpaque(false);
        center.add(scroll(table), BorderLayout.CENTER);
        center.add(slots, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        panel.add(buttonRow(bookButton, rescheduleButton, cancelButton, checkInButton), BorderLayout.SOUTH);
        updateButtons();
    }

    @Override
    public void refresh() {
        load(() -> facade.getActiveDoctors(), doctors -> {
            loading = true;
            Object keep = doctorBox.getSelectedItem();
            doctorBox.removeAllItems();
            doctorBox.addItem(ALL_DOCTORS);
            for (Doctor d : doctors) doctorBox.addItem(new DoctorItem(d));
            if (keep instanceof DoctorItem) {
                for (int i = 0; i < doctorBox.getItemCount(); i++) {
                    Object o = doctorBox.getItemAt(i);
                    if (o instanceof DoctorItem && ((DoctorItem) o).doctor.getId().equals(((DoctorItem) keep).doctor.getId())) {
                        doctorBox.setSelectedIndex(i);
                    }
                }
            }
            loading = false;
            reload();
        });
    }

    /** Shows a doctor's name and specialty in combo boxes. */
    private static final class DoctorItem {
        final Doctor doctor;
        DoctorItem(Doctor doctor) { this.doctor = doctor; }
        @Override public String toString() { return "Dr. " + doctor.getFullName() + " (" + doctor.getSpecialty() + ")"; }
    }

    private Doctor chosenDoctor() {
        Object o = doctorBox.getSelectedItem();
        return o instanceof DoctorItem ? ((DoctorItem) o).doctor : null;
    }

    private void shift(int direction) {
        dateField.setDate(dateField.getDate().plusDays(WEEK.equals(viewBox.getSelectedItem()) ? 7L * direction : direction));
    }

    private void reload() {
        if (loading) return;
        LocalDate date = dateField.getDate();
        boolean week = WEEK.equals(viewBox.getSelectedItem());
        Doctor doctor = chosenDoctor();
        LocalDate weekStart = date.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        load(() -> {
            if (doctor == null) {
                return week ? facade.getAppointmentsBetween(weekStart, weekStart.plusDays(6))
                            : facade.getAppointmentsBetween(date, date);
            }
            return week ? facade.getWeeklySchedule(doctor, weekStart) : facade.getDoctorSchedule(doctor, date);
        }, rows -> {
            model.setRows(rows);
            updateButtons();
        });
        loadSlots(doctor, date);
    }

    private void loadSlots(Doctor doctor, LocalDate date) {
        slotModel.clear();
        if (doctor == null) {
            slotHint.setText("Choose a doctor to see free time slots.");
            return;
        }
        load(() -> facade.getAvailableSlots(doctor, date), free -> {
            slotModel.clear();
            for (TimeSlot s : free) slotModel.addElement(s);
            slotHint.setText(free.isEmpty() ? "No free slots on this day." : free.size() + " free slot(s).");
        });
    }

    private Appointment selected() { return model.getRow(selectedModelRow(table)); }

    private void updateButtons() {
        Appointment a = selected();
        boolean book = can(Permission.BOOK_APPOINTMENT);
        bookButton.setVisible(book);
        rescheduleButton.setVisible(book);
        cancelButton.setVisible(book);
        checkInButton.setVisible(can(Permission.MANAGE_QUEUE));
        rescheduleButton.setEnabled(a != null && a.canReschedule());
        cancelButton.setEnabled(a != null && a.canCancel());
        checkInButton.setEnabled(a != null && a.canCheckIn());
    }

    // ===== actions =====

    private void cancel() {
        Appointment a = selected();
        if (a == null) return;
        if (!notifier.confirm("Cancel the appointment of " + a.getPatient().getFullName() + " on "
                + a.getDate() + " at " + a.getStartTime().format(TIME) + "? The time slot will become free.")) return;
        perform(() -> facade.cancelAppointment(a), () -> {
            notifier.showSuccess("Appointment cancelled.");
            reload();
        });
    }

    private void checkIn() {
        Appointment a = selected();
        if (a == null) return;
        Priority[] options = Priority.values();
        JComboBox<Priority> box = new JComboBox<>(options);
        box.setSelectedItem(Priority.NORMAL);
        int choice = javax.swing.JOptionPane.showConfirmDialog(panel, new FormField("Priority", box),
                "Check in " + a.getPatient().getFullName(), javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (choice != javax.swing.JOptionPane.OK_OPTION) return;
        Priority priority = (Priority) box.getSelectedItem();
        load(() -> facade.checkInPatient(a, priority), entry -> {
            notifier.showSuccess(a.getPatient().getFullName() + " is checked in. Token: " + entry.getToken());
            reload();
        });
    }

    private void reschedule() {
        Appointment a = selected();
        if (a == null) return;
        openBookDialog(a);
    }

    /** One dialog for both booking (existing == null) and rescheduling. */
    private void openBookDialog(Appointment existing) {
        boolean reschedule = existing != null;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(panel),
                reschedule ? "Reschedule appointment" : "Book appointment", JDialog.DEFAULT_MODALITY_TYPE);

        JTextField patientSearch = new JTextField(14);
        JComboBox<PatientItem> patientBox = new JComboBox<>();
        JComboBox<DoctorItem> dBox = new JComboBox<>();
        DateField date = new DateField(reschedule ? existing.getDate() : dateField.getDate());
        JComboBox<TimeSlot> slotBox = new JComboBox<>();
        JTextField reason = new JTextField(reschedule ? nz(existing.getReason()) : "", 20);
        StyledButton findPatient = StyledButton.secondary("Find");

        FormField fSearch = new FormField("Search patient (name, ID or phone)", patientSearch);
        FormField fPatient = new FormField("Patient *", patientBox);
        FormField fDoctor = new FormField("Doctor *", dBox);
        FormField fDate = new FormField("Date *", date);
        FormField fSlot = new FormField("Free time slot *", slotBox);
        FormField fReason = new FormField("Reason for visit", reason);

        slotBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean f) {
                super.getListCellRendererComponent(l, v, i, sel, f);
                if (v instanceof TimeSlot) {
                    TimeSlot s = (TimeSlot) v;
                    setText(s.getStart().format(TIME) + " - " + s.getEnd().format(TIME));
                }
                return this;
            }
        });

        Runnable reloadSlots = () -> {
            DoctorItem di = (DoctorItem) dBox.getSelectedItem();
            slotBox.removeAllItems();
            if (di == null) return;
            LocalDate d = date.getDate();
            load(() -> facade.getAvailableSlots(di.doctor, d), free -> {
                slotBox.removeAllItems();
                for (TimeSlot s : free) slotBox.addItem(s);
                fSlot.setError(free.isEmpty() ? "No free slots on this day. Try another date." : null);
            });
        };

        findPatient.addActionListener(e -> {
            String text = patientSearch.getText().trim();
            PatientSearchCriteria c = new PatientSearchCriteria().activeOnly(Boolean.TRUE);
            if (text.matches("P-\\d+")) c.patientId(text);
            else if (text.matches("[0-9+ ]{5,}")) c.phone(text);
            else if (!text.isEmpty()) c.name(text);
            load(() -> facade.searchPatients(c), found -> {
                patientBox.removeAllItems();
                for (Patient p : found) patientBox.addItem(new PatientItem(p));
                fPatient.setError(found.isEmpty() ? "No active patient found." : null);
            });
        });
        patientSearch.addActionListener(e -> findPatient.doClick());

        if (reschedule) {
            patientBox.addItem(new PatientItem(existing.getPatient()));
            patientBox.setEnabled(false);
            patientSearch.setEnabled(false);
            findPatient.setEnabled(false);
            dBox.addItem(new DoctorItem(existing.getDoctor()));
            dBox.setEnabled(false);
            reloadSlots.run();
        } else {
            load(() -> facade.getActiveDoctors(), doctors -> {
                for (Doctor d : doctors) dBox.addItem(new DoctorItem(d));
                Doctor pre = chosenDoctor();
                if (pre != null) {
                    for (int i = 0; i < dBox.getItemCount(); i++) {
                        if (dBox.getItemAt(i).doctor.getId().equals(pre.getId())) dBox.setSelectedIndex(i);
                    }
                }
                reloadSlots.run();
            });
            findPatient.doClick();
        }
        dBox.addActionListener(e -> reloadSlots.run());
        date.addChangeListener(e -> reloadSlots.run());

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        searchRow.add(fSearch);
        searchRow.add(findPatient);
        searchRow.setAlignmentX(0f);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING, Theme.SPACING_LARGE, 0, Theme.SPACING_LARGE));
        if (!reschedule) form.add(searchRow);
        form.add(fPatient);
        form.add(fDoctor);
        form.add(fDate);
        form.add(fSlot);
        if (!reschedule) form.add(fReason);

        StyledButton save = StyledButton.primary(reschedule ? "Reschedule" : "Book");
        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            fPatient.clearError();
            fDoctor.clearError();
            fSlot.clearError();
            PatientItem pi = (PatientItem) patientBox.getSelectedItem();
            DoctorItem di = (DoctorItem) dBox.getSelectedItem();
            TimeSlot slot = (TimeSlot) slotBox.getSelectedItem();
            boolean ok = true;
            if (pi == null) { fPatient.setError("Choose a patient."); ok = false; }
            if (di == null) { fDoctor.setError("Choose a doctor."); ok = false; }
            if (slot == null) { fSlot.setError("Choose a free time slot."); ok = false; }
            if (!ok) return;
            LocalDate d = date.getDate();
            LocalTime start = slot.getStart();
            String why = reason.getText().trim();
            perform(() -> {
                if (reschedule) facade.rescheduleAppointment(existing, d, start);
                else facade.bookAppointment(pi.patient, di.doctor, d, start, why);
            }, () -> {
                dialog.dispose();
                notifier.showSuccess(reschedule ? "Appointment rescheduled." : "Appointment booked.");
                dateField.setDate(d);
                reload();
            });
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.SPACING_SMALL, Theme.SPACING));
        buttons.add(cancel);
        buttons.add(save);
        dialog.getContentPane().add(form, BorderLayout.CENTER);
        dialog.getContentPane().add(buttons, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(save);
        dialog.pack();
        dialog.setLocationRelativeTo(panel);
        dialog.setVisible(true);
    }

    private static final class PatientItem {
        final Patient patient;
        PatientItem(Patient patient) { this.patient = patient; }
        @Override public String toString() { return patient.getFullName() + " (" + patient.getId() + ")"; }
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
