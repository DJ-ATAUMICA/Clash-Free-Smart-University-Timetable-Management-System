package clashfree.logic;

import clashfree.model.*;
import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private Department dept;
    private Timetable timetable;
    private List<Course> sessions = new ArrayList<>();
    private int steps = 0;
    private static final int MAX_STEPS = 200000;

    public Scheduler(Department dept) {
        this.dept = dept;
        this.timetable = dept.getTimetable();
    }

    public int getSteps() { return steps; }

    public boolean generate() {
        timetable.clear();
        buildSessionList();
        sortMostConstrainedFirst();
        steps = 0;
        return scheduleSession(0);
    }

    private void buildSessionList() {
        sessions.clear();
        for (Course c : dept.getCourses())
            for (int i = 0; i < c.getSessionsPerWeek(); i++) sessions.add(c);
    }

    private int constraintScore(Course c) {
        int score = c.getTeacher().freeSlotCount();
        if (c.getSlotsNeeded() > 1) score -= 100;
        int fittingRooms = 0;
        for (Room r : dept.getRooms()) if (c.roomFits(r)) fittingRooms++;
        score += fittingRooms * 5;
        return score;
    }

    private void sortMostConstrainedFirst() {
        for (int i = 0; i < sessions.size() - 1; i++) {
            int best = i;
            for (int j = i + 1; j < sessions.size(); j++)
                if (constraintScore(sessions.get(j)) < constraintScore(sessions.get(best))) best = j;
            Course tmp = sessions.get(i);
            sessions.set(i, sessions.get(best));
            sessions.set(best, tmp);
        }
    }

    private boolean scheduleSession(int index) {
        if (index == sessions.size()) return true;
        if (++steps > MAX_STEPS) return false;
        Course c = sessions.get(index);
        for (int day : dayOrderFor(c.getSection())) {
            for (int slot = 0; slot + c.getSlotsNeeded() <= TimeSlots.slotCount(); slot++) {
                for (Room room : dept.getRooms()) {
                    if (!timetable.canPlace(c, room, day, slot)) continue;
                    TimetableEntry placed = timetable.place(c, room, day, slot);
                    if (scheduleSession(index + 1)) return true;
                    timetable.remove(placed);
                }
            }
        }
        return false;
    }

    private int[] dayOrderFor(Section s) {
        int[] order = new int[TimeSlots.dayCount()];
        int[] load = new int[TimeSlots.dayCount()];
        for (int d = 0; d < order.length; d++) {
            order[d] = d;
            for (int sl = 0; sl < TimeSlots.slotCount(); sl++) if (timetable.entryAt(s, d, sl) != null) load[d]++;
        }
        for (int i = 0; i < order.length - 1; i++)
            for (int j = i + 1; j < order.length; j++)
                if (load[order[j]] < load[order[i]]) { int t = order[i]; order[i] = order[j]; order[j] = t; }
        return order;
    }

    public List<Course> unscheduledCourses() {
        List<Course> out = new ArrayList<>();
        for (Course c : dept.getCourses())
            if (timetable.sessionsPlaced(c) < c.getSessionsPerWeek()) out.add(c);
        return out;
    }
}
