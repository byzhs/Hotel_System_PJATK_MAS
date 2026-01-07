package model;

import java.io.Serializable;

public abstract class ServiceType extends ObjectPlus implements Serializable {

    private String location;
    private String roomName;
    private String roomType;
    private boolean available;


    public ServiceType(String roomName, String roomType, boolean available, String location) {
        super();
        if (roomName == null || roomType == null || location == null)
            throw new IllegalArgumentException("Room name/type/location cannot be null");

        this.roomName = roomName;
        this.roomType = roomType;
        this.available = available;
        this.location = location;
    }


    public static java.util.Set<ServiceType> getExtent() {
        java.util.LinkedHashSet<ServiceType> all = new java.util.LinkedHashSet<>();
        all.addAll(ObjectPlus.getExtent(FacilityRoom.class));
        all.addAll(ObjectPlus.getExtent(PrivateRoom.class));
        return java.util.Collections.unmodifiableSet(all);
    }


    //////////
    //SERVICE
    ////////
    public void delete() {
        ObjectPlus.removeFromExtent(this);
    }

    ////////////////
    //GETTER & SETTER

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.isBlank()) throw new IllegalArgumentException("Location cannot be null");
        this.location = location;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        if (roomName == null || roomName.isEmpty()) throw new IllegalArgumentException("roomName cannot be null or empty");
        this.roomName = roomName;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        if (roomType == null || roomType.isEmpty()) throw new IllegalArgumentException("roomType cannot be null or empty");
        this.roomType = roomType;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    /////////////////////
    public abstract String getDetails();


}
