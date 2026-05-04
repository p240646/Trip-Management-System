package models;

import java.util.Date;

public class Receipt {
    private String id;
    private Registration registration;
    private double amountPaid;
    private Date paymentDate;

    public Receipt(String id, Registration registration, double amountPaid) {
        this.id = id;
        this.registration = registration;
        this.amountPaid = amountPaid;
        this.paymentDate = new Date();
    }

    public String getId() { return id; }
    public Registration getRegistration() { return registration; }
    public double getAmountPaid() { return amountPaid; }
    public Date getPaymentDate() { return paymentDate; }
}
