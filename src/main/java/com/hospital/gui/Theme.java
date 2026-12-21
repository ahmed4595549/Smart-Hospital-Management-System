package com.hospital.gui;

import java.awt.Color;
import java.awt.Font;

public final class Theme {
    public static final Color NAVY = new Color(24, 43, 65);
    public static final Color TEAL = new Color(0, 112, 110);
    public static final Color BACKGROUND = new Color(243, 247, 250);
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = new Color(210, 220, 228);
    public static final Color MUTED = new Color(76, 91, 105);
    public static final Color SUCCESS = new Color(28, 115, 65);
    public static final Color WARNING = new Color(145, 90, 0);
    public static final Color ERROR = new Color(175, 40, 40);
    public static final int SPACING = 12;

    private Theme() {
    }

    public static Font fontTitle() {
        return new Font(Font.SANS_SERIF, Font.BOLD, 22);
    }

    public static Font fontBody() {
        return new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    }
}
