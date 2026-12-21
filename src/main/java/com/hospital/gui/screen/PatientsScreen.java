package com.hospital.gui.screen;

import com.hospital.gui.Notifier;
import com.hospital.gui.Theme;
import com.hospital.gui.component.DateField;
import com.hospital.gui.component.EmptyStateTable;
import com.hospital.gui.component.FormField;
import com.hospital.gui.component.StyledButton;
import com.hospital.gui.table.AppointmentTableModel;
import com.hospital.gui.table.PatientTableModel;
import com.hospital.model.person.Patient;
import com.hospital.model.person.Permission;
import com.hospital.repository.PatientSearchCriteria;
import com.hospital.service.facade.HospitalFacade;
import com.hospital.validation.PatientValidator;
import com.hospital.validation.ValidationResult;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Patients: search, register, edit, deactivate, details. Member 2. */
public class PatientsScreen extends AbstractScreen {
    private final PatientTableModel model = new PatientTableModel();
    private final EmptyStateTable table = new EmptyStateTable(model, "No patients found.");
    private final JTextField nameField = new JTextField(14);
    private final JTextField idField = new JTextField(8);
    private final JTextField phoneField = new JTextField(10);
    private final JCheckBox activeOnly = new JCheckBox("Active only", true);
    private final StyledButton addButton = StyledButton.primary("Add patient");
    private final StyledButton editButton = StyledButton.secondary("Edit");
    private final StyledButton detailsButton = StyledButton.secondary("Details");
    private final StyledButton deactivateButton = StyledButton.danger("Deactivate");
    private final PatientValidator validator = new PatientValidator();

    public PatientsScreen(HospitalFacade facade, Notifier notifier) {
        super(facade, notifier);
        buildUi();
    }

    @Override public String getTitle() { return "Patients"; }
    @Override public Permission getRequiredPermission() { return Permission.VIEW_PATIENTS; }

