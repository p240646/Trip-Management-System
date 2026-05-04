package models;

import java.util.ArrayList;
import java.util.List;

public class Teacher extends User {
    private String department;
    private List<TripProposal> proposedTrips;

    public Teacher(String id, String name, String email, String password) {
        super(id, name, email, password, Role.TEACHER);
        this.proposedTrips = new ArrayList<>();
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public List<TripProposal> getProposedTrips() { return proposedTrips; }
    public void addProposedTrip(TripProposal trip) { this.proposedTrips.add(trip); }
}
