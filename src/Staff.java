/**
 * A staff member at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class Staff {
    /** The staff member's number. */
    private final int staffId;

    /** The staff member's registered name. */
    private String name;

    /** The staff member's age in completed years. */
    private int age;

    /** The role used on the staff member's badge. */
    private String role;

    /**
     * Creates a staff record with a badge role.
     *
     * @param staffId a positive staff number
     * @param name a nonblank staff name
     * @param age age in whole years
     * @param role a nonblank badge role
     * @throws InvalidAgeException if the age is negative
     */
    public Staff(int staffId, String name, int age, String role) throws InvalidAgeException {
        if (staffId <= 0) {
            throw new IllegalArgumentException("Staff number must be positive.");
        }
        this.staffId = staffId;
        updateDetails(name, age, role);
    }

    /**
     * Corrects a staff record while keeping the same badge number.
     *
     * @param name name displayed in the register
     * @param age age in whole years
     * @param role role displayed on the staff badge
     * @throws InvalidAgeException if the age is negative
     */
    void updateDetails(String name, int age, String role) throws InvalidAgeException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff name must not be blank.");
        }
        if (age < 0) {
            throw new InvalidAgeException(age);
        }
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff role must not be blank.");
        }

        this.name = name.trim();
        this.age = age;
        this.role = role.trim();
    }

    /**
     * Gets the staff number.
     *
     * @return unique staff number
     */
    public int getStaffId() {
        return staffId;
    }

    /**
     * Gets the staff member's registered name.
     *
     * @return name shown to the operator
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the staff member's age in completed years.
     *
     * @return current age in whole years
     */
    public int getAge() {
        return age;
    }

    /**
     * Gets the role printed on the staff member's badge.
     *
     * @return role printed on the staff badge
     */
    public String getRole() {
        return role;
    }

    /**
     * Inspects any facility with the shared inspection operations.
     *
     * @param facility a ride, washroom or other inspectable facility
     * @param passed the result used in the scripted inspection
     * @return true if the facility was closed while being checked
     */
    public boolean performInspection(Inspectable facility, boolean passed) {
        if (facility == null) {
            throw new IllegalArgumentException("Choose a facility to inspect.");
        }
        facility.beginInspection();
        boolean closed = !facility.isOpen();
        String status = closed ? "closed" : "open";
        System.out.println("Staff " + staffId + " checked " + facility.getName()
                + " while it was " + status + ".");
        facility.finishInspection(passed);
        return closed;
    }

    /**
     * Matches staff records by staff number.
     */
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Staff)) {
            return false;
        }
        Staff staff = (Staff) other;
        return staffId == staff.staffId;
    }

    /**
     * Uses the stable staff number as the staff member's hash code.
     */
    @Override
    public int hashCode() {
        return staffId;
    }

    /**
     * Formats the staff member's complete record for the console.
     */
    @Override
    public String toString() {
        return "Staff " + staffId + " | " + name + " | Age " + age + " | " + role;
    }
}
