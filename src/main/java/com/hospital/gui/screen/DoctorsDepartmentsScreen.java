package com.hospital.gui.screen;

import com.hospital.gui.Notifier;
import com.hospital.gui.Theme;
import com.hospital.gui.component.EmptyStateTable;
import com.hospital.gui.component.FormField;
import com.hospital.gui.component.StyledButton;
import com.hospital.gui.component.TimeField;
import com.hospital.gui.table.DepartmentTableModel;
import com.hospital.gui.table.DoctorTableModel;
import com.hospital.model.hospital.Department;
import com.hospital.model.hospital.WorkingSchedule;
import com.hospital.model.hospital.WorkingShift;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Permission;
import com.hospital.service.facade.HospitalFacade;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Departments and doctors (admin). Member 2. */
public class DoctorsDepartmentsScreen extends AbstractScreen {
    private final DepartmentTableModel deptModel = new DepartmentTableModel();
    private final EmptyStateTable deptTable = new EmptyStateTable(deptModel, "No departments yet. Add the first one.");
    private final DoctorTableModel doctorModel = new DoctorTableModel();
    private final EmptyStateTable doctorTable = new EmptyStateTable(doctorModel, "No doctors found.");
    private final JComboBox<Object> filter = new JComboBox<>();
    private final StyledButton renameDept = StyledButton.secondary("Rename");
    private final StyledButton deactivateDept = StyledButton.danger("Deactivate");
    private final StyledButton editDoctor = StyledButton.secondary("Edit");
    private final StyledButton scheduleDoctor = StyledButton.secondary("Schedule");
    private final StyledButton deactivateDoctor = StyledButton.danger("Deactivate");
    private List<Department> departments = new ArrayList<>();
    private boolean loading;

    private static final String ALL = "All departments";

    public DoctorsDepartmentsScreen(HospitalFacade facade, Notifier notifier) {
        super(facade, notifier);
        buildUi();
    }

    @Override public String getTitle() { return "Doctors & Departments"; }
    @Override public Permission getRequiredPermission() { return Permission.MANAGE_DOCTORS; }

