package com.hospital.gui.screen;

import com.hospital.gui.ErrorHandler;
import com.hospital.gui.Notifier;
import com.hospital.gui.Theme;
import com.hospital.gui.component.StyledButton;
import com.hospital.gui.table.StatusCellRenderer;
import com.hospital.model.person.Permission;
import com.hospital.service.facade.HospitalFacade;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.TableColumn;

/**
 * Shared base of the Member 2 screens: header, table styling, background work and error handling.
 * The screens only talk to the facade (never to repositories or files).
 */
public abstract class AbstractScreen implements Screen {
    /** Work that returns a value and may throw. Runs off the EDT. */
    protected interface Work<T> { T run() throws Exception; }

    /** Work that returns nothing and may throw. Runs off the EDT. */
    protected interface VoidWork { void run() throws Exception; }

    protected final HospitalFacade facade;
    protected final Notifier notifier;
    protected final ErrorHandler errors;
    protected final JPanel panel = new JPanel(new BorderLayout(0, Theme.SPACING));

    protected AbstractScreen(HospitalFacade facade, Notifier notifier) {
        this.facade = facade;
        this.notifier = notifier;
        this.errors = new ErrorHandler(notifier);
        panel.setBackground(Theme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(Theme.SPACING_LARGE, Theme.SPACING_LARGE,
                Theme.SPACING_LARGE, Theme.SPACING_LARGE));
    }

    @Override public JPanel getPanel() { return panel; }

    /** The GUI only hides buttons. The services check the permission again. */
    protected boolean can(Permission permission) {
        return facade.getSession() != null && facade.getSession().can(permission);
    }

    protected JPanel header(String title, String subtitle) {
        JPanel box = new JPanel(new BorderLayout());
        box.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(Theme.fontTitle());
        t.setForeground(Theme.NAVY);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.fontBody());
        s.setForeground(Theme.MUTED);
        box.add(t, BorderLayout.NORTH);
        box.add(s, BorderLayout.CENTER);
        return box;
    }

    protected JPanel buttonRow(Component... parts) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACING_SMALL, 0));
        row.setOpaque(false);
        for (Component c : parts) {
            row.add(c);
        }
        return row;
    }

    protected StyledButton button(String text, StyledButton.Kind kind) {
        return new StyledButton(text, kind);
    }

    protected JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Theme.SURFACE);
        return sp;
    }

    /** Applies the shared look to a table. statusColumn = -1 for none. */
    protected void styleTable(JTable table, int statusColumn) {
        table.setFont(Theme.fontBody());
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(new java.awt.Color(0xD6EFEE));
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(Theme.fontBold());
        table.getTableHeader().setReorderingAllowed(false);
        if (statusColumn >= 0) {
            TableColumn column = table.getColumnModel().getColumn(statusColumn);
            column.setCellRenderer(new StatusCellRenderer());
        }
    }

    /** Selected model row index, or -1. */
    protected int selectedModelRow(JTable table) {
        int view = table.getSelectedRow();
        return view < 0 ? -1 : table.convertRowIndexToModel(view);
    }

    /** Runs work off the EDT, then calls onSuccess on the EDT. Errors go to the ErrorHandler. */
    protected <T> void load(Work<T> work, Consumer<T> onSuccess) {
        busy(true);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.run(); }
            @Override protected void done() {
                busy(false);
                try {
                    onSuccess.accept(get());
                } catch (java.util.concurrent.ExecutionException e) {
                    errors.handle(panel, asException(e.getCause()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    /** Runs a change (save/delete) off the EDT, then calls onSuccess on the EDT. */
    protected void perform(VoidWork work, Runnable onSuccess) {
        load(() -> { work.run(); return Boolean.TRUE; }, ok -> onSuccess.run());
    }

    private void busy(boolean on) {
        panel.setCursor(Cursor.getPredefinedCursor(on ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private static Exception asException(Throwable t) {
        return t instanceof Exception ? (Exception) t : new RuntimeException(t);
    }

    protected void onEdt(Runnable r) {
        SwingUtilities.invokeLater(r);
    }
}
