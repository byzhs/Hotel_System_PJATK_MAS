package model;

import java.io.Serializable;

public class WaterActivity extends ObjectPlus implements Serializable {
    private Activity parent;
    private String waterType;
    private boolean lifeJacketsProvided;


    public WaterActivity(Activity parent, String waterType, boolean jackets) {
        super();
        if (parent == null) throw new IllegalArgumentException("Parent activity cannot be null");
        if (waterType == null || waterType.isBlank()) throw new IllegalArgumentException("Water type cannot be null or empty.");

        this.parent = parent;
        this.waterType = waterType;
        this.lifeJacketsProvided = jackets;
    }

    ///inh
    public void delete() {
        ObjectPlus.removeFromExtent(this);
    }

    public static java.util.Set<WaterActivity> getExtent() {
        return java.util.Collections.unmodifiableSet(
                new java.util.LinkedHashSet<>(ObjectPlus.getExtent(WaterActivity.class))
        );
    }

    //////////////

    public String getWaterType() {
        return waterType;
    }

    public void setWaterType(String waterType) {
        if (waterType == null || waterType.isEmpty()) throw new IllegalArgumentException("waterType cannot be null or empty");
        this.waterType = waterType;
    }

    public boolean isLifeJacketsProvided() {
        return lifeJacketsProvided;
    }

    public void setLifeJacketsProvided(boolean lifeJacketsProvided) {
        this.lifeJacketsProvided = lifeJacketsProvided;
    }

    public String getDescription() {
        return "Water Activity: " + parent.getTitle() + " (" + waterType + "). Life jackets provided: " + lifeJacketsProvided;
    }


}
