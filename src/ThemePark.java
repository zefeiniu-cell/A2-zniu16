import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Keeps the attraction, visitor and staff registers for Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class ThemePark {

    /** Creates an empty park with wristband numbering ready to start. */
    public ThemePark() {
    }
    /** The first wristband number issued on a new day. */
    static final int FIRST_VISITOR_ID = 1001;

    /** The same card can appear on several attractions, but each full map code is unique. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Each visitor has one record, even when they appear in several visit histories. */
    private final Map<Integer, Visitor> visitors = new HashMap<>();

    /** Staff numbers belong to a separate register from wristband numbers. */
    private final Map<Integer, Staff> staff = new HashMap<>();

    /** The next number available at reception. */
    private long nextVisitorId = FIRST_VISITOR_ID;

    /** The companions selected at the reception desk. */
    private final List<Integer> party = new ArrayList<>();

    /** Each wristband's selected side for Chariot's special rounds. */
    private final Map<Integer, String> chariotTeams = new HashMap<>();

    /** The lighting cue for Chariot and the Moon's first sailing. */
    private boolean afterSunset;

    /**
     * Adds an attraction under its map code and protects any existing entry.
     *
     * @param attraction attraction to add to the map
     * @return true if the attraction was registered
     */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("Cannot register an attraction without a record.");
            return false;
        }
        String code = attraction.getAttractionId();
        if (attractions.containsKey(code)) {
            System.out.println("Attraction " + code + " is already registered.");
            return false;
        }
        attractions.put(code, attraction);
        System.out.println("Registered attraction " + code + " | " + attraction.getName());
        return true;
    }

    /**
     * Looks up an attraction directly by the code on the park map.
     *
     * @param code map code of the attraction
     * @return the registered attraction, or null if the code is unknown
     */
    public Attraction findAttraction(String code) {
        Attraction attraction = attractions.get(code);
        if (attraction == null) {
            System.out.println("No attraction found for " + code + ".");
        } else {
            System.out.println("Found attraction " + code + " | " + attraction.getName());
        }
        return attraction;
    }

    /**
     * Creates a reception record and issues the next available wristband.
     *
     * @param name a nonblank visitor name
     * @param age age in whole years
     * @param welcomesInteraction whether the visitor wears the interactive side of the wristband
     * @return newly registered visitor with an assigned wristband number
     * @throws InvalidAgeException if the age is negative
     */
    public Visitor registerVisitor(String name, int age, boolean welcomesInteraction)
            throws InvalidAgeException {
        if (nextVisitorId > Integer.MAX_VALUE) {
            throw new IllegalStateException("There are no wristband numbers left.");
        }
        Visitor visitor = new Visitor((int) nextVisitorId, name, age, welcomesInteraction);
        visitors.put(visitor.getVisitorId(), visitor);
        nextVisitorId++;
        System.out.println("Registered " + visitor);
        return visitor;
    }

    /**
     * Looks up a reception record by wristband number.
     *
     * @param visitorId visitor wristband number
     * @return the registered visitor, or null if the number is unknown
     */
    public Visitor findVisitor(int visitorId) {
        Visitor visitor = visitors.get(visitorId);
        if (visitor == null) {
            System.out.println("No visitor found for wristband " + visitorId + ".");
        } else {
            System.out.println("Found " + visitor + (visitor.hasLeftPark()
                    ? " | left the park" : ""));
        }
        return visitor;
    }

    /**
     * Shows visitors who are still in the park, in wristband order.
     */
    void displayVisitors() {
        List<Integer> ids = new ArrayList<>(visitors.keySet());
        Collections.sort(ids);
        int count = 0;
        for (int id : ids) {
            Visitor visitor = visitors.get(id);
            if (!visitor.hasLeftPark()) {
                System.out.println(visitor);
                count++;
            }
        }
        System.out.println("Visitors in the park | " + count);
    }

    /**
     * Checks out a visitor without losing their passport or completed visits.
     *
     * @param id wristband number of the departing visitor
     * @return true if the visitor checked out
     */
    boolean checkOutVisitor(int id) {
        Visitor visitor = findVisitor(id);
        if (visitor == null) {
            return false;
        }
        if (visitor.hasLeftPark()) {
            throw new IllegalStateException("Wristband " + id + " has already left the park.");
        }
        for (Attraction attraction : getAttractions()) {
            attraction.removeWaitingVisitor(visitor);
        }
        party.remove(Integer.valueOf(id));
        chariotTeams.remove(id);
        visitor.leavePark();
        System.out.println("Wristband " + id + " checked out of the park.");
        return true;
    }

    /**
     * Registers a staff member under the number on their badge.
     *
     * @param staffId a positive staff number
     * @param name a nonblank staff name
     * @param age age in whole years
     * @param role a nonblank badge role
     * @return the new staff member, or null if the number is already registered
     * @throws InvalidAgeException if the age is negative
     */
    public Staff registerStaff(int staffId, String name, int age, String role)
            throws InvalidAgeException {
        if (staff.containsKey(staffId)) {
            System.out.println("Staff number " + staffId + " is already registered.");
            return null;
        }
        Staff member = new Staff(staffId, name, age, role);
        staff.put(staffId, member);
        System.out.println("Registered " + member);
        return member;
    }

    /**
     * Looks up a staff member by their badge number.
     *
     * @param staffId staff number used in the register
     * @return the registered staff member, or null if the number is unknown
     */
    public Staff findStaff(int staffId) {
        Staff member = staff.get(staffId);
        if (member == null) {
            System.out.println("No staff member found for number " + staffId + ".");
        } else {
            System.out.println("Found " + member);
        }
        return member;
    }

    /**
     * Shows the current staff register in badge order.
     */
    void displayStaff() {
        List<Integer> ids = new ArrayList<>(staff.keySet());
        Collections.sort(ids);
        for (int id : ids) {
            System.out.println(staff.get(id));
        }
        System.out.println("Staff on the register | " + ids.size());
    }

    /**
     * Removes a staff member after they have handed over their attraction.
     *
     * @param id number of the staff member to remove
     */
    void removeStaff(int id) {
        Staff member = findStaff(id);
        if (member == null) {
            return;
        }
        Attraction assigned = otherAssignment(member, null);
        if (assigned != null) {
            throw new IllegalStateException("Release " + assigned.getAttractionId()
                    + " before removing staff " + id + ".");
        }
        staff.remove(id);
        System.out.println("Removed staff " + id + " from the register.");
    }

    /**
     * Assigns a live operator once they are free to work at the attraction.
     *
     * @param attraction attraction receiving the operator
     * @param operator staff member assigned to run the attraction
     */
    void assignOperator(Attraction attraction, Staff operator) {
        Attraction assigned = otherAssignment(operator, attraction);
        if (assigned != null) {
            throw new IllegalStateException("Staff " + operator.getStaffId()
                    + " is already assigned to " + assigned.getAttractionId()
                        + ". Release it first.");
        }
        attraction.assignOperator(operator);
    }

    /**
     * Finds a staff assignment, ignoring the attraction being assigned if supplied.
     *
     * @param member staff member to look up
     * @param current attraction to exclude from the search
     * @return another attraction where the employee is assigned, or {@code null}
     */
    private Attraction otherAssignment(Staff member, Attraction current) {
        for (Attraction attraction : getAttractions()) {
            if (attraction != current && member.equals(attraction.getOperator())) {
                return attraction;
            }
        }
        return null;
    }

    /**
     * Lists the registered attractions in map-code order for reports and backups.
     *
     * @return registered attractions in map-code order
     */
    List<Attraction> getAttractions() {
        List<String> codes = new ArrayList<>(attractions.keySet());
        Collections.sort(codes);
        List<Attraction> ordered = new ArrayList<>();
        for (String code : codes) {
            ordered.add(attractions.get(code));
        }
        return ordered;
    }

    /**
     * Copies the reception register for a backup.
     *
     * @return registered visitors in wristband-number order
     */
    List<Visitor> getVisitors() {
        return new ArrayList<>(visitors.values());
    }

    /**
     * Copies the staff register for a backup.
     *
     * @return registered staff in staff-number order
     */
    List<Staff> getStaffMembers() {
        return new ArrayList<>(staff.values());
    }

    /**
     * Gets the next wristband number for a backup.
     *
     * @return number to assign to the next registered visitor
     */
    long getNextVisitorId() {
        return nextVisitorId;
    }

    /**
     * Restores a visitor with the number already printed on their wristband.
     *
     * @param visitor visitor identified by their wristband
     */
    void restoreVisitor(Visitor visitor) {
        int id = visitor.getVisitorId();
        if (visitors.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate visitor number " + id + ".");
        }
        visitors.put(id, visitor);
        nextVisitorId = Math.max(nextVisitorId, (long) id + 1);
    }

    /**
     * Restores the reception counter after the saved visitor records have been loaded.
     *
     * @param nextId next wristband number stored in the backup
     */
    void restoreNextVisitorId(long nextId) {
        if (nextId < nextVisitorId || nextId > (long) Integer.MAX_VALUE + 1) {
            throw new IllegalArgumentException("Invalid next wristband number " + nextId + ".");
        }
        nextVisitorId = nextId;
    }

    /**
     * Counts the distinct visitors who have been served across the park.
     *
     * @return number of different wristbands in the visit histories
     */
    public int getDistinctVisitorCount() {
        Set<Visitor> admitted = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            admitted.addAll(attraction.getVisitHistory());
        }
        return admitted.size();
    }

    /**
     * Reports visits per attraction in map-code order and prints the park totals.
     *
     * @return total visits, including any repeat visits
     */
    public int reportAttendance() {
        System.out.println("Park attendance by attraction:");
        int visits = 0;
        for (Attraction attraction : getAttractions()) {
            System.out.print(attraction.getAttractionId() + " | ");
            visits += attraction.getVisitCount();
        }
        System.out.println("Park totals | visits " + visits + " | distinct visitors "
                + getDistinctVisitorCount());
        return visits;
    }

    /**
     * Confirms the party at reception in the order entered.
     *
     * @param members visitors who form the confirmed party
     */
    void setParty(List<Visitor> members) {
        List<Integer> ids = new ArrayList<>();
        for (Visitor member : members) {
            int id = member.getVisitorId();
            if (!visitors.containsKey(id) || member.hasLeftPark() || ids.contains(id)) {
                throw new IllegalArgumentException("Check the wristband numbers for the party.");
            }
            ids.add(id);
        }
        party.clear();
        party.addAll(ids);
    }

    /**
     * Copies the party's wristband numbers for route choices and backups.
     *
     * @return copy of the confirmed party as wristband numbers
     */
    List<Integer> getParty() {
        return new ArrayList<>(party);
    }

    /**
     * Turns on the park's sunset lighting cue.
     */
    void beginSunset() {
        afterSunset = true;
    }

    /**
     * Checks if the programme has reached sunset.
     *
     * @return whether the sunset programme has started
     */
    boolean isAfterSunset() {
        return afterSunset;
    }

    /**
     * Saves a visitor's choice for the black and white rounds.
     *
     * @param visitor visitor identified by their wristband
     * @param side chosen team colour
     */
    void chooseChariotTeam(Visitor visitor, String side) {
        if (visitor.hasLeftPark()) {
            throw new IllegalArgumentException("Wristband " + visitor.getVisitorId()
                    + " has left the park.");
        }
        if (!afterSunset) {
            throw new IllegalStateException("Team rounds start after sunset.");
        }
        if (!"black".equals(side) && !"white".equals(side)) {
            throw new IllegalArgumentException("Choose black or white.");
        }
        chariotTeams.put(visitor.getVisitorId(), side);
    }

    /**
     * Gets a wristband's chosen side, or null before the choice has been made.
     *
     * @param visitorId visitor wristband number
     * @return chosen team for the wristband, or {@code null} if no team was chosen
     */
    String getChariotTeam(int visitorId) {
        return chariotTeams.get(visitorId);
    }
}
