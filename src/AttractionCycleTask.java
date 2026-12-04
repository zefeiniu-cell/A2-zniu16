/**
 * Runs a single Arcana After Dark attraction cycle on a worker thread.
 *
 * @author Zefei Niu
 */
final class AttractionCycleTask implements Runnable {
    /* The attraction assigned to this worker. */
    private final Attraction attraction;

    /* The same tally is passed to every worker. */
    private final AttendanceCounter attendance;

    /* After join() returns, the caller can see both values written by the worker. */
    private int served = Attraction.CYCLE_REFUSED;
    private boolean finished;

    /**
     * Assigns the cycle and the total it will update.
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
