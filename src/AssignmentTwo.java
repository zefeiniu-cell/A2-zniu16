import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Runs the park demonstrations for Arcana After Dark.
 *
 * @author Zefei Niu
 */
public class AssignmentTwo {
    /**
     * Runs the park demonstrations from reception through attendance reporting.
     */
    public static void main(String[] args) {
        System.out.println("Arcana After Dark");

        // Part 1 - Modelling the park's people.
        try {
            demonstratePeople();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 1 setup: " + exception.getMessage());
        }

        // Part 2 - Modelling the park's attractions.
        try {
            demonstrateAttractions();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 2 setup: " + exception.getMessage());
        }

        // Part 3 - Keeping visitors in arrival order.
        try {
            demonstrateWaitingLine();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 3 setup: " + exception.getMessage());
        }

        // Part 4 - Reviewing the visitors served at an attraction.
        try {
            demonstrateVisitHistory();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 4 setup: " + exception.getMessage());
        }

        // Part 5 - Serving one cycle at a time.
        try {
            demonstrateCycles();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 5 setup: " + exception.getMessage());
        }

        // Part 6 - Bringing the attractions together under one park.
        try {
            demonstrateParkManagement();
        } catch (InvalidAgeException exception) {
            System.out.println("[FAIL] Part 6 setup: " + exception.getMessage());
        }
    }

    /**
     * Shows the carousel line before and after taking the first visitor.
     */
    private static void demonstrateWaitingLine() throws InvalidAgeException {
        System.out.println();
        System.out.println("Part 3 - The waiting line");
        Ride carousel = new Ride("13-R01", "Death Midnight Carousel", 4);
        List<Visitor> arrivals = new ArrayList<>();
        registerVisitor(arrivals, "Mira", 22, false);
        registerVisitor(arrivals, "Robin", 19, true);
        registerVisitor(arrivals, "Mira", 21, false);
        registerVisitor(arrivals, "Sam", 24, false);
        registerVisitor(arrivals, "Ellis", 20, true);

        for (Visitor visitor : arrivals) {
            carousel.addVisitorToQueue(visitor);
        }
        carousel.displayQueue();
        carousel.displayQueue();
        printCheck("Line order after two displays", "1001 -> 1002 -> 1003 -> 1004 -> 1005",
                visitorOrder(carousel.getWaitingVisitors()));
        printCheck("Visitors can wait beyond the seats per cycle", "5 waiting / 4 seats",
                carousel.getWaitingVisitors().size() + " waiting / "
                        + carousel.getCapacityPerCycle() + " seats");

        Visitor next = carousel.removeNextVisitor();
        String nextNumber = next == null ? "None" : String.valueOf(next.getVisitorId());
        printCheck("First visitor taken from the line", "1001", nextNumber);
        carousel.displayQueue();
        printCheck("Visitors still waiting", "1002 -> 1003 -> 1004 -> 1005",
                visitorOrder(carousel.getWaitingVisitors()));

        while (carousel.removeNextVisitor() != null) {
            // The last call reports that the line is empty.
        }
        printCheck("Empty line has no more visitors", "0",
                String.valueOf(carousel.getWaitingVisitors().size()));
        System.out.println("Part 3 complete.");
    }

