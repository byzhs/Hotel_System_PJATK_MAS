package model;

import java.io.Serializable;
import java.time.LocalDate;

public class RestaurantReservation extends ObjectPlus implements Serializable {
    private String reservationId;
    private int tableNumber;
    private LocalDate reservationDate;
    private String timeSlot;
    private int numberOfServing;
    private Guest guest;

    public RestaurantReservation(String reservationId, int tableNumber, LocalDate reservationDate,
                                 String timeSlot, int numberOfServing, Guest guest) {
        super();
        setReservationId(reservationId);
        setTableNumber(tableNumber);
        setReservationDate(reservationDate);
        setTimeSlot(timeSlot);
        setNumberOfServing(numberOfServing);

        if (guest == null) throw new IllegalArgumentException("Guest cannot be null");
        this.guest = guest;
        guest.addReservation(this);
    }

    public static java.util.List<RestaurantReservation> getExtent() {
        return ObjectPlus.getExtent(RestaurantReservation.class);
    }

    ////////////
    //GUEST
    ////////////

    public void delete() {
        if (guest != null) {
            guest.removeReservation(this);
            guest = null;
        }
        ObjectPlus.removeFromExtent(this);
    }

    /////////////////
    // GETTER & SETTER

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        if (reservationId == null || reservationId.isEmpty()) throw new IllegalArgumentException("reservationId cannot be null or empty");
        this.reservationId = reservationId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        if (tableNumber <= 0) throw new IllegalArgumentException("tableNumber must be positive");
        this.tableNumber = tableNumber;
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public void setReservationDate(LocalDate reservationDate) {
        if (reservationDate == null) {
            throw new IllegalArgumentException("Reservation date cannot be null");
        }
        this.reservationDate = reservationDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        if (timeSlot == null || timeSlot.isEmpty()) throw new IllegalArgumentException("timeSlot cannot be null or empty");
        this.timeSlot = timeSlot;
    }

    public int getNumberOfServing() {
        return numberOfServing;
    }

    public void setNumberOfServing(int numberOfServing) {
        if (numberOfServing <= 0) throw new IllegalArgumentException("numberOfServing must be positive");
        this.numberOfServing = numberOfServing;
    }

    ////////cons
    public Guest getGuest() {
        return guest;
    }

    public void setGuest(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be null");
        }

        if (this.guest != null && this.guest != guest) {
            this.guest.removeReservation(this);
        }

        this.guest = guest;

        if (!guest.getReservations().contains(this)) {
            guest.addReservation(this);
        }
    }

    public void removeGuest() {
        if (this.guest != null) {
            Guest oldGuest = this.guest;
            this.guest = null;
            oldGuest.removeReservation(this);
        }
    }

    ////////
    /// METHOD
    public String getReservationDetails() {
        return "Reservation " + reservationId + ": Table " + tableNumber + ", Date " + reservationDate +
                ", Time: " + timeSlot + ", Serving: " + numberOfServing;
    }


}
