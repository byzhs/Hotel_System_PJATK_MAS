package model;

import java.io.Serializable;

public class HobbyActivity extends ObjectPlus implements Serializable {
    private Activity parent;
    private String hobbyType;
    private String instructor;
    private boolean groupBased;

    public HobbyActivity(Activity parent, String type, String instructor, boolean groupBased) {
        super();
        if (parent == null) throw new IllegalArgumentException("Parent activity cannot be null");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("Hobby type cannot be null or empty.");
        if (instructor == null || instructor.isBlank()) throw new IllegalArgumentException("Instructor cannot be null or empty.");

        this.parent = parent;
        this.hobbyType = type;
        this.instructor = instructor;
        this.groupBased = groupBased;
    }


    public static java.util.Set<HobbyActivity> getExtent() {
        return java.util.Collections.unmodifiableSet(
                new java.util.LinkedHashSet<>(ObjectPlus.getExtent(HobbyActivity.class))
        );
    }

    public void delete() {
        ObjectPlus.removeFromExtent(this);
    }
    /////////////
    //GETTER & SETTER
    //////////////

    public String getHobbyType() {
        return hobbyType;
    }

    public void setHobbyType(String hobbyType) {
        if (hobbyType == null || hobbyType.isEmpty()) throw new IllegalArgumentException("hobbyType cannot be null or empty");
        this.hobbyType = hobbyType;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        if (instructor == null || instructor.isEmpty()) throw new IllegalArgumentException("instructor cannot be null or empty");
        this.instructor = instructor;
    }

    public boolean isGroupBased() {
        return groupBased;
    }

    public void setGroupBased(boolean groupBased) {
        this.groupBased = groupBased;
    }

    ////////////////
    public String getDescription() {
        return "Hobby Activity: " + parent.getTitle() + " (" + hobbyType + "), instructed by " + instructor +
                ". Group-based: " + groupBased;
    }



}
