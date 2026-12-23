package clashfree.model;

import java.util.ArrayList;
import java.util.List;

public class Department {
    private List<Teacher> teachers = new ArrayList<>();
    private List<Room> rooms = new ArrayList<>();
    private List<Section> sections = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private Timetable timetable = new Timetable();

    public List<Teacher> getTeachers() { return teachers; }
    public List<Room> getRooms() { return rooms; }
    public List<Section> getSections() { return sections; }
    public List<Course> getCourses() { return courses; }
    public Timetable getTimetable() { return timetable; }

    public int nextTeacherId() { int m = 0; for (Teacher t : teachers) m = Math.max(m, t.getId()); return m + 1; }
    public int nextRoomId() { int m = 0; for (Room r : rooms) m = Math.max(m, r.getId()); return m + 1; }
    public int nextSectionId() { int m = 0; for (Section s : sections) m = Math.max(m, s.getId()); return m + 1; }
    public int nextCourseId() { int m = 0; for (Course c : courses) m = Math.max(m, c.getId()); return m + 1; }

    public Teacher findTeacher(int id) { for (Teacher t : teachers) if (t.getId() == id) return t; return null; }
    public Room findRoom(int id) { for (Room r : rooms) if (r.getId() == id) return r; return null; }
    public Section findSection(int id) { for (Section s : sections) if (s.getId() == id) return s; return null; }
    public Course findCourse(int id) { for (Course c : courses) if (c.getId() == id) return c; return null; }

    public List<Teacher> searchTeachers(String text) {
        List<Teacher> out = new ArrayList<>();
        for (Teacher t : teachers) if (t.getName().toLowerCase().contains(text.toLowerCase())) out.add(t);
        return out;
    }

    public List<Course> searchCourses(String text) {
        List<Course> out = new ArrayList<>();
        for (Course c : courses) if ((c.getCode() + " " + c.getTitle()).toLowerCase().contains(text.toLowerCase())) out.add(c);
        return out;
    }

    public List<Room> searchRooms(String text) {
        List<Room> out = new ArrayList<>();
        for (Room r : rooms) if (r.getName().toLowerCase().contains(text.toLowerCase())) out.add(r);
        return out;
    }

    public List<Section> searchSections(String text) {
        List<Section> out = new ArrayList<>();
        for (Section s : sections) if (s.getName().toLowerCase().contains(text.toLowerCase())) out.add(s);
        return out;
    }

    public List<Course> coursesOf(Teacher t) {
        List<Course> out = new ArrayList<>();
        for (Course c : courses) if (c.getTeacher() == t) out.add(c);
        return out;
    }

    public void removeTeacher(Teacher t) {
        if (!coursesOf(t).isEmpty()) throw new IllegalStateException(t.getName() + " still teaches " + coursesOf(t).size() + " course(s)");
        teachers.remove(t);
    }

    public void removeSection(Section s) {
        for (Course c : courses) if (c.getSection() == s) throw new IllegalStateException("Section " + s.getName() + " still has courses");
        sections.remove(s);
    }

    public void removeRoom(Room r) {
        for (TimetableEntry e : timetable.getEntries()) if (e.getRoom() == r) throw new IllegalStateException(r.getName() + " is used in the timetable");
        rooms.remove(r);
    }

    public void removeCourse(Course c) {
        List<TimetableEntry> gone = new ArrayList<>();
        for (TimetableEntry e : timetable.getEntries()) if (e.getCourse() == c) gone.add(e);
        for (TimetableEntry e : gone) timetable.remove(e);
        courses.remove(c);
    }
}
