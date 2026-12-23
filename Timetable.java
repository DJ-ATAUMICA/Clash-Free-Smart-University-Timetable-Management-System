package clashfree.model;

import java.util.ArrayList;
import java.util.List;

public class Timetable {
    private List<TimetableEntry> entries = new ArrayList<>();

    public List<TimetableEntry> getEntries() { return entries; }
    public void clear() { entries.clear(); }

    public boolean isTeacherFree(Teacher t, int day, int slot) {
        if (!t.isAvailable(day, slot)) return false;
        for (TimetableEntry e : entries) if (e.getTeacher() == t && e.covers(day, slot)) return false;
        return true;
    }

    public boolean isRoomFree(Room r, int day, int slot) {
        for (TimetableEntry e : entries) if (e.getRoom() == r && e.covers(day, slot)) return false;
        return true;
    }

    public boolean isSectionFree(Section s, int day, int slot) {
        for (TimetableEntry e : entries) if (e.getSection() == s && e.covers(day, slot)) return false;
        return true;
    }

    public boolean courseHasClassOn(Course c, int day) {
        for (TimetableEntry e : entries) if (e.getCourse() == c && e.getDay() == day) return true;
        return false;
    }

    public String conflictReason(Course c, Room room, int day, int startSlot) {
        int end = startSlot + c.getSlotsNeeded() - 1;
        if (!TimeSlots.valid(day, startSlot) || end >= TimeSlots.slotCount()) return "The class does not fit in that day";
        if (!c.roomFits(room)) return room.getName() + " is not a suitable room (" + c.getKind() + " needs a " + c.getRequiredRoomType() + " for " + c.getSection().getStrength() + " students)";
        for (int s = startSlot; s <= end; s++) {
            if (!c.getTeacher().isAvailable(day, s)) return c.getTeacher().getName() + " is not available at " + TimeSlots.SLOTS[s] + " on " + TimeSlots.DAYS[day];
            if (!isTeacherFree(c.getTeacher(), day, s)) return c.getTeacher().getName() + " already has a class at " + TimeSlots.SLOTS[s] + " on " + TimeSlots.DAYS[day];
            if (!isRoomFree(room, day, s)) return room.getName() + " is already booked at " + TimeSlots.SLOTS[s] + " on " + TimeSlots.DAYS[day];
            if (!isSectionFree(c.getSection(), day, s)) return "Section " + c.getSection().getName() + " already has a class at " + TimeSlots.SLOTS[s] + " on " + TimeSlots.DAYS[day];
        }
        if (courseHasClassOn(c, day)) return c.getCode() + " already has a class on " + TimeSlots.DAYS[day];
        return null;
    }

    public boolean canPlace(Course c, Room room, int day, int startSlot) {
        return conflictReason(c, room, day, startSlot) == null;
    }

    public TimetableEntry place(Course c, Room room, int day, int startSlot) {
        String reason = conflictReason(c, room, day, startSlot);
        if (reason != null) throw new IllegalStateException(reason);
        TimetableEntry e = new TimetableEntry(c, room, day, startSlot);
        entries.add(e);
        return e;
    }

    public void remove(TimetableEntry e) { entries.remove(e); }

    public TimetableEntry entryAt(Section s, int day, int slot) {
        for (TimetableEntry e : entries) if (e.getSection() == s && e.covers(day, slot)) return e;
        return null;
    }

    public TimetableEntry[][] gridFor(Section s) {
        TimetableEntry[][] grid = new TimetableEntry[TimeSlots.dayCount()][TimeSlots.slotCount()];
        for (int d = 0; d < TimeSlots.dayCount(); d++)
            for (int sl = 0; sl < TimeSlots.slotCount(); sl++)
                grid[d][sl] = entryAt(s, d, sl);
        return grid;
    }

    public int classesOfTeacherOn(Teacher t, int day) {
        int n = 0;
        for (TimetableEntry e : entries) if (e.getTeacher() == t && e.getDay() == day) n++;
        return n;
    }

    public int sessionsPlaced(Course c) {
        int n = 0;
        for (TimetableEntry e : entries) if (e.getCourse() == c) n++;
        return n;
    }
}
