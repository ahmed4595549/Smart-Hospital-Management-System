package com.hospital.gui.component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

/** A time input (HH:mm), steps of one minute. */
public class TimeField extends JSpinner {
    public TimeField(LocalTime initial) {
        super(new SpinnerDateModel(toDate(initial), null, null, java.util.Calendar.MINUTE));
        setEditor(new JSpinner.DateEditor(this, "HH:mm"));
    }

    public LocalTime getTime() {
        return ((Date) getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
    }

    private static Date toDate(LocalTime t) {
        return Date.from(LocalDate.of(2000, 1, 1).atTime(t).atZone(ZoneId.systemDefault()).toInstant());
    }
}
