package models;

import java.util.Date;

public class ApprovalWorkflow {
    private String id;
    private TripProposal trip;
    private HOD hod;
    private Admin admin;
    private String hodComments;
    private String adminComments;
    private Date hodDecisionDate;
    private Date adminDecisionDate;

    public ApprovalWorkflow(String id, TripProposal trip) {
        this.id = id;
        this.trip = trip;
    }

    public void hodDecision(HOD hod, boolean approved, String comments) {
        this.hod = hod;
        this.hodComments = comments;
        this.hodDecisionDate = new Date();
        if (approved) {
            trip.setStatus(TripStatus.PENDING_ADMIN);
        } else {
            trip.setStatus(TripStatus.DRAFT);
        }
    }

    public void adminDecision(Admin admin, boolean approved, String comments) {
        this.admin = admin;
        this.adminComments = comments;
        this.adminDecisionDate = new Date();
        if (approved) {
            trip.setStatus(TripStatus.UPCOMING);
        } else {
            trip.setStatus(TripStatus.DRAFT);
        }
    }

    public TripProposal getTrip() { return trip; }
    public String getHodComments() { return hodComments; }
    public String getAdminComments() { return adminComments; }
}
