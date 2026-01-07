package model;

import java.io.*;
import java.util.*;

public class Guest extends ObjectPlus implements Serializable {

    private String guestId;
    private String name;
    private String email;
    private String phoneNumber;
    private static final Set<String> usedGuestKeys = new HashSet<>();
    private static final Set<String> usedGuestIds = new HashSet<>();
    private static final Set<String> usedEmails = new HashSet<>();

    private final Map<String, java.util.LinkedHashSet<Booking>> bookingsByEmail = new java.util.LinkedHashMap<>();
    private List<RestaurantReservation> restaurantReservations = new ArrayList<>();

    private List<Payment> payments = new ArrayList<>();
    private Set<Activity> activities = new HashSet<>();

    private static List<Guest> guestList = new ArrayList<>();

    public Guest(String guestId, String name, String email, String phoneNumber) {
        super();
        if (guestId == null || name == null || email == null || phoneNumber == null)
            throw new IllegalArgumentException("Guest fields must not be null");

        this.guestId = guestId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;

        bookingsByEmail.putIfAbsent(this.email, new java.util.LinkedHashSet<>());


    }

    public java.util.Set<Booking> getAllBookings() {
        return java.util.Collections.unmodifiableSet(
                bookingsByEmail.getOrDefault(this.email, new java.util.LinkedHashSet<>())
        );
    }

    void _linkBooking(Booking b) {
        bookingsByEmail.computeIfAbsent(this.email, k -> new java.util.LinkedHashSet<>()).add(b);
    }

    void _unlinkBooking(Booking b) {
        java.util.Set<Booking> set = bookingsByEmail.get(this.email);
        if (set != null) set.remove(b);
    }

    public void addBooking(Booking b) {
        if (b == null) throw new IllegalArgumentException("booking null");
        if (b.getGuest() != this) { b.setGuest(this); return; }
        _linkBooking(b);
    }

    public void removeBooking(Booking b) {
        if (b == null) return;
        java.util.Set<Booking> set = bookingsByEmail.getOrDefault(this.email, new java.util.LinkedHashSet<>());
        if (set.size() <= 1) {
            throw new IllegalStateException("Guest must have at least one booking (1..*)");
        }
        if (b.getGuest() == this) {
            b.delete();
        } else {
            _unlinkBooking(b);
        }
    }

    /////////////
    //activity
    ///////////

    public void addActivity(Activity activity) {
        if (activity == null) throw new IllegalArgumentException("Activity cannot be null");
        if (activities.contains(activity)) return;
        if (activity.isFullyBooked()) return;
        activities.add(activity);
        activity.addGuest(this);
    }

    public void removeActivity(Activity activity) {
        if (activity == null) {
            throw new IllegalArgumentException("Activity to remove cannot be null");
        }
        if (activities.remove(activity)) {
            activity.removeGuest(this);
        }
    }

    public Set<Activity> getActivities() {
        return Collections.unmodifiableSet(activities);
    }

    //////////////////
    //payment
    ///////////
    public void addPayment(Payment payment) {
        if (payment != null && !payments.contains(payment)) {
            payments.add(payment);
        }
    }

