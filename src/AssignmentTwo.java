import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs the park demonstrations for Arcana After Dark.
 *
 * @author Zefei Niu
 */
public class AssignmentTwo {
    /* The first wristband number in the reception demonstration. */
    private static final int FIRST_VISITOR_ID = 1001;

    /**
     * Starts the demonstration at the Fool reception.
     */
    public static void main(String[] args) {
        System.out.println("Arcana After Dark");

        // Part 1 - Modelling the park's people.
        try {
            demonstratePeople();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 1 setup: " + exception.getMessage());
        }
    }

    /**
     * Demonstrates registration, age sorting, wristbands and identity checks.
     */
    private static void demonstratePeople() throws InvalidAgeException {
        System.out.println();
        System.out.println("Part 1 - The Fool Reception");

        Staff inspector = new Staff(1001, "Avery Shaw", 34, "Park Inspector");
        System.out.println(inspector);

        List<Visitor> visitors = new ArrayList<>();
        Visitor mira = registerVisitor(visitors, "Mira", 22, false);
        registerVisitor(visitors, "Robin", 19, true);
        Visitor otherMira = registerVisitor(visitors, "Mira", 21, false);

        // Sort a copy so the reception list stays in registration order.
        List<Visitor> byAge = new ArrayList<>(visitors);
        Collections.sort(byAge);
        System.out.println("Visitors by age:");
        for (Visitor visitor : byAge) {
            System.out.println(visitor);
        }
        printCheck("Age order", "1002 -> 1003 -> 1001", visitorOrder(byAge));
        printCheck("Registration order", "1001 -> 1002 -> 1003", visitorOrder(visitors));

        Visitor originalMira = new Visitor(mira.getVisitorId(), mira.getName(), mira.getAge(),
                mira.welcomesInteraction());
        System.out.println("Before flip: " + mira);
        mira.flipWristband();
        System.out.println("After flip:  " + mira);
        printCheck("Wristband after the flip", "1001 / Pumpkin Orange",
                mira.getVisitorId() + " / " + mira.getWristbandColour());
        printCheck("Same visitor number and hash after the flip", "true / true",
                mira.equals(originalMira) + " / " + (mira.hashCode() == originalMira.hashCode()));
        printCheck("Visitors with the same name and different numbers", "false",
                Boolean.toString(mira.equals(otherMira)));

        // Staff and visitors can share a number, so check equality in both directions.
        Object visitorRecord = mira;
        Object staffRecord = inspector;
        printCheck("Visitor and staff member with the same number", "false / false",
                visitorRecord.equals(staffRecord) + " / " + staffRecord.equals(visitorRecord));

        String orderBeforeRejection = visitorOrder(visitors);
        boolean rejected = false;
        try {
            registerVisitor(visitors, "Casey", -1, false);
        } catch (InvalidAgeException exception) {
            rejected = true;
            System.out.println("Registration rejected: " + exception.getMessage());
        }
        printCheck("Negative age rejected and registrations preserved",
                "true / " + orderBeforeRejection, rejected + " / " + visitorOrder(visitors));
        System.out.println("Part 1 complete.");
    }

    /**
     * Issues the next wristband in this reception demonstration.
     *
     * @param visitors the list of successful registrations in this run
     * @throws InvalidAgeException if the age is negative
     */
    private static Visitor registerVisitor(List<Visitor> visitors, String name, int age,
            boolean welcomesInteraction) throws InvalidAgeException {
        int visitorId = FIRST_VISITOR_ID + visitors.size();
        Visitor visitor = new Visitor(visitorId, name, age, welcomesInteraction);
        // Add only after validation so a rejected registration leaves the next number available.
        visitors.add(visitor);
        System.out.println("Registered " + visitor);
        return visitor;
    }

    /**
     * Lists wristband numbers in the supplied order.
     */
    private static String visitorOrder(List<Visitor> visitors) {
        String order = "";
        for (Visitor visitor : visitors) {
            if (!order.isEmpty()) {
                order += " -> ";
            }
            order += visitor.getVisitorId();
        }
        return order;
    }

    /**
     * Prints the result and shows both values when a check fails.
     */
    private static void printCheck(String description, String expected, String actual) {
        if (expected.equals(actual)) {
            System.out.println("[PASS] " + description + " | " + actual);
        } else {
            System.out.println("[FAIL] " + description + " | expected " + expected
                    + " | actual " + actual);
        }
    }
}
