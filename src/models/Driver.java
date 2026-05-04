package models;

import java.util.ArrayList;
import java.util.List;

public class Driver extends User {
    private List<TripAssignment> assignments;

    public Driver(String id, String name, String email, String password) {
        super(id, name, email, password, Role.DRIVER);
        this.assignments = new ArrayList<>();
    }

    public List<TripAssignment> getAssignments() { return assignments; }
    public void addAssignment(TripAssignment assignment) { this.assignments.add(assignment); }
}
