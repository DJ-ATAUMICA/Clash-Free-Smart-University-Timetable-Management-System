package clashfree.model;

public abstract class Room {
    private int id;
    private String name;
    private int capacity;

    public Room(int id, String name, int capacity) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Room name is required");
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.id = id;
        this.name = name.trim();
        this.capacity = capacity;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public void setName(String name) { this.name = name; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public abstract String getType();

    @Override
    public String toString() { return name + " (" + getType() + ", " + capacity + ")"; }
}
