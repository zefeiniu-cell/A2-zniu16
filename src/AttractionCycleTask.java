/**
 * Runs a single Arcana After Dark attraction cycle on a worker thread.
 *
 * @author Zefei Niu
 */
final class AttractionCycleTask implements Runnable {
    /** The attraction assigned to this worker. */
    private final Attraction attraction;

    /** The same tally is passed to every worker. */
    private final AttendanceCounter attendance;

    /** Number served, or the refusal result before a successful cycle. */
    private int served = Attraction.CYCLE_REFUSED;

    /** Whether the worker reached the end of its cycle task. */
    private boolean finished;

    /**
     * Assigns the cycle and the total it will update.
     *
     * @param attraction attraction being handled
     * @param attendance counter shared by the workers
     */
    AttractionCycleTask(Attraction attraction, AttendanceCounter attendance) {
        this.attraction = attraction;
        this.attendance = attendance;
    }

    /**
     * Runs the assigned cycle and prints the result from the worker thread.
     */
    @Override
    public void run() {
        String worker = Thread.currentThread().getName();
        String code = attraction.getAttractionId();
        System.out.println("Started " + code + " on " + worker);
        served = attraction.runCycle(attendance);
        finished = true;
        String result = served == Attraction.CYCLE_REFUSED ? "cycle refused" : "served " + served;
        System.out.println("Finished " + code + " on " + worker + " | " + result);
    }

    /**
     * Reports whether the attraction returned from its cycle attempt.
     *
     * @return whether the task reached the end of its run
     */
    boolean isFinished() {
        return finished;
    }

    /**
     * Gets the outcome recorded by the worker.
     *
     * @return visitors served, or Attraction.CYCLE_REFUSED for a refusal
     */
    int getServed() {
        return served;
    }
}
