package model;

import java.io.*;
import java.util.*;

public abstract class Service extends ObjectPlus implements Serializable {

    private static final java.util.IdentityHashMap<ServiceType, Service> TYPE_OWNER =
            new java.util.IdentityHashMap<>();


    private String serviceId;
    private String serviceName;
    private double basePrice;
    private int durationMin;
    private Set<Booking> bookings = new HashSet<>();
    private ServiceType serviceType; // composition


    public Service(String serviceId, String serviceName, double basePrice, int durationMin, ServiceType serviceType) {
        super();
        if (serviceType == null) {
            throw new IllegalArgumentException("ServiceType cannot be null");
        }
        if (serviceId == null || serviceName == null)
            throw new IllegalArgumentException("Service ID and name cannot be null");

        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.basePrice = basePrice;
        this.durationMin = durationMin;
        setServiceType(serviceType);
    }

    public static java.util.Set<Service> getExtent() {
        java.util.LinkedHashSet<Service> all = new java.util.LinkedHashSet<>();
        all.addAll(ObjectPlus.getExtent(GroomingService.class));
        all.addAll(ObjectPlus.getExtent(MassageService.class));

        return java.util.Collections.unmodifiableSet(all);
    }

    //////////
    //SERVICETYPE
    /////////////

    public ServiceType getServiceType() {
        return serviceType;
    }

    public void delete() {
        TYPE_OWNER.remove(serviceType);
        try { serviceType.getClass().getMethod("delete").invoke(serviceType); }
        catch (Exception ignore) {}
        serviceType = null;
    }


    //////////
    ///BOOKING
    ///////////

    public Set<Booking> getBookings() {
        return Collections.unmodifiableSet(bookings);
    }
    public void addBooking(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }
        if (bookings.add(booking)) {
            booking.addService(this);
        }
    }

    public void removeBooking(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking to remove cannot be null");
        }
        if (bookings.remove(booking)) {
            booking.removeService(this);
        }
    }


    ////////////////////
    //GETTER & SETTER

    public String getServiceId() {
        return serviceId;
    }

    public void setServiceId(String serviceId) {
        if (serviceId == null || serviceId.isEmpty()) throw new IllegalArgumentException("serviceId cannot be null or empty");
        this.serviceId = serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        if (serviceName == null || serviceName.isEmpty()) throw new IllegalArgumentException("serviceName cannot be null or empty");
        this.serviceName = serviceName;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice < 0) throw new IllegalArgumentException("basePrice cannot be negative");
        this.basePrice = basePrice;
    }

    public int getDurationMin() {
        return durationMin;
    }



    public void setDurationMin(int durationMin) {
        if (durationMin <= 0) throw new IllegalArgumentException("durationMin must be positive");
        this.durationMin = durationMin;
    }

    ///////////////
    //METHODS

    public abstract String getServiceDetails();

    public Date getEstimatedEndTime(Date startTime) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(startTime);
        cal.add(Calendar.MINUTE, durationMin);
        return cal.getTime();
    }

    /////set
    public void setServiceType(ServiceType newType) {
        if (newType == null) throw new IllegalArgumentException("ServiceType required");
        if (this.serviceType == newType) return;

        Service currentOwner = TYPE_OWNER.get(newType);
        if (currentOwner != null && currentOwner != this) {
            throw new IllegalStateException("This ServiceType is already used by another Service");
        }

        if (this.serviceType != null) {
            TYPE_OWNER.remove(this.serviceType);
        }

        this.serviceType = newType;
        TYPE_OWNER.put(newType, this);
    }



}
