import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Holds the details shared by rides and shows at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public abstract class Attraction {
    /** A refused cycle has no served count. A completed empty show returns zero. */
    static final int CYCLE_REFUSED = -1;

    /** The code used to find the attraction on the park map. */
    private final String attractionId;

    /** The name shown to visitors. */
    private final String name;

    /** The maximum number of visitors served in one cycle. */
    private final int capacityPerCycle;

    /** The youngest visitor allowed to enter. */
    private int minimumAge = 0;

    /** The oldest visitor allowed to enter, or Integer.MAX_VALUE for no limit. */
    private int maximumAge = Integer.MAX_VALUE;

    /** The staff member operating this attraction, if assigned. */
    private Staff operator;

    /** The line grows as visitors arrive, regardless of the seats per cycle. */
    private final Queue<Visitor> waitingVisitors = new LinkedList<>();

    /** A returning visitor leaves another entry in the order they were served. */
    private final List<Visitor> visitHistory = new ArrayList<>();

    /** Completed cycles count even when a show runs to an empty house. */
    private int cyclesRun;

    /**
     * Sets up the common details for a ride or show.
     *
     * @param attractionId a card number, type and sequence such as 13-R01
     * @param name a nonblank attraction name
     * @param capacityPerCycle a positive number of seats
     * @param typeCode R for a ride or S for a show
     */
    protected Attraction(String attractionId, String name, int capacityPerCycle, char typeCode) {
        if (!isValidId(attractionId, typeCode)) {
            throw new IllegalArgumentException("Invalid attraction code for type " + typeCode
                    + " (" + attractionId + ").");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be blank.");
        }
        if (capacityPerCycle <= 0) {
            throw new IllegalArgumentException("Seats per cycle must be positive.");
        }
        this.attractionId = attractionId;
        this.name = name.trim();
        this.capacityPerCycle = capacityPerCycle;
    }

    /**
     * Checks the card number, attraction type and sequence in a map code.
     *
     * @param id map code being checked
     * @param typeCode type letter required in the map code
     * @return whether the code has a valid map format and the required type letter
     */
    private static boolean isValidId(String id, char typeCode) {
        if (id == null || id.length() != 6 || id.charAt(2) != '-'
                || id.charAt(3) != typeCode) {
            return false;
        }
        return isDigit(id.charAt(0)) && isDigit(id.charAt(1))
                && isDigit(id.charAt(4)) && isDigit(id.charAt(5))
                && Integer.parseInt(id.substring(0, 2)) <= 21
                && !id.endsWith("00");
    }

    /**
     * Checks for a decimal digit used on the map.
     *
     * @param character character to test
     * @return whether the character is an ASCII decimal digit
     */
    private static boolean isDigit(char character) {
        return character >= '0' && character <= '9';
    }

    /**
     * Gets the attraction's map code.
     *
     * @return the attraction map code
     */
    public String getAttractionId() {
        return attractionId;
    }

    /**
     * Gets the name shown on the map.
     *
     * @return name shown to the operator
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the number of seats available per cycle.
     *
     * @return maximum number of visitors served in a single cycle
     */
    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    /**
     * Sets both age limits after checking that they form a valid range.
     *
     * @param min the youngest permitted age in years
     * @param max the oldest permitted age, or Integer.MAX_VALUE for no upper limit
     * @throws IllegalArgumentException if the minimum is negative or exceeds the maximum
     */
    public void setAgeLimits(int min, int max) {
        if (min < 0 || max < min) {
            throw new IllegalArgumentException("Age limits must satisfy 0 <= minimum <= maximum.");
        }
        minimumAge = min;
        maximumAge = max;
    }

    /**
     * Gets the youngest permitted age.
     *
     * @return the minimum age in years
     */
    public int getMinimumAge() {
        return minimumAge;
    }

    /**
     * Gets the oldest permitted age.
     *
     * @return the maximum age, or Integer.MAX_VALUE if there is no upper limit
     */
    public int getMaximumAge() {
        return maximumAge;
    }

    /**
     * Checks whether an age falls within both limits, including the endpoints.
     *
     * @param age the visitor's age in years
     * @return true if the attraction admits a visitor of this age
     */
    public boolean allowsAge(int age) {
        return age >= minimumAge && age <= maximumAge;
    }

    /**
     * Gets the staff member assigned to the attraction.
     *
     * @return the operator, or null if nobody is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Assigns the operator and reports their staff number.
     *
     * @param operator a staff member to assign
     */
    public void assignOperator(Staff operator) {
        if (operator == null) {
            throw new IllegalArgumentException("Choose a staff member to operate " + name + ".");
        }
        this.operator = operator;
        System.out.println(name + " assigned operator " + operator.getStaffId() + ".");
    }

    /**
     * Clears the assignment and reports who was removed.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println(name + " has no operator to remove.");
            return;
        }
        int staffId = operator.getStaffId();
        operator = null;
        System.out.println(name + " removed operator " + staffId + ".");
    }

    /**
     * Adds a visitor to the back of the line and reports who joined.
     *
     * @param visitor visitor identified by their wristband
     */
    public void addVisitorToQueue(Visitor visitor) {
        if (visitor == null) {
            System.out.println(name + " could not add a visitor without a record.");
            return;
        }
        if (visitor.hasLeftPark()) {
            throw new IllegalArgumentException("Wristband " + visitor.getVisitorId()
                    + " has left the park.");
        }
        waitingVisitors.offer(visitor);
        System.out.println("Visitor " + visitor.getVisitorId() + " (" + visitor.getName()
                + ") joined the line for " + name + ".");
    }

    /**
     * Takes a visitor out of the line without serving them.
     *
     * @param visitor visitor identified by their wristband
     * @return true if the visitor had a place in the line
     */
    boolean removeWaitingVisitor(Visitor visitor) {
        if (!waitingVisitors.removeAll(Collections.singletonList(visitor))) {
            return false;
        }
        System.out.println("Visitor " + visitor.getVisitorId() + " left the line for " + name
                + ".");
        return true;
    }

    /**
     * Takes the first visitor from the line.
     *
     * @return the next visitor, or null if nobody is waiting
     */
    public Visitor removeNextVisitor() {
        Visitor next = waitingVisitors.poll();
        if (next == null) {
            System.out.println(name + " has nobody waiting.");
        } else {
            System.out.println("Next at " + name + " is visitor " + next.getVisitorId()
                    + " (" + next.getName() + ").");
        }
        return next;
    }

    /**
     * Shows the waiting visitors from the front of the line to the back.
     */
    public void displayQueue() {
        System.out.println(name + " waiting line (" + waitingVisitors.size() + "):");
        for (Visitor visitor : waitingVisitors) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Gets a copy of the line in arrival order.
     *
     * @return copy of the current waiting line in arrival order
     */
    public List<Visitor> getWaitingVisitors() {
        // Copy the list so a report cannot move anyone out of the line.
        return new ArrayList<>(waitingVisitors);
    }

    /**
     * Checks whether anyone is waiting to be served.
     *
     * @return whether someone is waiting to enter
     */
    protected final boolean hasWaitingVisitors() {
        return !waitingVisitors.isEmpty();
    }

    /**
     * Records one completed visit and reports who was served.
     *
     * @param visitor visitor identified by their wristband
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            System.out.println(name + " could not record a visit without a visitor.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println(name + " recorded a visit for " + visitor.getName()
                + " (" + visitor.getVisitorId() + ").");
    }

    /**
     * Checks the history for a visitor using their wristband number.
     *
     * @param visitor visitor identified by their wristband
     * @return whether the wristband appears in the visit history
     */
    public boolean hasVisited(Visitor visitor) {
        if (visitor == null) {
            System.out.println(name + " has no visitor number to look up.");
            return false;
        }
        boolean found = visitHistory.contains(visitor);
        if (found) {
            System.out.println(name + " found visitor " + visitor.getVisitorId()
                    + " in the visit history.");
        } else {
            System.out.println(name + " has no visits for visitor " + visitor.getVisitorId() + ".");
        }
        return found;
    }

    /**
     * Reports the number of completed visits, including return visits.
     *
     * @return number of recorded visits, including repeat visits
     */
    public int getVisitCount() {
        int count = visitHistory.size();
        System.out.println(name + " has " + count + " recorded visits.");
        return count;
    }

    /**
     * Gets a copy of the history in the order visitors were served.
     *
     * @return copy of the visit records in service order
     */
    public List<Visitor> getVisitHistory() {
        return new ArrayList<>(visitHistory);
    }

    /**
     * Shows all visits in the order visitors were served.
     */
    public void displayVisitHistory() {
        printVisitHistory("in service order", visitHistory);
    }

    /**
     * Shows visits from youngest to oldest, keeping service order for ties.
     *
     * @return a copy ordered by age
     */
    public List<Visitor> displayVisitHistoryByAge() {
        List<Visitor> visits = getVisitHistory();
        Collections.sort(visits);
        printVisitHistory("by age", visits);
        return visits;
    }

    /**
     * Shows visits by name, using wristband numbers when names match.
     *
     * @return a copy ordered by name and then wristband number
     */
    public List<Visitor> displayVisitHistoryByNameAndId() {
        List<Visitor> visits = getVisitHistory();
        visits.sort(new VisitorNameComparator());
        printVisitHistory("by name, then wristband number", visits);
        return visits;
    }

    /**
     * Prints each entry in the supplied order, or reports an empty history.
     *
     * @param order label describing the sort order
     * @param visits records in the order they will be displayed
     */
    private void printVisitHistory(String order, List<Visitor> visits) {
        System.out.println(name + " visit history " + order + " (" + visits.size() + "):");
        if (visits.isEmpty()) {
            System.out.println("  No visits recorded.");
        }
        for (Visitor visitor : visits) {
            System.out.println("  " + visitor);
        }
    }

    /**
     * Gets the number of cycles completed today.
     *
     * @return number of cycles completed so far
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Restores today's count when rebuilding this attraction from a backup.
     *
     * @param count a nonnegative number of completed cycles
     */
    void restoreCyclesRun(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Completed cycles cannot be negative.");
        }
        cyclesRun = count;
    }

    /**
     * Runs one cycle if allowed, serving visitors from the front of the line.
     *
     * @return true if the cycle ran, even when nobody was served
     */
    public final boolean runCycle() {
        return runCycle(null) != CYCLE_REFUSED;
    }

    /**
     * Runs one cycle and adds its completed visits to the park tally when supplied.
     *
     * @param attendance the shared tally, or null for a standalone cycle
     * @return visitors served, or CYCLE_REFUSED if the cycle could not run
     */
    final synchronized int runCycle(AttendanceCounter attendance) {
        String reason = operator == null ? "no operator is assigned" : getCycleRefusalReason();
        if (reason != null) {
            System.out.println(name + " cannot run: " + reason + ".");
            return CYCLE_REFUSED;
        }

        int visitorsToServe = Math.min(capacityPerCycle, waitingVisitors.size());
        for (int i = 0; i < visitorsToServe; i++) {
            recordVisit(removeNextVisitor());
        }
        cyclesRun++;
        if (attendance != null) {
            attendance.addServed(visitorsToServe);
        }
        System.out.println(name + " completed cycle " + cyclesRun + " (served "
                + visitorsToServe + ").");
        return visitorsToServe;
    }

    /**
     * Checks the attraction's own rules after an operator has been assigned.
     *
     * @return a refusal reason, or null when the cycle may run
     */
    protected abstract String getCycleRefusalReason();

    /**
     * Formats the map details and current operator for display.
     */
    @Override
    public String toString() {
        String staffNumber = operator == null ? "None" : String.valueOf(operator.getStaffId());
        return attractionId + " | " + name + " | Seats per cycle " + capacityPerCycle
                + " | Operator " + staffNumber;
    }
}
