package models;

public class Feedback {
    private String id;
    private TripProposal trip;
    private Student student;
    private int rating; // 1 to 5
    private String comments;

    public Feedback(String id, TripProposal trip, Student student, int rating, String comments) {
        this.id = id;
        this.trip = trip;
        this.student = student;
        this.rating = rating;
        this.comments = comments;
    }

    public TripProposal getTrip() { return trip; }
    public Student getStudent() { return student; }
    public int getRating() { return rating; }
    public String getComments() { return comments; }
}