    /**
     * Records a return visit and reviews the carousel history in two orders.
     */
    private static void demonstrateVisitHistory() throws InvalidAgeException {
        System.out.println();
        System.out.println("Part 4 - The visit history");
        Attraction carousel = new Ride("13-R01", "Death Midnight Carousel", 4);
        List<Visitor> visitors = new ArrayList<>();
        Visitor mira = registerVisitor(visitors, "Mira", 22, false);
        Visitor robin = registerVisitor(visitors, "Robin", 19, true);
        Visitor otherMira = registerVisitor(visitors, "Mira", 21, false);
        Visitor sam = registerVisitor(visitors, "Sam", 24, false);

        carousel.recordVisit(otherMira);
        carousel.recordVisit(robin);
        carousel.recordVisit(mira);
        carousel.recordVisit(otherMira);

        // A fresh lookup carries the same wristband number with the orange side showing.
        Visitor lookup = new Visitor(otherMira.getVisitorId(), otherMira.getName(),
                otherMira.getAge(), true);
        printCheck("Same wristband number found", "true", String.valueOf(carousel.hasVisited(lookup)));
        printCheck("Visitor with no recorded visit", "false", String.valueOf(carousel.hasVisited(sam)));
        printCheck("Visit count includes the return visit", "4", String.valueOf(carousel.getVisitCount()));

        carousel.displayVisitHistory();
        printCheck("Visit history by age", "1002 -> 1003 -> 1003 -> 1001",
                visitorOrder(carousel.displayVisitHistoryByAge()));
        printCheck("Visit history by name and wristband number", "1001 -> 1003 -> 1003 -> 1002",
                visitorOrder(carousel.displayVisitHistoryByNameAndId()));
        carousel.displayVisitHistory();
        printCheck("Original service order after sorting", "1003 -> 1002 -> 1001 -> 1003",
                visitorOrder(carousel.getVisitHistory()));
        System.out.println("Part 4 complete.");
    }

    /**
     * Runs the midnight carousel and contrasts an empty ride with an empty show.
     */
    private static void demonstrateCycles() throws InvalidAgeException {
        System.out.println();
        System.out.println("Part 5 - Attraction cycles");
        Staff operator = new Staff(1042, "Morgan Blake", 29, "Night Watch");
        Staff theatreKeeper = new Staff(1047, "Avery Shaw", 34, "Theatre Keeper");
        Ride carousel = new Ride("13-R01", "Death Midnight Carousel", 2);
        Ride wheel = new Ride("10-R01", "Wheel of Fortune Ferris Wheel", 4);
        Show theatre = new Show("10-S01", "Wheel of Fortune Puppet Theatre", 2);

        List<Visitor> visitors = new ArrayList<>();
        Visitor mira = registerVisitor(visitors, "Mira", 22, false);
        Visitor robin = registerVisitor(visitors, "Robin", 19, true);
        Visitor otherMira = registerVisitor(visitors, "Mira", 21, false);

        carousel.assignOperator(operator);
        for (Visitor visitor : visitors) {
            carousel.addVisitorToQueue(visitor);
        }
        checkCycle("Carousel boards from the front", carousel,
                "true | cycles 1 | waiting [1003] | history [1001 -> 1002]");

        carousel.removeOperator();
        checkCycle("Carousel refuses without an operator", carousel,
                "false | cycles 1 | waiting [1003] | history [1001 -> 1002]");
        carousel.assignOperator(operator);
        carousel.beginInspection();
        checkCycle("Carousel refuses during inspection", carousel,
                "false | cycles 1 | waiting [1003] | history [1001 -> 1002]");
        carousel.finishInspection(true);
        checkCycle("Carousel resumes after inspection", carousel,
                "true | cycles 2 | waiting [] | history [1001 -> 1002 -> 1003]");

        carousel.removeOperator();
        wheel.assignOperator(operator);
        checkCycle("Empty Ferris wheel refuses to run", wheel,
                "false | cycles 0 | waiting [] | history []");

        theatre.assignOperator(theatreKeeper);
        checkCycle("Show runs to an empty house", theatre,
                "true | cycles 1 | waiting [] | history []");
        theatre.addVisitorToQueue(mira);
        theatre.addVisitorToQueue(robin);
        checkCycle("Show admits its waiting audience", theatre,
                "true | cycles 2 | waiting [] | history [1001 -> 1002]");
        theatre.addVisitorToQueue(otherMira);
        theatre.removeOperator();
        checkCycle("Show refuses without an operator", theatre,
                "false | cycles 2 | waiting [1003] | history [1001 -> 1002]");
        System.out.println("Part 5 complete.");
    }

