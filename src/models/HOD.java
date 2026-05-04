package models;

public class HOD extends User {
    private String department;

    public HOD(String id, String name, String email, String password) {
        super(id, name, email, password, Role.HOD);
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