    private void buildUi() {
        styleTable(deptTable, DepartmentTableModel.STATUS_COLUMN);
        styleTable(doctorTable, DoctorTableModel.STATUS_COLUMN);
        deptTable.getSelectionModel().addListSelectionListener(e -> updateButtons());
        doctorTable.getSelectionModel().addListSelectionListener(e -> updateButtons());
        filter.addActionListener(e -> {
            if (!loading) loadDoctors();
        });

        StyledButton addDept = StyledButton.primary("Add department");
        addDept.addActionListener(e -> addDepartment());
        renameDept.addActionListener(e -> renameDepartment());
        deactivateDept.addActionListener(e -> deactivateDepartment());
        JPanel deptTab = new JPanel(new BorderLayout(0, Theme.SPACING));
        deptTab.setBackground(Theme.BACKGROUND);
        deptTab.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING, 0, 0, 0));
        deptTab.add(scroll(deptTable), BorderLayout.CENTER);
        deptTab.add(buttonRow(addDept, renameDept, deactivateDept), BorderLayout.SOUTH);

        StyledButton addDoc = StyledButton.primary("Add doctor");
        addDoc.addActionListener(e -> openDoctorForm(null));
        editDoctor.addActionListener(e -> {
            Doctor d = selectedDoctor();
            if (d != null) openDoctorForm(d);
        });
        scheduleDoctor.addActionListener(e -> openSchedule());
        deactivateDoctor.addActionListener(e -> deactivateDoctor());
        JPanel doctorTab = new JPanel(new BorderLayout(0, Theme.SPACING));
        doctorTab.setBackground(Theme.BACKGROUND);
        doctorTab.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING, 0, 0, 0));
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        filterRow.setOpaque(false);
        filterRow.add(new FormField("Department", filter));
        doctorTab.add(filterRow, BorderLayout.NORTH);
        doctorTab.add(scroll(doctorTable), BorderLayout.CENTER);
        doctorTab.add(buttonRow(addDoc, editDoctor, scheduleDoctor, deactivateDoctor), BorderLayout.SOUTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.fontBold());
        tabs.setBackground(Theme.BACKGROUND);
        tabs.addTab("Doctors", doctorTab);
        tabs.addTab("Departments", deptTab);

        panel.add(header("Doctors & Departments", "Manage who works where, and their weekly schedule"), BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);
        updateButtons();
    }

    @Override
    public void refresh() {
        load(() -> facade.getDepartments(), list -> {
            departments = list;
            deptModel.setRows(list);
            loading = true;
            Object keep = filter.getSelectedItem();
            filter.removeAllItems();
            filter.addItem(ALL);
            for (Department d : list) filter.addItem(d);
            filter.setSelectedItem(keep == null ? ALL : keep);
            if (filter.getSelectedItem() == null) filter.setSelectedIndex(0);
            loading = false;
            loadDoctors();
            updateButtons();
        });
    }

    private void loadDoctors() {
        Object item = filter.getSelectedItem();
        load(() -> item instanceof Department ? facade.getDoctorsByDepartment((Department) item) : facade.getDoctors(),
                rows -> {
                    doctorModel.setRows(rows);
                    updateButtons();
                });
    }

    private Department selectedDepartment() { return deptModel.getRow(selectedModelRow(deptTable)); }
    private Doctor selectedDoctor() { return doctorModel.getRow(selectedModelRow(doctorTable)); }

    private void updateButtons() {
        Department dep = selectedDepartment();
        Doctor doc = selectedDoctor();
        renameDept.setEnabled(dep != null && dep.isActive());
        deactivateDept.setEnabled(dep != null && dep.isActive());
        editDoctor.setEnabled(doc != null && doc.isActive());
        scheduleDoctor.setEnabled(doc != null && doc.isActive());
        deactivateDoctor.setEnabled(doc != null && doc.isActive());
    }

    // ===== departments =====

    private String askName(String title, String initial) {
        JTextField field = new JTextField(initial, 20);
        FormField labeled = new FormField("Department name", field);
        int choice = javax.swing.JOptionPane.showConfirmDialog(panel, labeled, title,
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
        return choice == javax.swing.JOptionPane.OK_OPTION ? field.getText().trim() : null;
    }

    private void addDepartment() {
        String name = askName("Add department", "");
        if (name == null) return;
        perform(() -> facade.addDepartment(name), () -> {
            notifier.showSuccess("Department \"" + name + "\" added.");
            refresh();
        });
    }

    private void renameDepartment() {
        Department d = selectedDepartment();
        if (d == null) return;
        String name = askName("Rename department", d.getName());
        if (name == null) return;
        perform(() -> facade.renameDepartment(d, name), () -> {
            notifier.showSuccess("Department renamed.");
            refresh();
        });
    }

    private void deactivateDepartment() {
        Department d = selectedDepartment();
        if (d == null) return;
        if (!notifier.confirm("Deactivate department \"" + d.getName() + "\"?")) return;
        perform(() -> facade.deactivateDepartment(d), () -> {
            notifier.showSuccess("Department deactivated.");
            refresh();
        });
    }

    // ===== doctors =====

    private void deactivateDoctor() {
        Doctor d = selectedDoctor();
        if (d == null) return;
        if (!notifier.confirm("Deactivate " + d.getFullName() + "? They will not receive new appointments.")) return;
        perform(() -> facade.deactivateDoctor(d), () -> {
            notifier.showSuccess(d.getFullName() + " was deactivated.");
            refresh();
        });
    }

    private void openDoctorForm(Doctor existing) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(panel),
                existing == null ? "Add doctor" : "Edit doctor", JDialog.DEFAULT_MODALITY_TYPE);
        JTextField name = new JTextField(existing == null ? "" : existing.getFullName(), 20);
        JTextField phone = new JTextField(existing == null ? "" : existing.getPhone(), 20);
        JTextField username = new JTextField(existing == null ? "" : existing.getUsername(), 20);
        username.setEditable(existing == null);
        JPasswordField password = new JPasswordField(20);
        JTextField specialty = new JTextField(existing == null ? "" : nz(existing.getSpecialty()), 20);
        JTextField fee = new JTextField(existing == null ? "0" : existing.getConsultationFee().toPlainString(), 20);
        JTextField duration = new JTextField(String.valueOf(existing == null
                ? Doctor.DEFAULT_DURATION_MINUTES : existing.getAppointmentDurationMinutes()), 20);
        JComboBox<Department> dept = new JComboBox<>();
        for (Department d : departments) if (d.isActive()) dept.addItem(d);
        if (existing != null && existing.getDepartment() != null) dept.setSelectedItem(existing.getDepartment());

        FormField fName = new FormField("Full name *", name);
        FormField fPhone = new FormField("Phone * (11 digits, starts with 01)", phone);
        FormField fUser = new FormField("Username *", username);
        FormField fPass = new FormField(existing == null ? "Password * (at least 8 characters)" : "Password (cannot be changed here)", password);
        password.setEnabled(existing == null);
        FormField fSpec = new FormField("Specialty *", specialty);
        FormField fDept = new FormField("Department *", dept);
        FormField fFee = new FormField("Consultation fee *", fee);
        FormField fDur = new FormField("Appointment length in minutes *", duration);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING, Theme.SPACING_LARGE, 0, Theme.SPACING_LARGE));
        for (FormField f : new FormField[]{fName, fPhone, fUser, fPass, fSpec, fDept, fFee, fDur}) form.add(f);

        StyledButton save = StyledButton.primary("Save");
        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            for (FormField f : new FormField[]{fName, fPhone, fUser, fPass, fSpec, fDept, fFee, fDur}) f.clearError();
            boolean ok = true;
            if (name.getText().trim().isEmpty()) { fName.setError("Enter the full name."); ok = false; }
            if (!com.hospital.validation.PatientValidator.isValidPhone(phone.getText().trim())) {
                fPhone.setError(com.hospital.validation.PatientValidator.PHONE_MESSAGE); ok = false;
            }
            if (username.getText().trim().isEmpty()) { fUser.setError("Enter a username."); ok = false; }
            char[] pw = password.getPassword();
            if (existing == null && pw.length < 8) { fPass.setError("The password needs at least 8 characters."); ok = false; }
            if (specialty.getText().trim().isEmpty()) { fSpec.setError("Enter the specialty."); ok = false; }
            if (dept.getSelectedItem() == null) { fDept.setError("Choose a department."); ok = false; }
            BigDecimal feeValue = null;
            try {
                feeValue = new BigDecimal(fee.getText().trim());
                if (feeValue.signum() < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) { fFee.setError("Enter a fee of 0 or more, for example 250."); ok = false; }
            int minutes = 0;
            try {
                minutes = Integer.parseInt(duration.getText().trim());
                if (minutes < 5 || minutes > 120) throw new NumberFormatException();
            } catch (NumberFormatException ex) { fDur.setError("Enter 5 to 120 minutes."); ok = false; }
            if (!ok) { java.util.Arrays.fill(pw, '\0'); return; }

            final BigDecimal finalFee = feeValue;
            final int finalMinutes = minutes;
            final Department department = (Department) dept.getSelectedItem();
            // Build a COPY (same id and schedule) so the cached object is untouched if saving fails.
            Doctor candidate = new Doctor(existing == null ? null : existing.getId(), name.getText().trim(),
                    phone.getText().trim(), existing == null ? "" : nz(existing.getAddress()),
                    existing == null ? LocalDate.of(1980, 1, 1) : existing.getDateOfBirth(),
                    username.getText().trim(), existing == null ? "" : existing.getPasswordHash(),
                    existing == null || existing.isActive(),
                    specialty.getText().trim(), finalFee, finalMinutes, department);
            if (existing != null) candidate.setSchedule(existing.getSchedule());
            final String rawPassword = new String(pw);
            java.util.Arrays.fill(pw, '\0');
            perform(() -> {
                if (existing == null) facade.addDoctor(candidate, rawPassword);
                else facade.editDoctor(candidate);
            }, () -> {
                dialog.dispose();
                notifier.showSuccess(existing == null ? "Doctor added. Set their schedule next." : "Doctor updated.");
                loadDoctors();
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

    // ===== schedule =====

    private void openSchedule() {
        Doctor doctor = selectedDoctor();
        if (doctor == null) return;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(panel),
                "Weekly schedule - " + doctor.getFullName(), JDialog.DEFAULT_MODALITY_TYPE);

        // Working copy: day -> list of shifts
        Map<DayOfWeek, List<WorkingShift>> work = new java.util.EnumMap<>(DayOfWeek.class);
        for (Map.Entry<DayOfWeek, List<WorkingShift>> e : doctor.getSchedule().getAllShifts().entrySet()) {
            work.put(e.getKey(), new ArrayList<>(e.getValue()));
        }

        DefaultListModel<String> listModel = new DefaultListModel<>();
        JList<String> list = new JList<>(listModel);
        list.setFont(Theme.fontBody());
        List<Object[]> flat = new ArrayList<>();
        Runnable rebuild = () -> {
            listModel.clear();
            flat.clear();
            for (DayOfWeek day : DayOfWeek.values()) {
                for (WorkingShift s : work.getOrDefault(day, new ArrayList<>())) {
                    listModel.addElement(pretty(day) + "   " + s.getStart() + " - " + s.getEnd());
                    flat.add(new Object[]{day, s});
                }
            }
            if (listModel.isEmpty()) listModel.addElement("No shifts yet. Add one below.");
        };
        rebuild.run();

        JComboBox<DayOfWeek> day = new JComboBox<>(DayOfWeek.values());
        TimeField from = new TimeField(LocalTime.of(9, 0));
        TimeField to = new TimeField(LocalTime.of(13, 0));
        FormField fDay = new FormField("Day", day);
        FormField fFrom = new FormField("From", from);
        FormField fTo = new FormField("To", to);
        StyledButton add = StyledButton.secondary("Add shift");
        StyledButton remove = StyledButton.secondary("Remove selected");
        add.addActionListener(e -> {
            fTo.clearError();
            LocalTime s = from.getTime();
            LocalTime t = to.getTime();
            if (!WorkingShift.isValid(s, t)) {
                fTo.setError("The end time must be after the start time.");
                return;
            }
            DayOfWeek d = (DayOfWeek) day.getSelectedItem();
            List<WorkingShift> shifts = work.computeIfAbsent(d, k -> new ArrayList<>());
            for (WorkingShift other : shifts) {
                if (s.isBefore(other.getEnd()) && other.getStart().isBefore(t)) {
                    fTo.setError("This shift overlaps another shift on the same day.");
                    return;
                }
            }
            shifts.add(new WorkingShift(s, t));
            rebuild.run();
        });
        remove.addActionListener(e -> {
            int i = list.getSelectedIndex();
            if (i < 0 || i >= flat.size()) return;
            work.get((DayOfWeek) flat.get(i)[0]).remove(flat.get(i)[1]);
            rebuild.run();
        });

        JPanel entry = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        entry.add(fDay);
        entry.add(fFrom);
        entry.add(fTo);
        entry.add(add);
        entry.add(remove);

        StyledButton save = StyledButton.primary("Save schedule");
        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            WorkingSchedule schedule = new WorkingSchedule();
            for (Map.Entry<DayOfWeek, List<WorkingShift>> en : work.entrySet()) {
                for (WorkingShift s : en.getValue()) schedule.addShift(en.getKey(), s);
            }
            perform(() -> facade.setDoctorSchedule(doctor, schedule), () -> {
                dialog.dispose();
                notifier.showSuccess("Schedule saved.");
                loadDoctors();
            });
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.SPACING_SMALL, Theme.SPACING));
        buttons.add(cancel);
        buttons.add(save);

        JPanel center = new JPanel(new BorderLayout(0, Theme.SPACING));
        center.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING, Theme.SPACING_LARGE, 0, Theme.SPACING_LARGE));
        center.add(scroll(list), BorderLayout.CENTER);
        center.add(entry, BorderLayout.SOUTH);
        center.setPreferredSize(new java.awt.Dimension(620, 340));
        dialog.getContentPane().add(center, BorderLayout.CENTER);
        dialog.getContentPane().add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(panel);
        dialog.setVisible(true);
    }

    private static String pretty(DayOfWeek d) {
        String n = d.name().toLowerCase();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