    /**
     * Registers people and attractions and follows three friends around the park.
     */
    private static void demonstrateParkManagement() throws InvalidAgeException {
        System.out.println();
        System.out.println("Part 6 - Managing the park");
        ThemePark park = new ThemePark();
        Staff originalOperator = park.registerStaff(1042, "Morgan Blake", 29, "Ride Operator");
        park.registerStaff(1047, "Avery Shaw", 34, "Theatre Keeper");
        Staff duplicateStaff = park.registerStaff(1042, "Rowan Vale", 28, "Ride Operator");
        Staff operator = park.findStaff(1042);
        Staff theatreKeeper = park.findStaff(1047);
        printCheck("Duplicate staff number keeps the original record", "true / true",
                (duplicateStaff == null) + " / " + (operator == originalOperator));

        Visitor mira = park.registerVisitor("Mira", 22, false);
        Visitor robin = park.registerVisitor("Robin", 19, true);
        Visitor otherMira = park.registerVisitor("Mira", 21, false);
        printCheck("Wristbands issued in registration order", "1001 / 1002 / 1003",
                mira.getVisitorId() + " / " + robin.getVisitorId() + " / " + otherMira.getVisitorId());

        Ride wheel = new Ride("10-R01", "Wheel of Fortune Ferris Wheel", 4);
        Show puppetTheatre = new Show("10-S01", "Wheel of Fortune Puppet Theatre", 2);
        Show strength = new Show("08-S01", "Strength Puppet Show", 12);
        Ride coaster = new Ride("12-R01", "Hanged Man Roller Coaster", 4);
        Ride bumperCars = new Ride("07-R01", "Chariot Bumper Cars", 4);
        Ride nightVoyage = new Ride("18-R01", "Moon Night Voyage", 4);
        park.registerAttraction(wheel);
        park.registerAttraction(puppetTheatre);
        park.registerAttraction(strength);
        park.registerAttraction(coaster);
        park.registerAttraction(bumperCars);
        park.registerAttraction(nightVoyage);

        boolean duplicateAttraction = park.registerAttraction(
                new Ride("10-R01", "Spare Ferris Wheel", 2));
        printCheck("Duplicate attraction code keeps the original entry", "false / true",
                duplicateAttraction + " / " + (park.findAttraction("10-R01") == wheel));
        printCheck("Find the puppet theatre by its own code", "true",
                Boolean.toString(park.findAttraction("10-S01") == puppetTheatre));
        printCheck("Unknown attraction code", "true",
                Boolean.toString(park.findAttraction("21-S01") == null));

        List<Visitor> friends = new ArrayList<>();
        friends.add(mira);
        friends.add(robin);
        friends.add(otherMira);
        joinGroupLine(wheel, friends);
        runParkCycle(wheel, operator);

        // Two friends go to Strength, and the other Mira goes to the coaster.
        strength.addVisitorToQueue(mira);
        strength.addVisitorToQueue(robin);
        coaster.addVisitorToQueue(otherMira);
        runParkCycle(strength, theatreKeeper);
        runParkCycle(coaster, operator);

        joinGroupLine(bumperCars, friends);
        runParkCycle(bumperCars, operator);
        joinGroupLine(nightVoyage, friends);
        runParkCycle(nightVoyage, operator);
        printCheck("Completed visits at the five stops", "3 / 2 / 1 / 3 / 3",
                wheel.getVisitHistory().size() + " / " + strength.getVisitHistory().size()
                        + " / " + coaster.getVisitHistory().size() + " / "
                        + bumperCars.getVisitHistory().size() + " / "
                        + nightVoyage.getVisitHistory().size());
        printCheck("Attendance after the friends' route", "12 visits / 3 distinct visitors",
                park.reportAttendance() + " visits / " + park.getDistinctVisitorCount()
                        + " distinct visitors");

        Visitor sam = park.registerVisitor("Sam", 24, false);
        Visitor arriving = park.findVisitor(1004);
        printCheck("New visitor is available for lookup", "true",
                Boolean.toString(arriving == sam));
        puppetTheatre.addVisitorToQueue(arriving);
        printCheck("Admitted count with a new visitor still in line", "3",
                String.valueOf(park.getDistinctVisitorCount()));
        wheel.addVisitorToQueue(mira);
        runParkCycle(wheel, operator);
        printCheck("Attendance after a repeat visit", "13 visits / 3 distinct visitors",
                park.reportAttendance() + " visits / " + park.getDistinctVisitorCount()
                        + " distinct visitors");
        System.out.println("Part 6 complete.");
    }

