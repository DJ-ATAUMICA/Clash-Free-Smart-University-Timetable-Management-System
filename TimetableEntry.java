package clashfree.model;

public class TimetableEntry {
    private Course course;
    private Room room;
    private int day;
    private int startSlot;

    public TimetableEntry(Course course, Room room, int day, int startSlot) {
        if (!TimeSlots.valid(day, startSlot)) throw new IllegalArgumentException("Invalid day or slot");
        if (startSlot + course.getSlotsNeeded() > TimeSlots.slotCount()) throw new IllegalArgumentException("Class does not fit in the day");
        this.course = course;
        this.room = room;
        this.day = day;
        this.startSlot = startSlot;
    }

    public Course getCourse() { return course; }
    public Room getRoom() { return room; }
    public Teacher getTeacher() { return course.getTeacher(); }
    public Section getSection() { return course.getSection(); }
    public int getDay() { return day; }
    public int getStartSlot() { return startSlot; }
    public int getEndSlot() { return startSlot + course.getSlotsNeeded() - 1; }

    public boolean covers(int d, int slot) { return d == day && slot >= startSlot && slot <= getEndSlot(); }

    public String timeText() {
        return TimeSlots.DAYS[day] + " " + TimeSlots.SLOTS[startSlot].substring(0, 5) + "-" + TimeSlots.SLOTS[getEndSlot()].substring(6);
    }

    @Override
    public String toString() {
        return course.getCode() + " (" + course.getSection().getName() + ") " + getTeacher().getName() + " in " + room.getName() + " on " + timeText();
    }
}
