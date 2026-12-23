package clashfree.model;

public class TheoryCourse extends Course {
    public TheoryCourse(int id, String code, String title, Teacher teacher, Section section) {
        super(id, code, title, teacher, section);
    }

    @Override
    public String getKind() { return "Theory"; }

    @Override
    public int getSlotsNeeded() { return 1; }

    @Override
    public int getSessionsPerWeek() { return 2; }

    @Override
    public String getRequiredRoomType() { return "Classroom"; }
}
