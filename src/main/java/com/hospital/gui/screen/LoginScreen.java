package com.hospital.gui.screen;

import com.hospital.gui.ErrorHandler;
import com.hospital.gui.Theme;
import com.hospital.exception.HospitalException;
import com.hospital.service.facade.HospitalFacade;
import com.hospital.service.Session;
import java.awt.*;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.*;

public class LoginScreen extends JPanel {
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JButton login = new JButton("Sign in");
    private final HospitalFacade facade;
    private final Consumer<Session> onLogin;

    public LoginScreen(HospitalFacade facade, Consumer<Session> onLogin) {
        this.facade = facade;
        this.onLogin = onLogin;
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 10));
        form.setBackground(Theme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));
        JLabel title = new JLabel("Smart Hospital Management System");
        title.setFont(Theme.fontTitle());
        title.setForeground(Theme.NAVY);
        form.add(title);
        form.add(new JLabel("Username"));
        form.add(username);
        form.add(new JLabel("Password"));
        form.add(password);
        login.setFont(Theme.fontBold());
        login.setBackground(Theme.TEAL);
        login.setForeground(Theme.WHITE);
        form.add(login);
        add(form);
        login.addActionListener(e -> signIn());
        password.addActionListener(e -> signIn());
    }

    private void signIn() {
        char[] secret = password.getPassword();
        try {
            Session session = facade.login(username.getText(), new String(secret));
            username.setText("");
            onLogin.accept(session);
        } catch (HospitalException e) {
            ErrorHandler.handle(this, e);
        } finally {
            Arrays.fill(secret, '\0');
            password.setText("");
        }
    }
}
