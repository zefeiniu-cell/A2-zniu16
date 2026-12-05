/**
 * Counts completed visits across the attractions running at Arcana After Dark.
 *
 * @author Zefei Niu
 */
final class AttendanceCounter {
    /** This is the total shared by all attraction workers in the demonstration. */
    private long total;

    /**
     * Starts the tally with the visits already recorded today.
     *
     * @param recordedVisits a nonnegative count of earlier visits
     */
    AttendanceCounter(long recordedVisits) {
        if (recordedVisits < 0) {
            throw new IllegalArgumentException("Recorded visits cannot be negative.");
        }
        total = recordedVisits;
    }

    /**
     * Adds one cycle's attendance without losing another worker's update.
     *
     * @param served a nonnegative number of visitors served
     */
    synchronized void addServed(int served) {
        if (served < 0) {
            throw new IllegalArgumentException("Served visitors cannot be negative.");
        }
        total += served;
    }

    /**
     * Reads the current park total.
     *
     * @return total number of visits added by the completed cycles
     */
    synchronized long getTotal() {
        return total;
    }
}
