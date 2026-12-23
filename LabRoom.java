package clashfree.model;

public class LabRoom extends Room {
    public LabRoom(int id, String name, int capacity) { super(id, name, capacity); }

    @Override
    public String getType() { return "Lab"; }
}
