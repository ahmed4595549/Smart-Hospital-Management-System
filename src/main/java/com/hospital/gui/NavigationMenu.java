package com.hospital.gui;

import com.hospital.gui.screen.Screen;
import com.hospital.service.Session;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

public class NavigationMenu extends JPanel {
    private final Consumer<Screen> onSelect;

    public NavigationMenu(Consumer<Screen> onSelect) {
        this.onSelect = onSelect;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.NAVY);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    public void buildFor(Session session, List<Screen> screens) {
        removeAll();
        if (session != null) {
            for (Screen screen : screens) {
                if (session.can(screen.getRequiredPermission())) {
                    JButton button = new JButton(screen.getTitle());
                    button.setFont(Theme.fontBody());
                    button.setAlignmentX(LEFT_ALIGNMENT);
                    button.addActionListener(e -> {
                        if (session.can(screen.getRequiredPermission())) onSelect.accept(screen);
                    });
                    add(button);
                    add(Box.createVerticalStrut(8));
                }
            }
        }
        revalidate();
        repaint();
    }
}
