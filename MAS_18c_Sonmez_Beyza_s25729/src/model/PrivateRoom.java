package model;

import java.io.Serializable;

public class PrivateRoom extends ServiceType implements Serializable {
    private String areaName;
    private String requestedRoom;

    public PrivateRoom(String roomName, String roomType, boolean available,
                       String location, String areaName, String requestedRoom) {
        super(roomName, roomType, available, location);
        if (areaName == null || requestedRoom == null)
            throw new IllegalArgumentException("Area/requestedRoom cannot be null");
        this.areaName = areaName;
        this.requestedRoom = requestedRoom;
    }

    /////////////
    //GETTER & SETTER
    public String getAreaName() {
        return areaName;
    }

    public void setAreaName(String areaName) {
        if (areaName == null || areaName.isEmpty()) throw new IllegalArgumentException("areaName cannot be null or empty");
        this.areaName = areaName;
    }

    public String getRequestedRoom() {
        return requestedRoom;
    }

    public void setRequestedRoom(String requestedRoom) {
        if (requestedRoom == null || requestedRoom.isEmpty()) throw new IllegalArgumentException("requestedRoom cannot be null or empty");
        this.requestedRoom = requestedRoom;
    }

    @Override
    public String getDetails() {
        return "PrivateRoom: " + getRoomName() + " (" + getRoomType() + "), Area: " + areaName +
                ", Requested: " + requestedRoom + ", Available: " + isAvailable();
    }
}
