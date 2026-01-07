package model;

import java.io.*;
import java.util.*;

public class Room extends ObjectPlus implements Serializable {
    private String roomNumber;
    private int floor;
    private RoomType roomType;
    private double pricePerNight;
    private boolean isAvailable;
    private static final Set<String> usedRoomNumbers = new HashSet<>();

    private List<Payment> payments = new ArrayList<>();

    public Room(String roomNumber, int floor, RoomType roomType, double pricePerNight) {
        super();
        setRoomNumber(roomNumber);
        setFloor(floor);
        setRoomType(roomType);
        setPricePerNight(pricePerNight);
        this.isAvailable = true;
    }

    public static java.util.List<Room> getExtent() {
        return ObjectPlus.getExtent(Room.class);
    }


    ///////////
    //PAYMENT
    //////////

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
    public void addPayment(Payment payment) {
        if (payment != null && !payments.contains(payment)) {
            payments.add(payment);
        }
    }

    public void removePayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment to remove cannot be null");
        }
        if (payments.size() <= 1) {
            throw new IllegalStateException("Room must have at least one payment.");
        }
        payments.remove(payment);
    }

    /////////////////////

    public void delete() {
        usedRoomNumbers.remove(this.roomNumber);

        for (Payment p : new java.util.ArrayList<>(payments)) {
            p.delete();
        }
        payments.clear();

        ObjectPlus.removeFromExtent(this);
    }


    /////////////////
    //GETTER & SETTER

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number cannot be null or empty.");
        }
        if (usedRoomNumbers.contains(roomNumber) && !roomNumber.equals(this.roomNumber)) {
            throw new IllegalArgumentException("Room number must be unique: " + roomNumber);
        }
        if (this.roomNumber != null) {
            usedRoomNumbers.remove(this.roomNumber);
        }
        this.roomNumber = roomNumber;
        usedRoomNumbers.add(roomNumber);
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        if (roomType == null) throw new IllegalArgumentException("roomType cannot be null");
        this.roomType = roomType;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(double pricePerNight) {
        if (pricePerNight < 0) throw new IllegalArgumentException("pricePerNight cannot be negative");
        this.pricePerNight = pricePerNight;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    /////////
    //METHODS

    public void markAsBooked() {
        isAvailable = false;
    }

    public void markAsAvailable() {
        isAvailable = true;
    }


    public static void rebuildIndexes() {
        usedRoomNumbers.clear();
        for (Room r : ObjectPlus.getExtent(Room.class)) {
            if (!usedRoomNumbers.add(r.getRoomNumber()))
                throw new IllegalStateException("Duplicate roomNumber: " + r.getRoomNumber());
        }
    }


}
