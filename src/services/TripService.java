package services;

import models.*;

import java.util.ArrayList;
import java.util.List;

public class TripService {
    private List<TripProposal> trips;
    private List<Registration> registrations;
    private List<ApprovalWorkflow> approvalWorkflows;
    private List<Budget> budgets;
    private NotificationService notificationService;

    public TripService(NotificationService notificationService) {
        this.trips = new ArrayList<>();
        this.registrations = new ArrayList<>();
        this.approvalWorkflows = new ArrayList<>();
        this.budgets = new ArrayList<>();
        this.notificationService = notificationService;
    }

    public TripProposal proposeTrip(String destination, String dates, String purpose, double cost, int maxSeats, Teacher creator) {
        String id = "TRIP-" + (trips.size() + 1);
        TripProposal proposal = new TripProposal(id, destination, dates, purpose, cost, maxSeats, creator);
        proposal.setStatus(TripStatus.PENDING_HOD);
        trips.add(proposal);

        ApprovalWorkflow workflow = new ApprovalWorkflow("WF-" + id, proposal);
        approvalWorkflows.add(workflow);
        
        // Synchronize UML Relationships
        proposal.setApprovalWorkflow(workflow);
        if (creator != null) {
            creator.addProposedTrip(proposal);
        }

        return proposal;
    }

    public List<TripProposal> getAllTrips() {
        return trips;
    }

    public List<TripProposal> getTripsByCreator(Teacher creator) {
        List<TripProposal> result = new ArrayList<>();
        for (TripProposal t : trips) {
            if (t.getCreator().getId().equals(creator.getId())) {
                result.add(t);
            }
        }
        return result;
    }

    public List<ApprovalWorkflow> getPendingHODApprovals() {
        List<ApprovalWorkflow> result = new ArrayList<>();
        for (ApprovalWorkflow wf : approvalWorkflows) {
            if (wf.getTrip().getStatus() == TripStatus.PENDING_HOD) {
                result.add(wf);
            }
        }
        return result;
    }

    public List<ApprovalWorkflow> getPendingAdminApprovals() {
        List<ApprovalWorkflow> result = new ArrayList<>();
        for (ApprovalWorkflow wf : approvalWorkflows) {
            if (wf.getTrip().getStatus() == TripStatus.PENDING_ADMIN) {
                result.add(wf);
            }
        }
        return result;
    }

    public void processHODApproval(ApprovalWorkflow workflow, HOD hod, boolean approved, String comments) {
        workflow.hodDecision(hod, approved, comments);
        notificationService.sendNotification("HOD Decision: " + (approved ? "Approved" : "Rejected"), workflow.getTrip().getCreator(), "In-App");
    }

    public void processAdminApproval(ApprovalWorkflow workflow, Admin admin, boolean approved, String comments) {
        workflow.adminDecision(admin, approved, comments);
        notificationService.sendNotification("Admin Decision: " + (approved ? "Approved" : "Rejected"), workflow.getTrip().getCreator(), "Email");
        if (approved) {
            Budget budget = new Budget("BUD-" + workflow.getTrip().getId(), workflow.getTrip());
            budgets.add(budget);
            workflow.getTrip().setBudget(budget); // Synchronize
        }
    }

    public List<TripProposal> getUpcomingTrips() {
        List<TripProposal> result = new ArrayList<>();
        for (TripProposal t : trips) {
            if (t.getStatus() == TripStatus.UPCOMING) {
                result.add(t);
            }
        }
        return result;
    }

