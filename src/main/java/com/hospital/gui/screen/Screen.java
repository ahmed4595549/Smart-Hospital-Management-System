// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
package com.hospital.gui.screen;

import com.hospital.model.person.Permission;
import javax.swing.JPanel;

/** One screen of the application. MainFrame shows them with a CardLayout. */
public interface Screen {
    String getTitle();

    /** The permission needed to see this screen. null = every logged-in user. NavigationMenu uses it. */
    Permission getRequiredPermission();

    JPanel getPanel();

    /** Reload the data. Called every time the screen is shown. */
    void refresh();
}
