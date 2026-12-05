/**
 * The inspection operations shared by facilities at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public interface Inspectable {
    /**
     * Gets the name to report during an inspection.
     *
     * @return name shown to the operator
     */
    String getName();

    /**
     * Checks whether the facility can be used.
     *
     * @return whether the facility is currently open
     */
    boolean isOpen();

    /**
     * Gets the result of the last completed inspection.
     *
     * @return Passed, Failed or Not yet inspected
     */
    String getLastInspectionResult();

    /**
     * Closes the facility while it is being checked.
     */
    void beginInspection();

    /**
     * Records the result and reopens the facility when it passes.
     *
     * @param passed whether the inspection passed
     */
    void finishInspection(boolean passed);
}
