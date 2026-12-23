package clashfree.logic;

import clashfree.model.*;
import java.util.List;

public class SampleData {
    public static void fill(Department d, List<User> users) {
        users.add(new Admin("admin", "admin123"));

        Teacher ali = new Teacher(1, "Dr. Ali Raza", 3);
        Teacher sara = new Teacher(2, "Ms. Sara Khan", 3);
        Teacher usman = new Teacher(3, "Mr. Usman Tariq", 4);
        Teacher hina = new Teacher(4, "Ms. Hina Baig", 2);
        for (int s = 0; s < TimeSlots.slotCount(); s++) sara.setAvailable(4, s, false);
        hina.setAvailable(0, 0, false);
        hina.setAvailable(0, 1, false);
        d.getTeachers().add(ali);
        d.getTeachers().add(sara);
        d.getTeachers().add(usman);
        d.getTeachers().add(hina);

        users.add(new TeacherUser("ali", "ali123", 1));
        users.add(new TeacherUser("sara", "sara123", 2));

        d.getRooms().add(new Classroom(1, "Room 101", 50));
        d.getRooms().add(new Classroom(2, "Room 102", 40));
        d.getRooms().add(new LabRoom(3, "Lab A", 35));
        d.getRooms().add(new LabRoom(4, "Lab B", 30));

        Section a = new Section(1, "BSCS-2A", 35);
        Section b = new Section(2, "BSCS-2B", 30);
        d.getSections().add(a);
        d.getSections().add(b);

        d.getCourses().add(new TheoryCourse(1, "CSC-210", "Object Oriented Programming", ali, a));
        d.getCourses().add(new LabCourse(2, "CSL-210", "OOP Lab", ali, a));
        d.getCourses().add(new TheoryCourse(3, "MTH-201", "Linear Algebra", sara, a));
        d.getCourses().add(new TheoryCourse(4, "CSC-220", "Data Structures", usman, a));
        d.getCourses().add(new LabCourse(5, "CSL-220", "Data Structures Lab", usman, a));
        d.getCourses().add(new TheoryCourse(6, "ENG-201", "Technical Writing", hina, a));

        d.getCourses().add(new TheoryCourse(7, "CSC-210", "Object Oriented Programming", ali, b));
        d.getCourses().add(new LabCourse(8, "CSL-210", "OOP Lab", ali, b));
        d.getCourses().add(new TheoryCourse(9, "MTH-201", "Linear Algebra", sara, b));
        d.getCourses().add(new TheoryCourse(10, "CSC-220", "Data Structures", usman, b));
        d.getCourses().add(new LabCourse(11, "CSL-220", "Data Structures Lab", usman, b));
        d.getCourses().add(new TheoryCourse(12, "ENG-201", "Technical Writing", hina, b));
    }
}
