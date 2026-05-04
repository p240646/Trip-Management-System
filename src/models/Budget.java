package models;

public class Budget {
    private String id;
    private TripProposal trip;
    private double totalExpectedCost;
    private double totalCollected;

    public Budget(String id, TripProposal trip) {
        this.id = id;
        this.trip = trip;
        this.totalExpectedCost = trip.getCostPerStudent() * trip.getMaxSeats();
        this.totalCollected = 0.0;
    }

    public void addPayment(double amount) {
        this.totalCollected += amount;
    }

    public double getPendingAmount() {
        return totalExpectedCost - totalCollected;
    }

    public TripProposal getTrip() { return trip; }
    public double getTotalCollected() { return totalCollected; }
    public double getTotalExpectedCost() { return totalExpectedCost; }
}
