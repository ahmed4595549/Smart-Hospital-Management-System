package com.hospital.gui;

import com.hospital.gui.screen.LoginScreen;
import com.hospital.gui.screen.Screen;
import com.hospital.service.facade.HospitalFacade;
import com.hospital.service.Session;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final CardLayout screenCards = new CardLayout();
    private final JPanel content = new JPanel(screenCards);
    private final List<Screen> screens;
    private final NavigationMenu navigation;
    private final JLabel account = new JLabel();
    private final HospitalFacade facade;

    public MainFrame(HospitalFacade facade, List<Screen> screens) {
        super("Smart Hospital Management System");
        this.screens = new ArrayList<>(screens);
        this.facade = java.util.Objects.requireNonNull(facade);
        navigation = new NavigationMenu(this::showScreen);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        JPanel workspace = new JPanel(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        account.setFont(Theme.fontBold());
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        header.add(account, BorderLayout.CENTER);
        header.add(logoutButton, BorderLayout.EAST);
        workspace.add(header, BorderLayout.NORTH);
        workspace.add(navigation, BorderLayout.WEST);
        workspace.add(content, BorderLayout.CENTER);
        content.add(new JLabel("No available screens", SwingConstants.CENTER), "empty");
        root.add(new LoginScreen(facade, this::onLogin), "login");
        root.add(workspace, "workspace");
        setContentPane(root);
        cards.show(root, "login");
    }

    public void onLogin(Session session) {
        if (session == null || !session.isValid() || session != facade.getSession()) {
            return;
        }
        account.setText(session.getUser().getUsername() + " - " + session.getRole());
        navigation.buildFor(session, screens);
        cards.show(root, "workspace");
        screenCards.show(content, "empty");
        for (Screen screen : screens) {
            if (session.can(screen.getRequiredPermission())) {
                showScreen(screen);
                break;
            }
        }
    }

    public void showScreen(Screen screen) {
        Session session = facade.getSession();
        int index = screens.indexOf(screen);
        if (session == null || index < 0 || !session.can(screen.getRequiredPermission())) {
            return;
        }
        try {
            screen.refresh();
            JPanel panel = screen.getPanel();
            if (panel.getParent() != content) {
                content.add(panel, "screen" + index);
            }
            screenCards.show(content, "screen" + index);
        } catch (RuntimeException e) {
            screenCards.show(content, "empty");
            ErrorHandler.handle(this, e);
        }
    }

    public void logout() {
        facade.logout();
        account.setText("");
        navigation.buildFor(null, screens);
        content.removeAll();
        content.add(new JLabel("No available screens", SwingConstants.CENTER), "empty");
        cards.show(root, "login");
    }
}