    public String registerForTrip(Student student, TripProposal trip, String documentPath) {
        long approvedCount = registrations.stream()
                .filter(r -> r.getTrip().getId().equals(trip.getId()) && r.getStatus().equals("APPROVED"))
                .count();
        
        if (approvedCount >= trip.getMaxSeats()) {
            return "Trip is full.";
        }

        for (Registration r : registrations) {
            if (r.getStudent().getId().equals(student.getId()) && r.getTrip().getId().equals(trip.getId())) {
                return "You are already registered for this trip.";
            }
        }

        Document doc = new Document("DOC-" + (registrations.size() + 1), documentPath, "Consent Form");
        String id = "REG-" + (registrations.size() + 1);
        Registration reg = new Registration(id, student, trip, doc);
        registrations.add(reg);
        
        // Synchronize UML Relationships
        student.addRegistration(reg);
        trip.addRegistration(reg);
        
        notificationService.sendNotification("New student registration for " + trip.getDestination(), trip.getCreator(), "In-App");
        return "Registration successful. Pending approval.";
    }

    public List<Registration> getPendingRegistrationsForTeacher(Teacher teacher) {
        List<Registration> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getTrip().getCreator().getId().equals(teacher.getId()) && r.getStatus().equals("PENDING")) {
                result.add(r);
            }
        }
        return result;
    }

    public void approveRegistration(Registration reg) {
        reg.setStatus("APPROVED");
        reg.getDocument().setVerified(true);
        notificationService.sendNotification("Your registration for " + reg.getTrip().getDestination() + " was APPROVED.", reg.getStudent(), "Email");
        
        // Add fee to budget
        for (Budget b : budgets) {
            if (b.getTrip().getId().equals(reg.getTrip().getId())) {
                b.addPayment(reg.getTrip().getCostPerStudent()); // Simulating immediate payment
            }
        }
    }

    public void rejectRegistration(Registration reg) {
        reg.setStatus("REJECTED");
        notificationService.sendNotification("Your registration for " + reg.getTrip().getDestination() + " was REJECTED.", reg.getStudent(), "Email");
    }

    // Driver & Trip Assignments
    private List<TripAssignment> assignments = new ArrayList<>();

    public void assignDriver(TripProposal trip, Driver driver, String vehicleDetails) {
        TripAssignment assignment = new TripAssignment("TA-" + (assignments.size() + 1), trip, driver, vehicleDetails);
        assignments.add(assignment);
        
        // Synchronize
        trip.setTripAssignment(assignment);
        driver.addAssignment(assignment);
        
        notificationService.sendNotification("You have been assigned to drive to " + trip.getDestination(), driver, "In-App");
    }

    public List<TripAssignment> getAssignmentsForDriver(Driver driver) {
        List<TripAssignment> result = new ArrayList<>();
        for (TripAssignment ta : assignments) {
            if (ta.getDriver().getId().equals(driver.getId())) {
                result.add(ta);
            }
        }
        return result;
    }

    public TripAssignment getAssignmentForTrip(TripProposal trip) {
        for (TripAssignment ta : assignments) {
            if (ta.getTrip().getId().equals(trip.getId())) {
                return ta;
            }
        }
        return null;
    }

    // Feedback
    private List<Feedback> feedbacks = new ArrayList<>();

    public void markTripCompleted(TripProposal trip) {
        trip.setStatus(TripStatus.COMPLETED);
        notificationService.sendNotification("The trip to " + trip.getDestination() + " is now COMPLETED.", trip.getCreator(), "In-App");
    }

    public void submitFeedback(Student student, TripProposal trip, int rating, String comments) {
        Feedback f = new Feedback("FB-" + (feedbacks.size() + 1), trip, student, rating, comments);
        feedbacks.add(f);
        
        // Synchronize
        student.addFeedback(f);
        trip.addFeedback(f);
    }

    public List<TripProposal> getCompletedTripsForStudent(Student student) {
        List<TripProposal> result = new ArrayList<>();
        for (Registration r : registrations) {
            if (r.getStudent().getId().equals(student.getId()) && r.getTrip().getStatus() == TripStatus.COMPLETED) {
                result.add(r.getTrip());
            }
        }
        return result;
    }

    // Budget
    public Budget getBudgetForTrip(TripProposal trip) {
        for (Budget b : budgets) {
            if (b.getTrip().getId().equals(trip.getId())) {
                return b;
            }
        }
        return null;
    }
}
