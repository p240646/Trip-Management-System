package models;

import java.util.Date;

public class TripAssignment {
    private String id;
    private TripProposal trip;
    private Driver driver;
    private String vehicleDetails;
    private Date departureTime;
    private Date returnTime;

    public TripAssignment(String id, TripProposal trip, Driver driver, String vehicleDetails) {
        this.id = id;
        this.trip = trip;
        this.driver = driver;
        this.vehicleDetails = vehicleDetails;
    }

    public TripProposal getTrip() { return trip; }
    public Driver getDriver() { return driver; }
    public String getVehicleDetails() { return vehicleDetails; }

    public Date getDepartureTime() { return departureTime; }
    public void setDepartureTime(Date departureTime) { this.departureTime = departureTime; }

    public Date getReturnTime() { return returnTime; }
    public void setReturnTime(Date returnTime) { this.returnTime = returnTime; }
}
