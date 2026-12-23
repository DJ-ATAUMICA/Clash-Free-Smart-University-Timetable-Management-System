package clashfree.model;

public class Section {
    private int id;
    private String name;
    private int strength;

    public Section(int id, String name, int strength) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Section name is required");
        if (strength <= 0) throw new IllegalArgumentException("Strength must be positive");
        this.id = id;
        this.name = name.trim();
        this.strength = strength;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getStrength() { return strength; }
    public void setName(String name) { this.name = name; }
    public void setStrength(int strength) { this.strength = strength; }

    @Override
    public String toString() { return name; }
}
