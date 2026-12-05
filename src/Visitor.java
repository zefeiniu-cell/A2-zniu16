import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A visitor registered at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class Visitor implements Comparable<Visitor> {
    /** The number printed on both sides of the wristband. */
    private final int visitorId;

    /** The visitor's registered name. */
    private String name;

    /** The visitor's age in completed years. */
    private int age;

    /** True when the orange side of the wristband faces out. */
    private boolean welcomesInteraction;

    /** Visitors who have left still count in the day's visit history. */
    private boolean leftPark;

    /** Each passport page holds at most one stamp. */
    private final Set<String> stamps = new HashSet<>();

    /**
     * Creates a visitor with a wristband and an initial colour.
     *
     * @param visitorId a positive wristband number
     * @param name a nonblank visitor name
     * @param age age in whole years
     * @param welcomesInteraction whether the visitor wears the interactive side of the wristband
     * @throws InvalidAgeException if the age is negative
     */
    public Visitor(int visitorId, String name, int age, boolean welcomesInteraction)
            throws InvalidAgeException {
        if (visitorId <= 0) {
            throw new IllegalArgumentException("Visitor number must be positive.");
        }
        this.visitorId = visitorId;
        this.welcomesInteraction = welcomesInteraction;
        updateDetails(name, age);
    }

    /**
     * Corrects the name and age on the existing wristband record.
     *
     * @param name name displayed in the register
     * @param age age in whole years
     * @throws InvalidAgeException if the age is negative
     */
    void updateDetails(String name, int age) throws InvalidAgeException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name must not be blank.");
        }
        if (age < 0) {
            throw new InvalidAgeException(age);
        }

        this.name = name.trim();
        this.age = age;
    }

    /**
     * Checks whether this wristband has left the park for the day.
     *
     * @return whether this visitor has checked out
     */
    boolean hasLeftPark() {
        return leftPark;
    }

    /**
     * Marks the wristband as checked out.
     */
    void leavePark() {
        leftPark = true;
    }

    /**
     * Gets the visitor's wristband number.
     *
     * @return unique wristband number
     */
    public int getVisitorId() {
        return visitorId;
    }

    /**
     * Gets the visitor's registered name.
     *
     * @return name shown to the operator
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the visitor's age in completed years.
     *
     * @return current age in whole years
     */
    public int getAge() {
        return age;
    }

    /**
     * Checks whether the visitor welcomes interaction.
     *
     * @return whether the interactive side of the wristband is active
     */
    public boolean welcomesInteraction() {
        return welcomesInteraction;
    }

    /**
     * Gets the colour facing out on the wristband.
     *
     * @return label for the active side of the wristband
     */
    public String getWristbandColour() {
        return welcomesInteraction ? "Pumpkin Orange" : "Moon Mist Purple";
    }

    /**
     * Turns over the wristband and reports the colour change.
     */
    public void flipWristband() {
        String previousColour = getWristbandColour();
        welcomesInteraction = !welcomesInteraction;
        System.out.println("Visitor " + visitorId + " flipped their wristband from "
                + previousColour + " to " + getWristbandColour() + ".");
    }

    /**
     * Presses a stamp on a passport page once.
     *
     * @param page identifier of the passport page
     * @return true if the page received its first stamp
     */
    boolean collectStamp(String page) {
        return stamps.add(page);
    }

    /**
     * Lists the passport pages stamped so far in map-code order.
     *
     * @return collected passport pages in display order
     */
    List<String> getStamps() {
        List<String> pages = new ArrayList<>(stamps);
        Collections.sort(pages);
        return pages;
    }

    /**
     * Orders visitors by age. Visitors of the same age compare as equal for sorting.
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(age, other.age);
    }

    /**
     * Matches visitors by the number printed on their wristband.
     */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return visitorId == visitor.visitorId;
    }

    /**
     * Uses the stable wristband number as the visitor's hash code.
     */
    @Override
    public int hashCode() {
        return visitorId;
    }

    /**
     * Formats the visitor's complete record for the console.
     */
    @Override
    public String toString() {
        return "Visitor " + visitorId + " | " + name + " | Age " + age
                + " | " + getWristbandColour();
    }
}

