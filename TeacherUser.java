package clashfree.model;

public class TeacherUser extends User {
    private int teacherId;

    public TeacherUser(String username, String password, int teacherId) {
        super(username, password);
        this.teacherId = teacherId;
    }

    public int getTeacherId() { return teacherId; }

    @Override
    public String getRole() { return "Teacher"; }

    @Override
    public boolean canModifyData() { return false; }
}
