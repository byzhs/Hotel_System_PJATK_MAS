package model;

import java.io.Serializable;

public class MassageService extends Service implements Serializable {
    private MassageType massageType;
    private String pressureLevel;
    private boolean isCoupleMassage;
    private boolean hasSkincare;

    public MassageService(String id, String name, double price, int duration,
                          MassageType type, String pressure, boolean couple, boolean skin,
                          ServiceType serviceType) {
        super(id, name, price, duration, serviceType);
        this.massageType = type;
        this.pressureLevel = pressure;
        this.isCoupleMassage = couple;
        this.hasSkincare = skin;
    }

    public static java.util.Set<MassageService> getMassageExtent() {
        return java.util.Collections.unmodifiableSet(
                new java.util.LinkedHashSet<>(ObjectPlus.getExtent(MassageService.class))
        );
    }


    ////////

    @Override
    public void delete() {
        super.delete();
        ObjectPlus.removeFromExtent(this);
    }

    ////////////
    //GETTER&SETTER

    public MassageType getMassageType() {
        return massageType;
    }

    public void setMassageType(MassageType massageType) {
        if (massageType == null) throw new IllegalArgumentException("massageType cannot be null");
        this.massageType = massageType;
    }

    public String getPressureLevel() {
        return pressureLevel;
    }

    public void setPressureLevel(String pressureLevel) {
        if (pressureLevel == null || pressureLevel.isEmpty()) throw new IllegalArgumentException("pressureLevel cannot be null or empty");
        this.pressureLevel = pressureLevel;
    }

    public boolean isCoupleMassage() {
        return isCoupleMassage;
    }

    public void setCoupleMassage(boolean coupleMassage) {
        this.isCoupleMassage = coupleMassage;
    }

    public boolean isHasSkincare() {
        return hasSkincare;
    }

    public void setHasSkincare(boolean hasSkincare) {
        this.hasSkincare = hasSkincare;
    }
    /////////////////

    @Override
    public String getServiceDetails() {
        return "Massage Service: " + getServiceName() + " (" + massageType +
                "), Pressure: " + pressureLevel + ", Couple: " + isCoupleMassage +
                ", Skincare: " + hasSkincare;
    }


}
