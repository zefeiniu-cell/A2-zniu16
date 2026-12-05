/**
 * Keeps the closure and result rules in one place at Arcana After Dark.
 *
 * @author Zefei Niu
 */
final class Inspection {
    /** The result that keeps a facility closed. */
    private static final String FAILED = "Failed";

    /** The facility named in the log. */
    private final String facilityName;

    /** True between the start and end of a check. */
    private boolean inProgress;

    /** The result stays available until the next check finishes. */
    private String lastResult = "Not yet inspected";

    /**
     * Keeps inspection state for one facility.
     *
     * @param facilityName facility name printed in inspection messages
     */
    Inspection(String facilityName) {
        this.facilityName = facilityName;
    }

    /**
     * Checks whether visitors can use the facility.
     *
     * @return whether the facility is currently open
     */
    boolean isOpen() {
        return !inProgress && !FAILED.equals(lastResult);
    }

    /**
     * Gets the last completed result.
     *
     * @return last recorded inspection result
     */
    String getLastResult() {
        return lastResult;
    }

    /**
     * Checks whether an inspector has started a check that is still underway.
     *
     * @return whether an inspection is underway
     */
    boolean isInProgress() {
        return inProgress;
    }

    /**
     * Restores the last result and whether a new check was underway.
     *
     * @param checking whether an inspection is in progress
     * @param result last recorded inspection result
     */
    void restore(boolean checking, String result) {
        if (!"Not yet inspected".equals(result) && !"Passed".equals(result)
                && !FAILED.equals(result)) {
            throw new IllegalArgumentException("Unknown inspection result: " + result);
        }
        lastResult = result;
        inProgress = checking;
    }

    /**
     * Closes the facility at the start of a check.
     */
    void begin() {
        if (inProgress) {
            throw new IllegalStateException(facilityName + " is already being inspected.");
        }
        inProgress = true;
        System.out.println(facilityName + " is closed for inspection.");
    }

    /**
     * Records the outcome and reports whether the facility can reopen.
     *
     * @param passed whether the inspection passed
     */
    void finish(boolean passed) {
        if (!inProgress) {
            throw new IllegalStateException(facilityName + " has no inspection in progress.");
        }
        lastResult = passed ? "Passed" : FAILED;
        inProgress = false;
        String status = isOpen() ? "open" : "closed";
        System.out.println(facilityName + " inspection result " + lastResult
                + ". Status is " + status + ".");
    }
}