    /**
     * Adds a group to one attraction's line in the order they arrive.
     */
    private static void joinGroupLine(Attraction attraction, List<Visitor> group) {
        for (Visitor visitor : group) {
            attraction.addVisitorToQueue(visitor);
        }
    }

    /**
     * Assigns an operator for one scheduled cycle, then releases them for the next stop.
     */
    private static void runParkCycle(Attraction attraction, Staff operator) {
        attraction.assignOperator(operator);
        attraction.runCycle();
        attraction.removeOperator();
    }

    /**
     * Shows the waiting line, history and cycle count around one attempt.
     */
    private static void checkCycle(String description, Attraction attraction, String expected) {
        System.out.println();
        System.out.println(attraction.getName() + " before: " + cycleState(attraction));
        boolean ran = attraction.runCycle();
        printCheck(description, expected, ran + " | " + cycleState(attraction));
    }

    /**
     * Lists the cycle count and wristbands in their current order.
     */
    private static String cycleState(Attraction attraction) {
        return "cycles " + attraction.getCyclesRun()
                + " | waiting [" + visitorOrder(attraction.getWaitingVisitors()) + "]"
                + " | history [" + visitorOrder(attraction.getVisitHistory()) + "]";
    }

    /**
     * Shows operator handover and the checks that close rides and washrooms.
     */
    private static void demonstrateAttractions() throws InvalidAgeException {
        System.out.println();
        System.out.println("Part 2 - Attractions and inspections");
        Staff operator = new Staff(1042, "Morgan Blake", 29, "Night Watch");
        Staff inspector = new Staff(1076, "Rowan Vale", 34, "Park Inspector");
        Ride carousel = new Ride("13-R01", "Death Midnight Carousel", 4);
        Attraction show = new Show("08-S01", "Strength Puppet Show", 12);
        Toilet washroom = new Toilet("Temperance Washroom");
        System.out.println(carousel);
        System.out.println(show);
        System.out.println(washroom.getName());

        carousel.assignOperator(operator);
        printCheck("Carousel operator assigned", "true",
                Boolean.toString(carousel.getOperator() == operator));
        carousel.removeOperator();
        printCheck("Carousel operator removed", "true",
                Boolean.toString(carousel.getOperator() == null));
        carousel.assignOperator(operator);
        printCheck("Carousel operator restored", "true",
                Boolean.toString(carousel.getOperator() == operator));

        checkInspection("Carousel passes inspection", inspector, carousel, true, "true / Passed / true");
        checkInspection("Washroom passes inspection", inspector, washroom, true, "true / Passed / true");
        checkInspection("Washroom stays closed after a failed check", inspector, washroom, false,
                "true / Failed / false");
        checkInspection("Washroom reopens after a successful recheck", inspector, washroom, true,
                "true / Passed / true");

        // The puppet show shares the attraction details but has no inspection state.
        printCheck("Puppet show supports inspection", "false",
                Boolean.toString(show instanceof Inspectable));
        boolean wrongTypeRejected = false;
        try {
            new Show("13-R01", "Strength Puppet Show", 12);
        } catch (IllegalArgumentException exception) {
            wrongTypeRejected = true;
            System.out.println(exception.getMessage());
        }
        printCheck("Show rejects a ride code", "true", Boolean.toString(wrongTypeRejected));
        System.out.println("Part 2 complete.");
    }

    /**
     * Verifies closure during a check, the recorded result and the final status.
     */
    private static void checkInspection(String description, Staff inspector, Inspectable facility,
            boolean passed, String expected) {
        boolean closedDuringCheck = inspector.performInspection(facility, passed);
        String actual = closedDuringCheck + " / " + facility.getLastInspectionResult()
                + " / " + facility.isOpen();
        printCheck(description, expected, actual);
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
        int visitorId = ThemePark.FIRST_VISITOR_ID + visitors.size();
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
