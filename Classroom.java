package clashfree.model;

public class Classroom extends Room {
    public Classroom(int id, String name, int capacity) { super(id, name, capacity); }

    @Override
    public String getType() { return "Classroom"; }
}
