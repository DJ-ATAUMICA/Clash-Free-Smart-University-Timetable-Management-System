package clashfree;

import clashfree.db.DatabaseManager;
import clashfree.logic.SampleData;
import clashfree.model.Department;
import clashfree.model.User;
import java.util.ArrayList;
import java.util.List;

public class AppData {
    public static final String DB_FILE = "ClashFree.accdb";

    private DatabaseManager db = new DatabaseManager(DB_FILE);
    private Department department = new Department();
    private List<User> users = new ArrayList<>();
    private String status = "";

    public Department getDepartment() { return department; }
    public List<User> getUsers() { return users; }
    public String getStatus() { return status; }

    public void load() {
        try {
            boolean firstRun = !db.fileExisted();
            db.connect();
            if (firstRun) {
                SampleData.fill(department, users);
                db.saveUsers(users);
                db.saveDepartment(department);
                status = "Created " + DB_FILE + " with sample data";
            } else {
                users = db.loadUsers();
                department = db.loadDepartment();
                if (users.isEmpty()) {
                    Department sample = new Department();
                    SampleData.fill(sample, users);
                    if (department.getTeachers().isEmpty()) department = sample;
                    db.saveUsers(users);
                    db.saveDepartment(department);
                }
                status = "Loaded " + department.getTeachers().size() + " teachers, " + department.getCourses().size() + " courses, "
                        + department.getTimetable().getEntries().size() + " timetable entries from " + DB_FILE;
            }
        } catch (Exception e) {
            department = new Department();
            users = new ArrayList<>();
            SampleData.fill(department, users);
            status = "Database not available (" + e.getMessage() + "). Running with sample data in memory only.";
        }
    }

    public String save() {
        try {
            db.saveUsers(users);
            db.saveDepartment(department);
            return "Saved to " + DB_FILE;
        } catch (Exception e) {
            return "Could not save: " + e.getMessage();
        }
    }

    public void close() { db.close(); }
}
