package models;

import java.util.ArrayList;
import java.util.List;

public class Registration {
    private String id;
    private Student student;
    private TripProposal trip;
    private String status; // PENDING, APPROVED, REJECTED
    private List<Document> documents;
    private String paymentStatus; // Pending, Partial, Paid
    private List<Receipt> receipts;

    public Registration(String id, Student student, TripProposal trip, Document document) {
        this.id = id;
        this.student = student;
        this.trip = trip;
        this.documents = new ArrayList<>();
        if (document != null) {
            this.documents.add(document);
            document.setRegistration(this);
        }
        this.status = "PENDING";
        this.paymentStatus = "Pending";
        this.receipts = new ArrayList<>();
    }

    public String getId() { return id; }
    public Student getStudent() { return student; }
    public TripProposal getTrip() { return trip; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Document> getDocuments() { return documents; }
    // Backward compatibility method
    public Document getDocument() { return documents.isEmpty() ? null : documents.get(0); }
    public void addDocument(Document document) { 
        this.documents.add(document); 
        document.setRegistration(this);
    }
    
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    
    public List<Receipt> getReceipts() { return receipts; }
    public void addReceipt(Receipt receipt) { this.receipts.add(receipt); }
    
    @Override
    public String toString() {
        return student.getName() + " - " + trip.getDestination() + " [" + status + "]";
    }
}