    public void removePayment(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("Payment to remove cannot be null");
        }
        //buraya bakmam lazım removelamıştı avoid cascade
        if (payments.size() <= 1) {
            throw new IllegalStateException("Guest must have at least one payment.");
        }
        payments.remove(payment);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
    /////////////////////
    //restaurantreservation
    ////////////////
    public void addReservation(RestaurantReservation reservation) {
        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null");
        }
        if (!restaurantReservations.contains(reservation)) {
            restaurantReservations.add(reservation);
            reservation.setGuest(this);
            sortReservations();
        }
    }

    public void removeReservation(RestaurantReservation reservation) {
        if (reservation == null) return;
        if (restaurantReservations.remove(reservation)) {
            if (reservation.getGuest() == this) {
                reservation.removeGuest();
            }
        }
    }

    private void sortReservations() {
        restaurantReservations.sort
                (Comparator.comparing(RestaurantReservation::getReservationDate));
    }

    public List<RestaurantReservation> getReservations() {
        return Collections.unmodifiableList(restaurantReservations);
    }

    //karisik
    public void delete() {
        for (Activity a : new java.util.HashSet<>(activities)) {
            removeActivity(a);
        }
        for (Payment p : new java.util.ArrayList<>(payments)) {
            p.delete();
        }
        payments.clear();

        for (RestaurantReservation r : new java.util.ArrayList<>(restaurantReservations)) {
            r.delete();
        }
        restaurantReservations.clear();
        usedGuestKeys.remove(generateKey(this.guestId, this.email));
        usedGuestIds.remove(this.guestId);
        usedEmails.remove(this.email);

        ObjectPlus.removeFromExtent(this);
    }

    ///////////////////////////////////

    public String getGuestId() {
        return guestId;
    }

    public void setGuestId(String guestId) {
        if (guestId == null || guestId.isEmpty()) throw new IllegalArgumentException("guestId cannot be null or empty");
        this.guestId = guestId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("name cannot be null or empty");
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String newEmail) {
        if (newEmail == null || newEmail.isBlank()) throw new IllegalArgumentException("email required");
        if (Objects.equals(this.email, newEmail)) return;

        Set<Booking> current = bookingsByEmail.getOrDefault(this.email, new LinkedHashSet<>());
        bookingsByEmail.remove(this.email);
        this.email = newEmail;
        bookingsByEmail.putIfAbsent(this.email, new LinkedHashSet<>());
        bookingsByEmail.get(this.email).addAll(current);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) throw new IllegalArgumentException("phoneNumber cannot be null or empty");
        this.phoneNumber = phoneNumber;
    }

    private static String generateKey(String guestId, String email) {
        return guestId + "|" + email;
    }

    // Methods
    public void bookRoom(Room room) {
        if (room != null && room.isAvailable()) {
            room.markAsBooked();
            System.out.println(name + " booked room " + room.getRoomNumber());
        } else {
            System.out.println("Room is not available.");
        }
    }

    public void cancelBooking(Room room) {
        if (room != null && !room.isAvailable()) {
            room.markAsAvailable();
            System.out.println(name + " cancelled booking for room " + room.getRoomNumber());
        }
    }

    public void makePayment(Payment payment) {
        if (payment != null) {
            System.out.println(name + " made a payment of " + payment.getTotalAmount());
        }
    }

    public void reserveRestaurant(String restaurantName) {
        System.out.println(name + " reserved a table at " + restaurantName);
    }

    public void attendActivity(String activityTitle) {
        System.out.println(name + " is attending activity: " + activityTitle);
    }

    @Override
    public String toString() {
        return guestId + " - " + name;
    }

    public static java.util.Set<Guest> getExtent() {
        return new java.util.LinkedHashSet<>(ObjectPlus.getExtent(Guest.class));
    }

    public static List<Guest> getGuests() {
        return Collections.unmodifiableList(guestList);
    }

    public void addToExtent(Guest guest) {
        if (guest == null) throw new IllegalArgumentException("guest cannot be null");
        if (getGuests().contains(guest)) throw new RuntimeException("you cannot add the same guest");
        guestList.add(guest);
    }

    public void removeFromExtent(Guest guest) {
        if (guest == null) throw new IllegalArgumentException("guest cannot be null");
        if (!getGuests().contains(guest)) throw new RuntimeException("you cannot remove something that doesn't exist");
        guestList.remove(guest);
    }


    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Guest)) return false;
        Guest guest = (Guest) o;
        return Objects.equals(guestId, guest.guestId);
    }
    @Override public int hashCode() { return Objects.hash(guestId); }


    public static void rebuildIndexes() {
        usedGuestIds.clear();
        usedEmails.clear();
        usedGuestKeys.clear();
        for (Guest g : ObjectPlus.getExtent(Guest.class)) {
            if (!usedGuestIds.add(g.getGuestId()))
                throw new IllegalStateException("Duplicate guestId: " + g.getGuestId());
            if (!usedEmails.add(g.getEmail()))
                throw new IllegalStateException("Duplicate email: " + g.getEmail());
            usedGuestKeys.add(generateKey(g.getGuestId(), g.getEmail()));
        }
    }

}

