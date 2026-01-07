package model;

import java.io.*;
import java.util.*;

public class Payment extends ObjectPlus implements Serializable {
    private String paymentId;
    private Date paymentDate;
    private double subtotalAmount;
    private static final double TAX_PERCENTAGE = 0.25;
    private double serviceFee;
    private Room room;
    private Guest guest;

    public Payment(String paymentId, Date paymentDate, double subtotalAmount, double serviceFee, Room room, Guest guest) {
        super();
        if (paymentId == null || paymentDate == null || room == null || guest == null)
            throw new IllegalArgumentException("Fields cannot be null");

        this.paymentId = paymentId;
        this.paymentDate = paymentDate;
        this.subtotalAmount = subtotalAmount;
        this.serviceFee = serviceFee;
        this.room = room;
        this.guest = guest;

        room.addPayment(this);
        guest.addPayment(this);
    }

    public static java.util.Set<Payment> getExtent() {
        return java.util.Collections.unmodifiableSet(
                new java.util.LinkedHashSet<>(ObjectPlus.getExtent(Payment.class))
        );
    }

    public Room getRoom() {
        return room;
    }
    public Guest getGuest() {
        return guest;
    }

    ///////////////
    public void delete() {
        if (room != null) {
            room.removePayment(this);
            room = null;
        }
        if (guest != null) {
            guest.removePayment(this);
            guest = null;
        }
        ObjectPlus.removeFromExtent(this);
    }
    /////////////
    //GETTER & SETTER

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        if (paymentId == null || paymentId.isEmpty()) throw new IllegalArgumentException("paymentId cannot be null or empty");
        this.paymentId = paymentId;
    }

    public Date getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(Date paymentDate) {
        if (paymentDate == null) throw new IllegalArgumentException("paymentDate cannot be null");
        this.paymentDate = paymentDate;
    }

    public double getSubtotalAmount() {
        return subtotalAmount;
    }

    public void setSubtotalAmount(double subtotalAmount) {
        if (subtotalAmount < 0) throw new IllegalArgumentException("subtotalAmount cannot be negative");
        this.subtotalAmount = subtotalAmount;
    }

    public double getServiceFee() {
        return serviceFee;
    }

    public void setServiceFee(double serviceFee) {
        if (serviceFee < 0) throw new IllegalArgumentException("serviceFee cannot be negative");
        this.serviceFee = serviceFee;
    }

    ////////////////////
    //DERIVED
    public double getTotalAmount() {
        return subtotalAmount + (subtotalAmount * TAX_PERCENTAGE) + serviceFee;
    }

    ///////////////
    //METHODS

    public boolean isCompleted() {
        return paymentDate != null;
    }

    public String calculateTotalAmount() {
        return "Total Amount (including tax and service fee): " + getTotalAmount();
    }


}
