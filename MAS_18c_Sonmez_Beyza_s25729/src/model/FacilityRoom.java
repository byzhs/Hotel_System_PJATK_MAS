package model;

import java.io.Serializable;

public class FacilityRoom extends ServiceType implements Serializable {

    public FacilityRoom(String roomName, String roomType, boolean available, String location) {
        super(roomName, roomType, available, location);
    }

    @Override
    public String getDetails() {
        return "FacilityRoom: " + getRoomName() + " (" + getRoomType() + "), Available: " + isAvailable();
    }
}

