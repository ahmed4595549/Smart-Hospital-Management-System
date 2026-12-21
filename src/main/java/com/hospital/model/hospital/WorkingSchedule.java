package com.hospital.model.hospital;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class WorkingSchedule {

    private final Map<DayOfWeek, List<WorkingShift>> shifts = new EnumMap<>(DayOfWeek.class);
    public void addShift(DayOfWeek day, WorkingShift shift) {
        shifts.computeIfAbsent(day, d -> new ArrayList<>()).add(shift);
        // adding shift to a day
    }
    public boolean isWithinWorkingHours(DayOfWeek day, LocalTime start, LocalTime end) {

        for (WorkingShift shift : getShifts(day)) {
            if (shift.contains(start, end)) {
                return true;
            }
        }

        return false;
    }
    public List<WorkingShift> getShifts(DayOfWeek day) {
        List<WorkingShift> dayShifts = shifts.get(day);

        if (dayShifts == null) {
            return new ArrayList<>();
        }

        List<WorkingShift> list = new ArrayList<>(dayShifts);

        // ترتيب الشيفتات من الأقدم للأحدث حسب وقت البداية
        // sorting the shifts from the older to the recent one
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = i + 1; j < list.size(); j++) {
                if (list.get(i).getStart().isAfter(list.get(j).getStart())) {
                    WorkingShift temp = list.get(i);
                    list.set(i, list.get(j));
                    list.set(j, temp);
                }
            }
        }

        return list;

    }
    public Map<DayOfWeek, List<WorkingShift>> getAllShifts() {
        Map<DayOfWeek, List<WorkingShift>> copy = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : shifts.keySet()) {
            copy.put(day, getShifts(day));
        }
        return copy;
    }
    public boolean isEmpty() { return shifts.isEmpty(); }

}
