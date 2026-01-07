package model;

import java.io.*;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class GroomingService extends Service implements Serializable {
    private GroomingType groomingType;

    public GroomingService(String serviceId, String serviceName, double basePrice, int durationMin,
                           GroomingType groomingType, ServiceType serviceType) {
        super(serviceId, serviceName, basePrice, durationMin, serviceType);
        this.groomingType = groomingType;

    }

    public static Set<GroomingService> getGroomingExtent() {
        return Collections.unmodifiableSet(
                new LinkedHashSet<>(ObjectPlus.getExtent(GroomingService.class))
        );
    }

    @Override
    public void delete() {
        super.delete();
        ObjectPlus.removeFromExtent(this);
    }

    ///////////
    //GETTER&SETTER

    public GroomingType getGroomingType() {
        return groomingType;
    }

    public void setGroomingType(GroomingType groomingType) {
        if (groomingType == null) throw new IllegalArgumentException("groomingType cannot be null");
        this.groomingType = groomingType;
    }
    ////////////

    @Override
    public String getServiceDetails() {
        return "Grooming Service: " + getServiceName() + " (" + groomingType + ")";
    }

}
