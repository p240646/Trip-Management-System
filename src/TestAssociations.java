import models.*;
import java.util.Date;

public class TestAssociations {
    public static void main(String[] args) {
        System.out.println("--- Testing UML Relationships ---");

        // 1. Create Users
        Teacher teacher = new Teacher("T1", "Dr. Smith", "smith@uni.edu", "pass");
        teacher.setDepartment("Computer Science");

        Student student = new Student("S1", "John Doe", "john@uni.edu", "pass");
        student.setRollNumber("24P-1234");
        student.setDepartment("Computer Science");

        HOD hod = new HOD("H1", "Prof. Alan", "alan@uni.edu", "pass");
        hod.setDepartment("Computer Science");

        // 2. Create a Trip Proposal
        TripProposal trip = new TripProposal("TRIP1", "Naran", "2026-06-10", "Annual Trip", 5000.0, 50, teacher);
        teacher.addProposedTrip(trip); // Link teacher to trip

        // 3. Approval Workflow Link
        ApprovalWorkflow workflow = new ApprovalWorkflow("AW1", trip);
        trip.setApprovalWorkflow(workflow);
        workflow.hodDecision(hod, true, "Looks good!");

        // 4. Budget Creation
        Budget budget = new Budget("B1", trip);
        trip.setBudget(budget);

        // 5. Registration & Documents
        Document doc = new Document("DOC1", "path/to/consent.pdf", "Consent Form");
        Registration reg = new Registration("REG1", student, trip, doc);
        
        // Link Registration to Student and Trip
        student.addRegistration(reg);
        trip.addRegistration(reg);

        // 6. Payment & Receipt (FR-11)
        budget.addPayment(5000.0);
        reg.setPaymentStatus("Paid");
        Receipt receipt = new Receipt("REC1", reg, 5000.0);
        reg.addReceipt(receipt);

        // 7. Output to verify links
        System.out.println("Teacher Name: " + teacher.getName() + " | Dept: " + teacher.getDepartment());
        System.out.println("Teacher's Proposed Trips Count: " + teacher.getProposedTrips().size());
        
        System.out.println("\nTrip Destination: " + trip.getDestination());
        System.out.println("Trip Budget Expected: Rs." + trip.getBudget().getTotalExpectedCost());
        
        System.out.println("\nStudent Registered: " + student.getName() + " (" + student.getRollNumber() + ")");
        System.out.println("Student's Registration Count: " + student.getRegistrations().size());
        
        System.out.println("\nRegistration Payment Status: " + reg.getPaymentStatus());
        System.out.println("Registration Receipts Count: " + reg.getReceipts().size());
        System.out.println("First Receipt Amount Paid: Rs." + reg.getReceipts().get(0).getAmountPaid());
        
        System.out.println("\nDocument linked to Registration: " + doc.getRegistration().getId());
        
        System.out.println("\n--- All relationships successfully tested! ---");
    }
}
