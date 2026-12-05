/**
 * A ride that can close for inspection at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class Ride extends Attraction implements Inspectable {
    /** The ride's current inspection state. */
    private final Inspection inspection;

    /**
     * Creates a ride from its map and capacity details.
     *
     * @param attractionId a ride code such as 13-R01
     * @param name a nonblank ride name
     * @param capacityPerCycle a positive number of seats
     */
    public Ride(String attractionId, String name, int capacityPerCycle) {
        super(attractionId, name, capacityPerCycle, 'R');
        inspection = new Inspection(getName());
    }

    /**
     * Checks that the ride is open and has at least one rider waiting.
     *
     * @return a refusal reason, or null when the ride can run
     */
    @Override
    protected String getCycleRefusalReason() {
        if (!isOpen()) {
            return "the ride is closed for inspection";
        }
        if (!hasWaitingVisitors()) {
            return "nobody is waiting";
        }
        return null;
    }

    /**
     * Checks whether the ride has been cleared for use.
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
     * Closes the ride for inspection.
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

    /**
     * Reports whether an inspection was still in progress at the time of a backup.
     *
     * @return whether the ride is under inspection
     */
    boolean isInspectionInProgress() {
        return inspection.isInProgress();
    }

    /**
     * Restores the inspection state before the ride can take another cycle.
     *
     * @param inProgress whether an inspection had started
     * @param result last recorded inspection result
     */
    void restoreInspection(boolean inProgress, String result) {
        inspection.restore(inProgress, result);
    }
}
