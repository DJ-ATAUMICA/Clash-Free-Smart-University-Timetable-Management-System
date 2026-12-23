package clashfree.model;

public class Teacher {
    private int id;
    private String name;
    private int maxClassesPerDay;
    private boolean[][] available;

    public Teacher(int id, String name, int maxClassesPerDay) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Teacher name is required");
        if (maxClassesPerDay < 1) throw new IllegalArgumentException("Max classes per day must be at least 1");
        this.id = id;
        this.name = name.trim();
        this.maxClassesPerDay = maxClassesPerDay;
        this.available = new boolean[TimeSlots.dayCount()][TimeSlots.slotCount()];
        for (boolean[] row : available) java.util.Arrays.fill(row, true);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getMaxClassesPerDay() { return maxClassesPerDay; }

    public void setName(String name) { this.name = name; }
    public void setMaxClassesPerDay(int n) { this.maxClassesPerDay = n; }

    public boolean isAvailable(int day, int slot) { return available[day][slot]; }
    public void setAvailable(int day, int slot, boolean value) { available[day][slot] = value; }

    public int freeSlotCount() {
        int count = 0;
        for (boolean[] row : available) for (boolean b : row) if (b) count++;
        return count;
    }

    public String availabilityAsText() {
        StringBuilder sb = new StringBuilder();
        for (boolean[] row : available) for (boolean b : row) sb.append(b ? '1' : '0');
        return sb.toString();
    }

    public void availabilityFromText(String text) {
        int i = 0;
        for (int d = 0; d < TimeSlots.dayCount(); d++)
            for (int s = 0; s < TimeSlots.slotCount(); s++)
                available[d][s] = i < text.length() && text.charAt(i++) == '1';
    }

    @Override
    public String toString() { return name; }
}
