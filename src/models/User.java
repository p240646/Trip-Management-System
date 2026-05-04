package models;

public abstract class User {
    protected String id;
    protected String name;
    protected String email;
    protected String password;
    protected Role role;

    public User(String id, String name, String email, String password, Role role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }

    @Override
    public String toString() {
        return name + " (" + role + ")";
    }
}