    private void buildUi() {
        styleTable(table, PatientTableModel.STATUS_COLUMN);
        javax.swing.table.DefaultTableCellRenderer center = new javax.swing.table.DefaultTableCellRenderer();
        center.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        table.getColumnModel().getColumn(3).setCellRenderer(center);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showDetails();
            }
        });

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        search.setOpaque(false);
        search.add(new FormField("Name", nameField));
        search.add(new FormField("Patient ID", idField));
        search.add(new FormField("Phone", phoneField));
        activeOnly.setOpaque(false);
        activeOnly.setFont(Theme.fontBody());
        search.add(activeOnly);
        StyledButton searchButton = StyledButton.primary("Search");
        StyledButton clearButton = StyledButton.secondary("Clear");
        searchButton.addActionListener(e -> refresh());
        clearButton.addActionListener(e -> {
            nameField.setText("");
            idField.setText("");
            phoneField.setText("");
            activeOnly.setSelected(true);
            refresh();
        });
        nameField.addActionListener(e -> refresh());
        idField.addActionListener(e -> refresh());
        phoneField.addActionListener(e -> refresh());
        search.add(searchButton);
        search.add(clearButton);

        addButton.addActionListener(e -> openForm(null));
        editButton.addActionListener(e -> {
            Patient p = selected();
            if (p != null) openForm(p);
        });
        detailsButton.addActionListener(e -> showDetails());
        deactivateButton.addActionListener(e -> deactivate());

        JPanel top = new JPanel(new BorderLayout(0, Theme.SPACING));
        top.setOpaque(false);
        top.add(header("Patients", "Register, find and update patients"), BorderLayout.NORTH);
        top.add(search, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll(table), BorderLayout.CENTER);
        panel.add(buttonRow(addButton, editButton, detailsButton, deactivateButton), BorderLayout.SOUTH);
        updateButtons();
    }

    @Override
    public void refresh() {
        PatientSearchCriteria criteria = new PatientSearchCriteria()
                .name(blankToNull(nameField.getText()))
                .patientId(blankToNull(idField.getText()))
                .phone(blankToNull(phoneField.getText()))
                .activeOnly(activeOnly.isSelected() ? Boolean.TRUE : null);
        load(() -> facade.searchPatients(criteria), rows -> {
            model.setRows(rows);
            updateButtons();
        });
    }

    private static String blankToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    private Patient selected() {
        return model.getRow(selectedModelRow(table));
    }

    private void updateButtons() {
        Patient p = selected();
        boolean manage = can(Permission.REGISTER_PATIENT);
        addButton.setVisible(manage);
        editButton.setVisible(manage);
        deactivateButton.setVisible(manage);
        editButton.setEnabled(p != null && p.isActive());
        deactivateButton.setEnabled(p != null && p.isActive());
        detailsButton.setEnabled(p != null);
    }

    private void deactivate() {
        Patient p = selected();
        if (p == null) return;
        if (!notifier.confirm("Deactivate " + p.getFullName() + "? Their records are kept, but they cannot book new appointments.")) {
            return;
        }
        perform(() -> facade.deactivatePatient(p), () -> {
            notifier.showSuccess(p.getFullName() + " was deactivated.");
            refresh();
        });
    }

    // ===== add / edit dialog =====

    private void openForm(Patient existing) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(panel),
                existing == null ? "Add patient" : "Edit patient", JDialog.DEFAULT_MODALITY_TYPE);
        JTextField name = new JTextField(existing == null ? "" : existing.getFullName(), 20);
        JTextField phone = new JTextField(existing == null ? "" : existing.getPhone(), 20);
        JTextField address = new JTextField(existing == null ? "" : existing.getAddress(), 20);
        DateField dob = new DateField(existing == null ? LocalDate.now().minusYears(30) : existing.getDateOfBirth());
        JTextField emName = new JTextField(existing == null ? "" : nz(existing.getEmergencyContactName()), 20);
        JTextField emPhone = new JTextField(existing == null ? "" : nz(existing.getEmergencyContactPhone()), 20);
        JTextField allergies = new JTextField(existing == null ? "" : String.join(", ", existing.getAllergies()), 20);

        FormField fName = new FormField("Full name *", name);
        FormField fPhone = new FormField("Phone * (11 digits, starts with 01)", phone);
        FormField fAddress = new FormField("Address", address);
        FormField fDob = new FormField("Date of birth *", dob);
        FormField fEmName = new FormField("Emergency contact name", emName);
        FormField fEmPhone = new FormField("Emergency contact phone", emPhone);
        FormField fAllergies = new FormField("Allergies (comma separated)", allergies);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING, Theme.SPACING_LARGE, 0, Theme.SPACING_LARGE));
        for (FormField f : new FormField[]{fName, fPhone, fAddress, fDob, fEmName, fEmPhone, fAllergies}) {
            form.add(f);
        }

        StyledButton save = StyledButton.primary("Save");
        StyledButton cancel = StyledButton.secondary("Cancel");
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            fName.clearError();
            fPhone.clearError();
            fDob.clearError();
            // Build a COPY so the cached object is not changed when saving fails.
            Patient candidate = new Patient(
                    existing == null ? null : existing.getId(),
                    name.getText().trim(), phone.getText().trim(), address.getText().trim(), dob.getDate(),
                    emName.getText().trim(), emPhone.getText().trim(), parseAllergies(allergies.getText()),
                    existing == null || existing.isActive(),
                    existing == null ? null : existing.getRegisteredAt());
            ValidationResult result = validator.validate(candidate);
            if (!result.isValid()) {
                showErrors(result.getErrors(), fName, fPhone, fDob);
                return;
            }
            perform(() -> {
                if (existing == null) facade.registerPatient(candidate);
                else facade.updatePatient(candidate);
            }, () -> {
                dialog.dispose();
                notifier.showSuccess(existing == null ? "Patient registered." : "Patient updated.");
                refresh();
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

    /** Shows each message under the field it belongs to (by keyword), the rest under the name field. */
    private static void showErrors(List<String> messages, FormField name, FormField phone, FormField dob) {
        StringBuilder nameErrors = new StringBuilder();
        for (String m : messages) {
            String lower = m.toLowerCase();
            if (lower.contains("phone")) phone.setError(m);
            else if (lower.contains("birth") || lower.contains("future")) dob.setError(m);
            else nameErrors.append(nameErrors.length() > 0 ? " " : "").append(m);
        }
        if (nameErrors.length() > 0) name.setError(nameErrors.toString());
    }

    private static List<String> parseAllergies(String text) {
        List<String> list = new ArrayList<>();
        for (String part : text.split(",")) {
            if (!part.trim().isEmpty()) list.add(part.trim());
        }
        return list;
    }

    private static String nz(String s) { return s == null ? "" : s; }

    // ===== details dialog =====

    private void showDetails() {
        Patient p = selected();
        if (p == null) return;
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(panel), "Patient " + p.getId(),
                JDialog.DEFAULT_MODALITY_TYPE);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Info", infoTab(p));

        AppointmentTableModel apptModel = new AppointmentTableModel();
        EmptyStateTable apptTable = new EmptyStateTable(apptModel, "This patient has no appointments yet.");
        styleTable(apptTable, AppointmentTableModel.STATUS_COLUMN);
        tabs.addTab("Appointments", scroll(apptTable));
        // TODO(Member 3): replace these two placeholders when MedicalRecordService and BillingService are merged.
        tabs.addTab("Medical history", placeholder("Medical history will appear here when the clinical module is connected."));
        tabs.addTab("Invoices", placeholder("Invoices will appear here when the billing module is connected."));

        load(() -> facade.getPatientAppointments(p), apptModel::setRows);

        StyledButton close = StyledButton.secondary("Close");
        close.addActionListener(e -> dialog.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(close);
        dialog.getContentPane().add(tabs, BorderLayout.CENTER);
        dialog.getContentPane().add(south, BorderLayout.SOUTH);
        dialog.setPreferredSize(new Dimension(720, 420));
        dialog.pack();
        dialog.setLocationRelativeTo(panel);
        dialog.setVisible(true);
    }

    private JComponent infoTab(Patient p) {
        JPanel grid = new JPanel(new GridLayout(0, 2, Theme.SPACING, Theme.SPACING_SMALL));
        grid.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING_LARGE, Theme.SPACING_LARGE,
                Theme.SPACING_LARGE, Theme.SPACING_LARGE));
        addRow(grid, "Patient ID", p.getId());
        addRow(grid, "Full name", p.getFullName());
        addRow(grid, "Phone", p.getPhone());
        addRow(grid, "Address", p.getAddress());
        addRow(grid, "Date of birth", p.getDateOfBirth() + " (age " + p.getAge() + ")");
        addRow(grid, "Emergency contact", nz(p.getEmergencyContactName()) + " " + nz(p.getEmergencyContactPhone()));
        addRow(grid, "Allergies", p.getAllergies().isEmpty() ? "None recorded" : String.join(", ", p.getAllergies()));
        addRow(grid, "Status", p.isActive() ? "Active" : "Inactive");
        addRow(grid, "Registered", p.getRegisteredAt() == null ? "" : p.getRegisteredAt().toString().replace('T', ' '));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(grid, BorderLayout.NORTH);
        return wrap;
    }

    private static void addRow(JPanel grid, String label, String value) {
        JLabel l = new JLabel(label);
        l.setFont(Theme.fontSmall());
        l.setForeground(Theme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(Theme.fontBody());
        grid.add(l);
        grid.add(v);
    }

    private static JComponent placeholder(String text) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(Theme.fontBody());
        label.setForeground(Theme.MUTED);
        return label;
    }
}
