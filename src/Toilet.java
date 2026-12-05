/**
 * A washroom that can close for inspection at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class Toilet implements Inspectable {
    /** The name shown on the park map. */
    private final String name;

    /** The washroom's current inspection state. */
    private final Inspection inspection;

    /**
     * Opens a washroom with the supplied name.
     *
     * @param name a nonblank washroom name
     */
    public Toilet(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Washroom name must not be blank.");
        }
        this.name = name.trim();
        inspection = new Inspection(this.name);
    }

    /**
     * Gets the washroom's name.
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Checks whether the washroom can be used.
     */
    @Override
    public boolean isOpen() {
        return inspection.isOpen();
    }

    /**
     * Gets the outcome of the most recent check.
     */
    @Override
    public String getLastInspectionResult() {
        return inspection.getLastResult();
    }

    /**
     * Closes the washroom for inspection.
     */
    @Override
    public void beginInspection() {
        inspection.begin();
    }

    /**
     * Records the outcome and updates the closure.
     */
    @Override
    public void finishInspection(boolean passed) {
        inspection.finish(passed);
    }
}
