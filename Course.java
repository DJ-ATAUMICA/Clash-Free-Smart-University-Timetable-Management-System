package clashfree.model;

public abstract class Course {
    private int id;
    private String code;
    private String title;
    private Teacher teacher;
    private Section section;

    public Course(int id, String code, String title, Teacher teacher, Section section) {
        if (code == null || code.trim().isEmpty()) throw new IllegalArgumentException("Course code is required");
        if (title == null || title.trim().isEmpty()) throw new IllegalArgumentException("Course title is required");
        if (teacher == null) throw new IllegalArgumentException("Course needs a teacher");
        if (section == null) throw new IllegalArgumentException("Course needs a section");
        this.id = id;
        this.code = code.trim().toUpperCase();
        this.title = title.trim();
        this.teacher = teacher;
        this.section = section;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public Teacher getTeacher() { return teacher; }
    public Section getSection() { return section; }
    public void setCode(String code) { this.code = code; }
    public void setTitle(String title) { this.title = title; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }
    public void setSection(Section section) { this.section = section; }

    public abstract String getKind();
    public abstract int getSlotsNeeded();
    public abstract int getSessionsPerWeek();
    public abstract String getRequiredRoomType();

    public boolean roomFits(Room room) {
        return room.getType().equals(getRequiredRoomType()) && room.getCapacity() >= section.getStrength();
    }

    @Override
    public String toString() { return code + " " + title; }
}
