package com.hospital.gui.screen;

import com.hospital.event.Observer;
import com.hospital.event.QueueEvent;
import com.hospital.gui.Notifier;
import com.hospital.gui.Theme;
import com.hospital.gui.component.EmptyStateTable;
import com.hospital.gui.component.FormField;
import com.hospital.gui.component.StyledButton;
import com.hospital.gui.table.QueueTableModel;
import com.hospital.model.person.Doctor;
import com.hospital.model.person.Permission;
import com.hospital.model.queue.QueueEntry;
import com.hospital.model.queue.QueueStatus;
import com.hospital.service.facade.HospitalFacade;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** The live queue. A doctor sees their own queue and can call the next patient. Member 2. */
public class QueueScreen extends AbstractScreen {
    private final QueueTableModel model = new QueueTableModel();
    private final EmptyStateTable table = new EmptyStateTable(model, "No patients in the queue.");
    private final JComboBox<Object> doctorBox = new JComboBox<>();
    private final JLabel waitingValue = new JLabel("0");
    private final JLabel consultValue = new JLabel("0");
    private final JLabel avgValue = new JLabel("0 min");
    private final StyledButton callNext = StyledButton.primary("Call next patient");
    private final StyledButton noResponse = StyledButton.danger("No response");
    private boolean loading;

    private static final String ALL = "All doctors";

    public QueueScreen(HospitalFacade facade, Notifier notifier) {
        super(facade, notifier);
        buildUi();
        Observer<QueueEvent> observer = event -> SwingUtilities.invokeLater(this::reload);
        facade.addQueueObserver(observer);
    }

    @Override public String getTitle() { return "Queue"; }
    @Override public Permission getRequiredPermission() { return Permission.VIEW_QUEUE; }

    private void buildUi() {
        styleTable(table, QueueTableModel.STATUS_COLUMN);
        table.setAutoCreateRowSorter(false); // the queue order is decided by the service, not by the user
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        doctorBox.addActionListener(e -> {
            if (!loading) reload();
        });
        callNext.addActionListener(e -> callNextPatient());
        noResponse.addActionListener(e -> reportNoResponse());
        StyledButton refreshButton = StyledButton.secondary("Refresh");
        refreshButton.addActionListener(e -> reload());

        JPanel cards = new JPanel(new GridLayout(1, 3, Theme.SPACING, 0));
        cards.setOpaque(false);
        cards.add(card("Waiting", waitingValue));
        cards.add(card("In consultation", consultValue));
        cards.add(card("Average wait", avgValue));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        filter.setOpaque(false);
        filter.add(new FormField("Doctor", doctorBox));

        JPanel top = new JPanel(new BorderLayout(0, Theme.SPACING));
        top.setOpaque(false);
        JPanel head = new JPanel(new BorderLayout(0, Theme.SPACING));
        head.setOpaque(false);
        head.add(header("Queue", "Patients who have checked in, in calling order"), BorderLayout.NORTH);
        head.add(cards, BorderLayout.CENTER);
        top.add(head, BorderLayout.NORTH);
        top.add(filter, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll(table), BorderLayout.CENTER);
        panel.add(buttonRow(callNext, noResponse, refreshButton), BorderLayout.SOUTH);
        updateButtons();
    }

    private JPanel card(String title, JLabel value) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Theme.SURFACE);
        c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(Theme.SPACING, Theme.SPACING, Theme.SPACING, Theme.SPACING)));
        JLabel t = new JLabel(title);
        t.setFont(Theme.fontSmall());
        t.setForeground(Theme.MUTED);
        value.setFont(Theme.fontTitle());
        value.setForeground(Theme.NAVY);
        c.add(t, BorderLayout.NORTH);
        c.add(value, BorderLayout.CENTER);
        return c;
    }

    private boolean isDoctorUser() {
        return facade.getSession() != null && facade.getSession().getUser() instanceof Doctor;
    }

    @Override
    public void refresh() {
        if (isDoctorUser()) {
            loading = true;
            doctorBox.removeAllItems();
            doctorBox.addItem(new DoctorItem((Doctor) facade.getSession().getUser()));
            doctorBox.setEnabled(false);
            loading = false;
            reload();
            return;
        }
        load(() -> facade.getActiveDoctors(), doctors -> {
            loading = true;
            Object keep = doctorBox.getSelectedItem();
            doctorBox.setEnabled(true);
            doctorBox.removeAllItems();
            doctorBox.addItem(ALL);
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

    private static final class DoctorItem {
        final Doctor doctor;
        DoctorItem(Doctor doctor) { this.doctor = doctor; }
        @Override public String toString() { return "Dr. " + doctor.getFullName(); }
    }

    private Doctor chosenDoctor() {
        Object o = doctorBox.getSelectedItem();
        return o instanceof DoctorItem ? ((DoctorItem) o).doctor : null;
    }

    private void reload() {
        if (loading) return;
        Doctor doctor = chosenDoctor();
        load(() -> {
            if (doctor != null) return facade.getQueue(doctor);
            return facade.getAllWaiting();
        }, rows -> {
            model.setRows(rows);
            updateSummary(rows);
            updateButtons();
        });
    }

    private void updateSummary(List<QueueEntry> rows) {
        int waiting = 0;
        int consulting = 0;
        long waitTotal = 0;
        for (QueueEntry e : rows) {
            if (e.getStatus() == QueueStatus.WAITING) {
                waiting++;
                waitTotal += e.getWaitMinutes();
            } else if (e.getStatus() == QueueStatus.IN_CONSULTATION) {
                consulting++;
            }
        }
        waitingValue.setText(String.valueOf(waiting));
        consultValue.setText(String.valueOf(consulting));
        avgValue.setText((waiting == 0 ? 0 : waitTotal / waiting) + " min");
    }

    private QueueEntry selected() { return model.getRow(selectedModelRow(table)); }

    private void updateButtons() {
        callNext.setVisible(isDoctorUser() && can(Permission.CONSULT_PATIENT));
        noResponse.setVisible(can(Permission.MANAGE_QUEUE) || (isDoctorUser() && can(Permission.CONSULT_PATIENT)));
        QueueEntry e = selected();
        noResponse.setEnabled(e != null && e.getStatus() == QueueStatus.CALLED);
    }

    private void callNextPatient() {
        load(() -> facade.callNextPatient(), result -> {
            if (result.isPresent()) {
                notifier.showSuccess("Next patient: " + result.get().getAppointment().getPatient().getFullName()
                        + " (token " + result.get().getToken() + ")");
            } else {
                notifier.showSuccess("No patients are waiting.");
            }
            reload();
        });
    }

    private void reportNoResponse() {
        QueueEntry e = selected();
        if (e == null) return;
        if (!notifier.confirm("The patient " + e.getAppointment().getPatient().getFullName()
                + " did not respond? They go back to the end of the queue. After 3 missed calls they are marked as no-show.")) return;
        perform(() -> facade.reportNoResponse(e), this::reload);
    }
}
