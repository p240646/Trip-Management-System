package models;

public class FinanceStaff extends User {
    public FinanceStaff(String id, String name, String email, String password) {
        super(id, name, email, password, Role.FINANCE);
    }
}
