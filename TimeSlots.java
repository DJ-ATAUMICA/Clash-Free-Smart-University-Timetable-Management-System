package clashfree.model;

public class TimeSlots {
    public static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    public static final String[] SLOTS = {"08:30-09:30", "09:30-10:30", "10:30-11:30", "11:30-12:30", "12:30-01:30", "01:30-02:30"};

    public static int dayCount() { return DAYS.length; }
    public static int slotCount() { return SLOTS.length; }

    public static boolean valid(int day, int slot) {
        return day >= 0 && day < DAYS.length && slot >= 0 && slot < SLOTS.length;
    }
}
