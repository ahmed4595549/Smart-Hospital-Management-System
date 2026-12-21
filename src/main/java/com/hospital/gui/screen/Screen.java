package com.hospital.gui.screen;

import com.hospital.model.person.Permission;
import javax.swing.JPanel;

public interface Screen {
    String getTitle();
    Permission getRequiredPermission();
    JPanel getPanel();
    void refresh();
}
