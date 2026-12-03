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
    /* The first wristband number issued on a new day. */
    static final int FIRST_VISITOR_ID = 1001;

    /* The same card can appear on several attractions, but each full map code is unique. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /* Each visitor has one record, even when they appear in several visit histories. */
    private final Map<Integer, Visitor> visitors = new HashMap<>();

    /* Staff numbers belong to a separate register from wristband numbers. */
    private final Map<Integer, Staff> staff = new HashMap<>();

    /* The next number available at reception. */
    private int nextVisitorId = FIRST_VISITOR_ID;

    /**
     * Adds an attraction under its map code and protects any existing entry.
     *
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
     * @throws InvalidAgeException if the age is negative
     */
    public Visitor registerVisitor(String name, int age, boolean welcomesInteraction)
            throws InvalidAgeException {
        Visitor visitor = new Visitor(nextVisitorId, name, age, welcomesInteraction);
        visitors.put(visitor.getVisitorId(), visitor);
        nextVisitorId++;
        System.out.println("Registered " + visitor);
        return visitor;
    }

    /**
     * Looks up a reception record by wristband number.
     *
     * @return the registered visitor, or null if the number is unknown
     */
    public Visitor findVisitor(int visitorId) {
        Visitor visitor = visitors.get(visitorId);
        if (visitor == null) {
            System.out.println("No visitor found for wristband " + visitorId + ".");
        } else {
            System.out.println("Found " + visitor);
        }
        return visitor;
    }

    /**
     * Registers a staff member under the number on their badge.
     *
     * @param staffId a positive staff number
     * @param name a nonblank staff name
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
     * Counts the distinct visitors who have been served across the park.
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
        List<String> codes = new ArrayList<>(attractions.keySet());
        Collections.sort(codes);
        int visits = 0;
        for (String code : codes) {
            System.out.print(code + " | ");
            visits += attractions.get(code).getVisitCount();
        }
        System.out.println("Park totals | visits " + visits + " | distinct visitors "
                + getDistinctVisitorCount());
        return visits;
    }
}
