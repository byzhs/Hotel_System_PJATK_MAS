package model;

import java.io.*;
import java.util.*;

public class Booking extends ObjectPlus implements Serializable {

    private String bookingId;
    private Date checkInDate;
    private Date checkOutDate;
    private int numberOfGuests;
    private BookingStatus bookingStatus;
    private final Set<Service> services = new HashSet<>();
    private Guest guest;


    public Booking(String bookingId, Date checkInDate, Date checkOutDate, int numberOfGuests, BookingStatus bookingStatus, Guest guest) {
        super();
        if (bookingId == null || checkInDate == null || checkOutDate == null || guest == null)
            throw new IllegalArgumentException("Booking fields cannot be null");
        if (checkInDate == null || checkOutDate == null) throw new IllegalArgumentException("dates required");
        if (!checkInDate.before(checkOutDate)) throw new IllegalArgumentException("check-in before check-out");
        if (numberOfGuests <= 0) {
            throw new IllegalArgumentException("Number of guests must be greater than 0.");
        }

        this.bookingId = bookingId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.bookingStatus = Objects.requireNonNull(bookingStatus, "status");
        setGuest(guest);
    }


    public static java.util.Set<Booking> getExtent() {
        return java.util.Collections.unmodifiableSet(
                new java.util.LinkedHashSet<>(ObjectPlus.getExtent(Booking.class))
        );
    }

    public void delete() {
        for (Service s : new java.util.HashSet<>(services)) {
            s.removeBooking(this);
        }
        services.clear();

        if (guest != null) {
            guest._unlinkBooking(this);
            guest = null;
        }

        ObjectPlus.removeFromExtent(this);
    }

    ////////////
    //GUEST
    /////////////

    public Guest getGuest() {
        return guest;
    }

    public void setGuest(Guest newGuest) {
        if (newGuest == null) throw new IllegalArgumentException("guest required");
        if (this.guest == newGuest) return;

        if (this.guest != null) {
            this.guest._unlinkBooking(this);
        }
        this.guest = newGuest;
        this.guest._linkBooking(this);
    }

    /////////
    //SERVICE PART
    ////////

    public void addService(Service service) {
        if (service == null) throw new IllegalArgumentException("Service cannot be null");
        if (services.add(service)) service.addBooking(this);
        touchPending();
    }

    public void removeService(Service service) {
        if (service == null) throw new IllegalArgumentException("Service to remove cannot be null");
        if (services.remove(service)) service.removeBooking(this);
        touchPending();
    }

    public Set<Service> getServices() {
        return Collections.unmodifiableSet(services);
    }

    public void completePayment() {
        if (bookingStatus == BookingStatus.CANCELLED)
            throw new IllegalStateException("Cancelled booking cannot be confirmed");

        bookingStatus = BookingStatus.CONFIRMED;
    }

    public void cancelBooking() {
        bookingStatus = BookingStatus.CANCELLED;
    }


    /////////////////
    //GETTER & SETTER

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        if (bookingId == null || bookingId.isEmpty()) throw new IllegalArgumentException("bookingId cannot be null or empty");
        this.bookingId = bookingId;
    }

    public Date getCheckInDate() {
        return checkInDate;
    }


    public void setCheckInDate(Date d) {
        if (d == null) throw new IllegalArgumentException();
        if (!d.before(this.checkOutDate)) throw new IllegalArgumentException("check-in before check-out");
        this.checkInDate = d;
        touchPending();
    }

    public Date getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(Date d) {
        if (d == null) throw new IllegalArgumentException();
        if (!this.checkInDate.before(d)) throw new IllegalArgumentException("check-in before check-out");
        this.checkOutDate = d;
        touchPending();
    }


    public int getNumberOfGuests() {
        return numberOfGuests;
    }
    public void setNumberOfGuests(int n) {
        if (n <= 0) throw new IllegalArgumentException();
        this.numberOfGuests = n;
        touchPending();
    }

    public void setBookingStatus(BookingStatus s) { this.bookingStatus = Objects.requireNonNull(s); }


    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setStatus(BookingStatus status) {
        if (status == null) throw new IllegalArgumentException("status cannot be null");
        this.bookingStatus = status;
    }

    //////////////
    //METHOD
    /////////////

    public int calculateStayDuration() {
        long millis = checkOutDate.getTime() - checkInDate.getTime();
        return (int) (millis / (1000 * 60 * 60 * 24));
    }

    public String getStatusMessage() {
        return "Current status: " + bookingStatus;
    }

    public void viewBooking() {
        System.out.println("Booking ID: " + bookingId +
                ", Check-in: " + checkInDate +
                ", Check-out: " + checkOutDate +
                ", Guests: " + numberOfGuests +
                ", Status: " + bookingStatus +
                ", Services: " + services.size());
    }

    public boolean isCheckedIn(Date currentDate) {
        return currentDate != null && !currentDate.before(checkInDate);
    }

    public boolean isCheckedOut(Date currentDate) {
        return currentDate != null && currentDate.after(checkOutDate);
    }

    public void cancelCheckIn() {
        if (bookingStatus == BookingStatus.CONFIRMED) {
            bookingStatus = BookingStatus.CANCELLED;
        }
    }

    public static java.util.List<Booking> getExtentList() {
        return ObjectPlus.getExtent(Booking.class);
    }

    private void touchPending() {
        if (bookingStatus != BookingStatus.CANCELLED) {
            bookingStatus = BookingStatus.PENDING;
        }
    }

    @Override
    public String toString() {
        return bookingId;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking)) return false;
        Booking booking = (Booking) o;
        return Objects.equals(bookingId, booking.bookingId);
    }
    @Override public int hashCode() { return Objects.hash(bookingId); }

}

