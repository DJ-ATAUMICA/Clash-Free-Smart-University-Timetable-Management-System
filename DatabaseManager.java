package clashfree.db;

import clashfree.model.*;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private String path;
    private Connection con;

    public DatabaseManager(String path) { this.path = path; }

    public boolean fileExisted() { return new File(path).exists(); }

    public void connect() throws SQLException {
        con = DriverManager.getConnection("jdbc:ucanaccess://" + path + ";newdatabaseversion=V2010");
        createTablesIfMissing();
    }

    public void close() {
        try { if (con != null) con.close(); } catch (SQLException e) { }
    }

    private boolean tableExists(String name) throws SQLException {
        ResultSet rs = con.getMetaData().getTables(null, null, null, new String[]{"TABLE"});
        while (rs.next()) if (rs.getString("TABLE_NAME").equalsIgnoreCase(name)) return true;
        return false;
    }

    private void createTablesIfMissing() throws SQLException {
        Statement st = con.createStatement();
        if (!tableExists("Users"))
            st.execute("CREATE TABLE Users (UserName TEXT(50) PRIMARY KEY, Pwd TEXT(50), Role TEXT(20), TeacherId INTEGER)");
        if (!tableExists("Teachers"))
            st.execute("CREATE TABLE Teachers (Id INTEGER PRIMARY KEY, TeacherName TEXT(100), MaxPerDay INTEGER, Availability TEXT(50))");
        if (!tableExists("Rooms"))
            st.execute("CREATE TABLE Rooms (Id INTEGER PRIMARY KEY, RoomName TEXT(50), RoomType TEXT(20), Capacity INTEGER)");
        if (!tableExists("Sections"))
            st.execute("CREATE TABLE Sections (Id INTEGER PRIMARY KEY, SectionName TEXT(50), Strength INTEGER)");
        if (!tableExists("Courses"))
            st.execute("CREATE TABLE Courses (Id INTEGER PRIMARY KEY, Code TEXT(20), Title TEXT(100), Kind TEXT(20), TeacherId INTEGER, SectionId INTEGER)");
        if (!tableExists("TimetableEntries"))
            st.execute("CREATE TABLE TimetableEntries (Id INTEGER PRIMARY KEY, CourseId INTEGER, RoomId INTEGER, DayIndex INTEGER, SlotIndex INTEGER)");
        st.close();
    }

    public List<User> loadUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT UserName, Pwd, Role, TeacherId FROM Users");
        while (rs.next()) {
            if (rs.getString("Role").equals("Admin")) users.add(new Admin(rs.getString("UserName"), rs.getString("Pwd")));
            else users.add(new TeacherUser(rs.getString("UserName"), rs.getString("Pwd"), rs.getInt("TeacherId")));
        }
        st.close();
        return users;
    }

    public void saveUsers(List<User> users) throws SQLException {
        con.createStatement().execute("DELETE FROM Users");
        PreparedStatement ps = con.prepareStatement("INSERT INTO Users (UserName, Pwd, Role, TeacherId) VALUES (?, ?, ?, ?)");
        for (User u : users) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRole());
            ps.setInt(4, u instanceof TeacherUser ? ((TeacherUser) u).getTeacherId() : 0);
            ps.executeUpdate();
        }
        ps.close();
    }

    public Department loadDepartment() throws SQLException {
        Department d = new Department();
        Statement st = con.createStatement();

        ResultSet rs = st.executeQuery("SELECT Id, TeacherName, MaxPerDay, Availability FROM Teachers");
        while (rs.next()) {
            Teacher t = new Teacher(rs.getInt("Id"), rs.getString("TeacherName"), rs.getInt("MaxPerDay"));
            t.availabilityFromText(rs.getString("Availability"));
            d.getTeachers().add(t);
        }

        rs = st.executeQuery("SELECT Id, RoomName, RoomType, Capacity FROM Rooms");
        while (rs.next()) {
            if (rs.getString("RoomType").equals("Lab")) d.getRooms().add(new LabRoom(rs.getInt("Id"), rs.getString("RoomName"), rs.getInt("Capacity")));
            else d.getRooms().add(new Classroom(rs.getInt("Id"), rs.getString("RoomName"), rs.getInt("Capacity")));
        }

        rs = st.executeQuery("SELECT Id, SectionName, Strength FROM Sections");
        while (rs.next()) d.getSections().add(new Section(rs.getInt("Id"), rs.getString("SectionName"), rs.getInt("Strength")));

        rs = st.executeQuery("SELECT Id, Code, Title, Kind, TeacherId, SectionId FROM Courses");
        while (rs.next()) {
            Teacher t = d.findTeacher(rs.getInt("TeacherId"));
            Section s = d.findSection(rs.getInt("SectionId"));
            if (t == null || s == null) continue;
            if (rs.getString("Kind").equals("Lab")) d.getCourses().add(new LabCourse(rs.getInt("Id"), rs.getString("Code"), rs.getString("Title"), t, s));
            else d.getCourses().add(new TheoryCourse(rs.getInt("Id"), rs.getString("Code"), rs.getString("Title"), t, s));
        }

        rs = st.executeQuery("SELECT CourseId, RoomId, DayIndex, SlotIndex FROM TimetableEntries");
        while (rs.next()) {
            Course c = d.findCourse(rs.getInt("CourseId"));
            Room r = d.findRoom(rs.getInt("RoomId"));
            if (c != null && r != null && d.getTimetable().canPlace(c, r, rs.getInt("DayIndex"), rs.getInt("SlotIndex")))
                d.getTimetable().place(c, r, rs.getInt("DayIndex"), rs.getInt("SlotIndex"));
        }
        st.close();
        return d;
    }

    public void saveDepartment(Department d) throws SQLException {
        Statement st = con.createStatement();
        st.execute("DELETE FROM TimetableEntries");
        st.execute("DELETE FROM Courses");
        st.execute("DELETE FROM Sections");
        st.execute("DELETE FROM Rooms");
        st.execute("DELETE FROM Teachers");
        st.close();

        PreparedStatement ps = con.prepareStatement("INSERT INTO Teachers (Id, TeacherName, MaxPerDay, Availability) VALUES (?, ?, ?, ?)");
        for (Teacher t : d.getTeachers()) {
            ps.setInt(1, t.getId()); ps.setString(2, t.getName()); ps.setInt(3, t.getMaxClassesPerDay()); ps.setString(4, t.availabilityAsText());
            ps.executeUpdate();
        }
        ps.close();

        ps = con.prepareStatement("INSERT INTO Rooms (Id, RoomName, RoomType, Capacity) VALUES (?, ?, ?, ?)");
        for (Room r : d.getRooms()) {
            ps.setInt(1, r.getId()); ps.setString(2, r.getName()); ps.setString(3, r.getType()); ps.setInt(4, r.getCapacity());
            ps.executeUpdate();
        }
        ps.close();

        ps = con.prepareStatement("INSERT INTO Sections (Id, SectionName, Strength) VALUES (?, ?, ?)");
        for (Section s : d.getSections()) {
            ps.setInt(1, s.getId()); ps.setString(2, s.getName()); ps.setInt(3, s.getStrength());
            ps.executeUpdate();
        }
        ps.close();

        ps = con.prepareStatement("INSERT INTO Courses (Id, Code, Title, Kind, TeacherId, SectionId) VALUES (?, ?, ?, ?, ?, ?)");
        for (Course c : d.getCourses()) {
            ps.setInt(1, c.getId()); ps.setString(2, c.getCode()); ps.setString(3, c.getTitle()); ps.setString(4, c.getKind());
            ps.setInt(5, c.getTeacher().getId()); ps.setInt(6, c.getSection().getId());
            ps.executeUpdate();
        }
        ps.close();

        ps = con.prepareStatement("INSERT INTO TimetableEntries (Id, CourseId, RoomId, DayIndex, SlotIndex) VALUES (?, ?, ?, ?, ?)");
        int id = 1;
        for (TimetableEntry e : d.getTimetable().getEntries()) {
            ps.setInt(1, id++); ps.setInt(2, e.getCourse().getId()); ps.setInt(3, e.getRoom().getId()); ps.setInt(4, e.getDay()); ps.setInt(5, e.getStartSlot());
            ps.executeUpdate();
        }
        ps.close();
    }
}
