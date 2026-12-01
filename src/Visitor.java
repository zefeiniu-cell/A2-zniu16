/**
 * A visitor registered at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class Visitor implements Comparable<Visitor> {
    /* The number printed on both sides of the wristband. */
    private final int visitorId;

    /* The visitor's registered name. */
    private final String name;

    /* The visitor's age in completed years. */
    private final int age;

    /* True when the orange side of the wristband faces out. */
    private boolean welcomesInteraction;

    /**
     * Creates a visitor with a wristband and an initial colour.
     *
     * @param visitorId a positive wristband number
     * @param name a nonblank visitor name
     * @throws InvalidAgeException if the age is negative
     */
    public Visitor(int visitorId, String name, int age, boolean welcomesInteraction)
            throws InvalidAgeException {
        if (visitorId <= 0) {
            throw new IllegalArgumentException("Visitor number must be positive.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Visitor name must not be blank.");
        }
        if (age < 0) {
            throw new InvalidAgeException(age);
        }

        this.visitorId = visitorId;
        this.name = name.trim();
        this.age = age;
        this.welcomesInteraction = welcomesInteraction;
    }

    /**
     * Gets the visitor's wristband number.
     */
    public int getVisitorId() {
        return visitorId;
    }

    /**
     * Gets the visitor's registered name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the visitor's age in completed years.
     */
    public int getAge() {
        return age;
    }

    /**
     * Checks whether the visitor welcomes interaction.
     */
    public boolean welcomesInteraction() {
        return welcomesInteraction;
    }

    /**
     * Gets the colour facing out on the wristband.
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
