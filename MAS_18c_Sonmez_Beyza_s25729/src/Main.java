// Main.java

import model.*;

import java.sql.Date;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        try {
            Guest g1 = new Guest("G001", "Alice", "alice@mail.com", "111");
            Guest g2 = new Guest("G002", "Bob", "bob@mail.com", "222");
            Guest g3 = new Guest("G003", "Diana", "diana@mail.com", "333");

            Room r1 = new Room("201", 2, RoomType.SINGLE, 100);
            Room r2 = new Room("202", 2, RoomType.DOUBLE, 150);

            Payment p1 = new Payment("P101", new Date(System.currentTimeMillis()), 80, 10, r1, g1);
            Payment p2 = new Payment("P102", new Date(System.currentTimeMillis()), 90, 15, r1, g1);
            Payment p3 = new Payment("P103", new Date(System.currentTimeMillis()), 120, 20, r2, g2);
            Payment p4 = new Payment("P104", new Date(System.currentTimeMillis()), 60, 5, r1, g2);
            Payment p5 = new Payment("P105", new Date(System.currentTimeMillis()), 70, 8, r2, g3);
            Payment p6 = new Payment("P106", new Date(System.currentTimeMillis()), 55, 5, r2, g1);

            Booking b1 = new Booking("B101", Date.valueOf(LocalDate.now()), Date.valueOf(LocalDate.now().plusDays(3)), 2, BookingStatus.CONFIRMED, g1);
            Booking b2 = new Booking("B102", Date.valueOf(LocalDate.now()), Date.valueOf(LocalDate.now().plusDays(2)), 1, BookingStatus.CONFIRMED, g2);
            g1.addBooking(b1);
            g2.addBooking(b2);

            Activity a1 = new Activity("A1001", "Yoga", 2, new Date(System.currentTimeMillis()), "Studio") {
                public String getDescription() {
                    return "Yoga Activity";
                }
            };
            a1.addHobbyPart("Stretching", "Tom", true);
            a1.addGuest(g1);
            a1.addGuest(g2);
            if (!a1.isFullyBooked()) {
                a1.addGuest(g3);
            }

            ServiceType st1 = new PrivateRoom("ST1001", "Deluxe", true, "Spa", "Wing A", "302");
            Service svc1 = new GroomingService("SVC001", "Haircut", 40, 30, GroomingType.HAIRCUT, st1);
            b1.addService(svc1);

            RestaurantReservation rr1 = new RestaurantReservation("RR001", 5, LocalDate.of(2025, 12, 24), "19:00", 2, g1);
            RestaurantReservation rr2 = new RestaurantReservation("RR002", 4, LocalDate.of(2025, 11, 24), "18:00", 2, g1);

            System.out.println("\n=== CHECK CONSTRAINTS ===");
            System.out.println("Guests: " + Guest.getExtent().size());
            System.out.println("Rooms: " + Room.getExtent().size());
            System.out.println("Payments: " + Payment.getExtent().size());
            System.out.println("Bookings: " + Booking.getExtent().size());
            System.out.println("Activities: " + Activity.getExtent().size());
            System.out.println("Restaurant Reservations: " + RestaurantReservation.getExtent().size());
            System.out.println("Services: " + Service.getExtent().size());
            System.out.println("ServiceTypes: " + ServiceType.getExtent().size());

            for (Guest g : Guest.getExtent()) {
                if (g.getPayments().isEmpty()) System.out.println("WARNING: Guest " + g.getGuestId() + " has no payments.");
            }

            for (Room r : Room.getExtent()) {
                if (r.getPayments().isEmpty()) System.out.println("WARNING: Room " + r.getRoomNumber() + " has no payments.");
            }

            for (Activity a : Activity.getExtent()) {
                if (a.getGuests().size() > a.getCapacity()) System.out.println("WARNING: Activity " + a.getActivityId() + " is over capacity.");
            }

            for (Booking b : Booking.getExtent()) {
                if (b.getNumberOfGuests() <= 0) System.out.println("WARNING: Booking " + b.getBookingId() + " has invalid guest count.");
            }

            for (Service s : Service.getExtent()) {
                if (s.getServiceType() == null) System.out.println("WARNING: Service " + s.getServiceId() + " has no ServiceType.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
