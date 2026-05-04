package models;

import java.util.ArrayList;
import java.util.List;

public class Student extends User {
    private String rollNumber;
    private String department;
    private List<Registration> registrations;
    private List<Feedback> feedbacks;

    public Student(String id, String name, String email, String password) {
        super(id, name, email, password, Role.STUDENT);
        this.registrations = new ArrayList<>();
        this.feedbacks = new ArrayList<>();
    }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public List<Registration> getRegistrations() { return registrations; }
    public void addRegistration(Registration registration) { this.registrations.add(registration); }

    public List<Feedback> getFeedbacks() { return feedbacks; }
    public void addFeedback(Feedback feedback) { this.feedbacks.add(feedback); }
}
