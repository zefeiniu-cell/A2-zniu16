/**
 * A performance at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class Show extends Attraction {
    /**
     * Creates a show with seats for one performance.
     *
     * @param attractionId a show code such as 08-S01
     * @param name a nonblank show name
     * @param capacityPerCycle a positive number of seats
     */
    public Show(String attractionId, String name, int capacityPerCycle) {
        super(attractionId, name, capacityPerCycle, 'S');
    }

    /**
     * Lets a scheduled performance go ahead, including to an empty house.
     *
     * @return null because an assigned operator is enough for a show to run
     */
    @Override
    protected String getCycleRefusalReason() {
        return null;
    }
}
