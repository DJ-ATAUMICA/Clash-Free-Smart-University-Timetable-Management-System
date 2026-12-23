package clashfree.model;

public class LabCourse extends Course {
    public LabCourse(int id, String code, String title, Teacher teacher, Section section) {
        super(id, code, title, teacher, section);
    }

    @Override
    public String getKind() { return "Lab"; }

    @Override
    public int getSlotsNeeded() { return 2; }

    @Override
    public int getSessionsPerWeek() { return 1; }

    @Override
    public String getRequiredRoomType() { return "Lab"; }
}
