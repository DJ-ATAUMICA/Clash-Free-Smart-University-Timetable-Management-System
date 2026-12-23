package clashfree.logic;

import clashfree.model.*;

public class QualityScore {
    public static final int GAP_PENALTY = 1;
    public static final int OVERLOAD_PENALTY = 2;

    private Department dept;

    public QualityScore(Department dept) { this.dept = dept; }

    public int gapPenalty() {
        int gaps = 0;
        for (Section s : dept.getSections()) {
            TimetableEntry[][] grid = dept.getTimetable().gridFor(s);
            for (int d = 0; d < TimeSlots.dayCount(); d++) {
                int first = -1, last = -1;
                for (int sl = 0; sl < TimeSlots.slotCount(); sl++) {
                    if (grid[d][sl] != null) { if (first < 0) first = sl; last = sl; }
                }
                for (int sl = first; first >= 0 && sl <= last; sl++) if (grid[d][sl] == null) gaps++;
            }
        }
        return gaps * GAP_PENALTY;
    }

    public int overloadPenalty() {
        int over = 0;
        for (Teacher t : dept.getTeachers())
            for (int d = 0; d < TimeSlots.dayCount(); d++) {
                int n = dept.getTimetable().classesOfTeacherOn(t, d);
                if (n > t.getMaxClassesPerDay()) over += n - t.getMaxClassesPerDay();
            }
        return over * OVERLOAD_PENALTY;
    }

    public int total() { return gapPenalty() + overloadPenalty(); }

    public String report() {
        return "Quality score = " + total() + "  (gaps " + gapPenalty() + " + teacher overload " + overloadPenalty() + ", lower is better)";
    }
}
