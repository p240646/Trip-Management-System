package models;

import java.util.ArrayList;
import java.util.List;

public class TripProposal {
    private String id;
    private String destination;
    private String travelDates;
    private String purpose;
    private double costPerStudent;
    private int maxSeats;
    private TripStatus status;
    private User creator;
    
    private List<Registration> registrations;
    private ApprovalWorkflow approvalWorkflow;
    private Budget budget;
    private TripAssignment tripAssignment;
    private List<Feedback> feedbacks;

    public TripProposal(String id, String destination, String travelDates, String purpose, double costPerStudent, int maxSeats, User creator) {
        this.id = id;
        this.destination = destination;
        this.travelDates = travelDates;
        this.purpose = purpose;
        this.costPerStudent = costPerStudent;
        this.maxSeats = maxSeats;
        this.creator = creator;
        this.status = TripStatus.DRAFT;
        
        this.registrations = new ArrayList<>();
        this.feedbacks = new ArrayList<>();
        // Note: approvalWorkflow, budget, and tripAssignment can be set via setters later in the workflow.
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getDestination() { return destination; }
    public String getTravelDates() { return travelDates; }
    public double getCostPerStudent() { return costPerStudent; }
    public int getMaxSeats() { return maxSeats; }
    public TripStatus getStatus() { return status; }
    public void setStatus(TripStatus status) { this.status = status; }
    public User getCreator() { return creator; }

    public List<Registration> getRegistrations() { return registrations; }
    public void addRegistration(Registration registration) { this.registrations.add(registration); }

    public ApprovalWorkflow getApprovalWorkflow() { return approvalWorkflow; }
    public void setApprovalWorkflow(ApprovalWorkflow approvalWorkflow) { this.approvalWorkflow = approvalWorkflow; }

    public Budget getBudget() { return budget; }
    public void setBudget(Budget budget) { this.budget = budget; }

    public TripAssignment getTripAssignment() { return tripAssignment; }
    public void setTripAssignment(TripAssignment tripAssignment) { this.tripAssignment = tripAssignment; }

    public List<Feedback> getFeedbacks() { return feedbacks; }
    public void addFeedback(Feedback feedback) { this.feedbacks.add(feedback); }

    @Override
    public String toString() {
        return destination + " (" + travelDates + ") - " + status;
    }
}
