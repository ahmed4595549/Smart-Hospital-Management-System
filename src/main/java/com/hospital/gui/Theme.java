// TEMP CONTRACT STUB (owned by Member 1). If Member 1 already pushed this file, delete this one and keep theirs.
// Member 2 screens use exactly these names. Member 1 may change the values, not the names.
package com.hospital.gui;

import java.awt.Color;
import java.awt.Font;

/** One place for colors, fonts and spacing (agreement section 6). */
public final class Theme {
    public static final Color NAVY = new Color(0x0B2545);
    public static final Color TEAL = new Color(0x0E9F9A);
    public static final Color BACKGROUND = new Color(0xF4F7FA);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x1F2933);
    public static final Color MUTED = new Color(0x6B7785);
    public static final Color BORDER = new Color(0xD9E1E8);
    public static final Color INFO = new Color(0x2F6FDE);
    public static final Color SUCCESS = new Color(0x2E9E5B);
    public static final Color WARNING = new Color(0xC77D00);
    public static final Color DANGER = new Color(0xC0392B);

    public static final int SPACING_SMALL = 6;
    public static final int SPACING = 12;
    public static final int SPACING_LARGE = 20;

    private Theme() { }

    public static Font fontTitle() { return new Font(Font.SANS_SERIF, Font.BOLD, 22); }
    public static Font fontHeading() { return new Font(Font.SANS_SERIF, Font.BOLD, 16); }
    public static Font fontBody() { return new Font(Font.SANS_SERIF, Font.PLAIN, 14); }
    public static Font fontBold() { return new Font(Font.SANS_SERIF, Font.BOLD, 14); }
    public static Font fontSmall() { return new Font(Font.SANS_SERIF, Font.PLAIN, 12); }
}
