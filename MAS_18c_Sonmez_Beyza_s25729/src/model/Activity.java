package model;

import java.io.*;
import java.util.*;

public abstract class Activity extends ObjectPlus implements Serializable {
    private String activityId;
    private String title;
    private int capacity;
    private Date eventDate;
    private String location;
    private Set<Guest> guests = new HashSet<>();
    private HobbyActivity hobbyPart;
    private WaterActivity waterPart;

    public Activity(String id, String title, int cap, Date eventDate, String location) {
        super();
        this.activityId = id;
        this.title = title;
        this.capacity = cap;
        this.eventDate = eventDate;
        this.location = location;

    }

    public static java.util.Set<Activity> getExtent() {
        return java.util.Collections.unmodifiableSet(
                new java.util.LinkedHashSet<>(ObjectPlus.getExtent(Activity.class))
        );
    }

    public void delete() {
        for (Guest g : new java.util.LinkedHashSet<>(guests)) {
            removeGuest(g);
        }
        removeHobbyPart();
        removeWaterPart();

        ObjectPlus.removeFromExtent(this);
    }

    ////////////////////////////////


    /////////////
    //INHERITANCE PART
    ////////////

    public void removeHobbyPart() {
        if (hobbyPart != null) {
            ObjectPlus.removeFromExtent(hobbyPart);
            hobbyPart = null;
        }
    }

    public void removeWaterPart() {
        if (waterPart != null) {
            ObjectPlus.removeFromExtent(waterPart);
            waterPart = null;
        }
    }


    public void addHobbyPart(String hobbyType, String instructor, boolean groupBased) {
        if (hobbyPart != null) throw new IllegalStateException("HobbyActivity already assigned");
        hobbyPart = new HobbyActivity(this, hobbyType, instructor, groupBased);
    }


    public void addWaterPart(String waterType, boolean jackets) {
        if (waterPart != null) throw new IllegalStateException("WaterActivity already assigned");
        waterPart = new WaterActivity(this, waterType, jackets);
    }

    public HobbyActivity getHobbyPart() {
        return hobbyPart;
    }

    public WaterActivity getWaterPart() {
        return waterPart;
    }

    ///////
    //GUEST
    //////////

    public Set<Guest> getGuests() {
        return Collections.unmodifiableSet(guests);
    }

    public void addGuest(Guest guest) {
        if (guest == null) throw new IllegalArgumentException("Guest cannot be null");
        if (guests.contains(guest)) return;
        if (isFullyBooked()) throw new IllegalStateException("Cannot add guest: activity is fully booked.");
        guests.add(guest);
        guest.addActivity(this);
    }

    public void removeGuest(Guest guest) {
        if (guest == null) {
            throw new IllegalArgumentException("Guest to remove cannot be null");
        }
        if (guests.remove(guest)) {
            guest.removeActivity(this);
        }
    }

    /////////
    //GETTER&SETTER
    //////////////////

    public String getActivityId() {
        return activityId;
    }

    public void setActivityId(String activityId) {
        if (activityId == null || activityId.isEmpty()) throw new IllegalArgumentException("activityId cannot be null or empty");
        this.activityId = activityId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isEmpty()) throw new IllegalArgumentException("title cannot be null or empty");
        this.title = title;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("capacity cannot be negative");
        this.capacity = capacity;
    }

    public Date getEventDate() {
        return eventDate;
    }

    public void setEventDate(Date eventDate) {
        if (eventDate == null) throw new IllegalArgumentException("eventDate cannot be null");
        this.eventDate = eventDate;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.isEmpty()) throw new IllegalArgumentException("location cannot be null or empty");
        this.location = location;
    }

    ///////////cons cus
    public boolean isFullyBooked() {
        return guests.size() >= capacity;
    }



    /////////
    //METHODS
    ///////

    public String getDescription() {
        if (hobbyPart != null) {
            return hobbyPart.getDescription();
        } else if (waterPart != null) {
            return waterPart.getDescription();
        } else {
            return "Generic activity: " + title;
        }
    }

    public boolean isFullyBooked(int currentBookings) {
        return currentBookings >= capacity;
    }


}
