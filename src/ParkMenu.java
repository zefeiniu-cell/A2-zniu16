import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Shows numbered choices and passes the selected IDs to the park desk.
 *
 * @author Zefei Niu
 */
final class ParkMenu {
    /** The badge option for entering a role outside the preset list. */
    private static final int CUSTOM_ROLE = 4;

    /** The last badge option shown when editing an existing role. */
    private static final int KEEP_ROLE = 5;

    /* The desk and menu share the same stream so prompts consume one answer at a time. */
    /** Reads menu choices and form fields. */
    private final Scanner input;

    /**
     * Shares the scanner already used by the reception desk.
     *
     * @param input scanner for the shared console input
     */
    ParkMenu(Scanner input) {
        this.input = input;
    }

    /**
     * Selects the starting colour without having to type its name.
     *
     * @return selected colour, or {@code null} if cancelled
     */
    String wristbandColour() {
        int colour = pick("Wristband colour", "Pumpkin Orange", "Moon Mist Purple");
        if (colour == 0) {
            return null;
        }
        return colour == 1 ? "orange" : "purple";
    }

    /**
     * Offers the regular badge roles and keeps a custom role available.
     *
     * @param current existing value kept on an empty answer
     * @return chosen badge role, or {@code null} if cancelled
     */
    String badgeRole(String current) {
        List<String> roles = new ArrayList<>(Arrays.asList("Ride Operator", "Theatre Keeper",
                "Park Inspector", "Enter another role"));
        if (current != null) {
            roles.add("Keep " + current);
        }
        int chosen = pick("Badge role", roles, "Cancel");
        if (chosen == 0) {
            return null;
        }
        if (chosen == KEEP_ROLE) {
            return current;
        }
        if (chosen == CUSTOM_ROLE) {
            return requiredText("Badge role");
        }
        return roles.get(chosen - 1);
    }

    /**
     * Shows what the receptionist can do in each section.
     */
    void showDeskOptions() {
        System.out.println();
        System.out.println("1. Reception records");
        System.out.println("   Register, find or edit records. Check out guests or remove staff.");
        System.out.println("2. Attractions and queues");
        System.out.println("   Manage attractions, parties, queues and Ferris wheel cabins.");
        System.out.println("3. Staff and operations");
        System.out.println("   Assign operators, inspect rides or run one or two attractions.");
        System.out.println("4. Wristbands, after dark and stamps");
        System.out.println("   Flip wristbands, start sunset events, or stamp and view passports.");
        System.out.println("5. Reports and backups");
        System.out.println("   Check visit history and park totals, or save and load the park.");
        System.out.println("0. Return to main menu");
    }

    /**
     * Turns a numbered selection into an action for the same desk used by shortcuts.
     *
     * @param option selected desk category or shortcut
     * @param park park whose records are being used
     * @return command to execute, or {@code null} after returning from a submenu
     */
    String selectAction(String option, ThemePark park) {
        switch (option) {
            case "1": return reception(park);
            case "2": return attractions(park);
            case "3": return operations(park);
            case "4": return afterDark(park);
            case "5": return reports(park);
            default:
                if (option.matches("\\d+")) {
                    System.out.println("Choose a desk option from 0 to 5.");
                    return null;
                }
                return option;
        }
    }

    /**
     * Picks a receptionist action and the relevant record.
     *
     * @param park park whose records are being used
     * @return reception command, or {@code null} if cancelled
     */
    private String reception(ThemePark park) {
        switch (pick("Reception records", "Register visitor", "Register staff", "List records",
                "Find a record", "Edit a record", "Check out a visitor or remove staff")) {
            case 1: return "visitor";
            case 2: return "staff";
            case 3: return personAction("list", park);
            case 4: return personAction("find", park);
            case 5: return personAction("edit", park);
            case 6: return personAction("remove", park);
            default: return null;
        }
    }

    /**
     * Picks a register and, when needed, a person from that register.
     *
     * @param action command verb to build
     * @param park park whose records are being used
     * @return command with the selected person type and number, or {@code null}
     */
    private String personAction(String action, ThemePark park) {
        int type = pick("Which register?", "Visitors", "Staff");
        if (type == 0) {
            return null;
        }
        if ("list".equals(action)) {
            return type == 1 ? "list visitors" : "list staff";
        }
        if (type == 1) {
            return command(action + " visitor", visitorId(park, "find".equals(action)));
        }
        return command(action + " staff", staffId(park));
    }

    /**
     * Selects attractions and one or more visitors by their displayed positions.
     *
     * @param park park whose records are being used
     * @return attraction or queue command, or {@code null} if cancelled
     */
    private String attractions(ThemePark park) {
        switch (pick("Attractions and queues", "Show the park map", "Set up a party",
                "Board a Ferris wheel cabin", "Join a queue", "View a queue", "Leave a queue",
                "Register a new attraction")) {
            case 1: return "map";
            case 2: return command("party", guestIds(park, Integer.MAX_VALUE, false));
            case 3: return command("cabin", guestIds(park, 4, true));
            case 4: return queueAction("queue", park);
            case 5: return command("line", venueCode(park, "Choose an attraction", null, false));
            case 6: return queueAction("leave", park);
            case 7: return newVenue();
            default: return null;
        }
    }

    /**
     * Collects the fields needed to register a new ride or show.
     *
     * @return the registration command, or null if the form was cancelled
     */
    private String newVenue() {
        String type = select("Attraction type", "Ride", "Show");
        if (type == null) {
            return null;
        }
        String code = requiredText("Attraction code");
        if (code == null) {
            return null;
        }
        String name = requiredText("Attraction name");
        if (name == null) {
            return null;
        }
        Integer seats = readNumber("Seats per cycle", 1, Integer.MAX_VALUE, null);
        if (seats == null) {
            return null;
        }

        int restriction = pick("Age limits", "No age limits", "Set age limits");
        if (restriction == 0) {
            return null;
        }
        if (restriction == 1) {
            return command("newvenue", type, code, seats.toString(), "0",
                    String.valueOf(Integer.MAX_VALUE), name);
        }

        Integer minimum = readNumber("Minimum age", 0, Integer.MAX_VALUE, null);
        if (minimum == null) {
            return null;
        }
        Integer maximum = readNumber("Maximum age (Enter for no upper limit)", minimum,
                Integer.MAX_VALUE, Integer.MAX_VALUE);
        return maximum == null ? null : command("newvenue", type, code, seats.toString(),
                minimum.toString(), maximum.toString(), name);
    }

    /**
     * Keeps a required field on screen until it has a value.
     *
     * @param label the field to display
     * @return the entered text, or null if the input ended
     */
    String requiredText(String label) {
        while (true) {
            System.out.print(label + ": ");
            if (!input.hasNextLine()) {
                return null;
            }
            String value = input.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println(label + " is required.");
        }
    }

    /**
     * Repeats a numerical field until the answer is within the accepted range.
     *
     * @param label the field to display
     * @param minimum the smallest accepted number
     * @param maximum the largest accepted number
     * @param defaultValue the value for a blank answer, or null if input is required
     * @return the number, or null if the input ended
     */
    Integer readNumber(String label, int minimum, int maximum, Integer defaultValue) {
        while (true) {
            System.out.print(label + ": ");
            if (!input.hasNextLine()) {
                return null;
            }
            String value = input.nextLine().trim();
            if (defaultValue != null && value.isEmpty()) {
                return defaultValue;
            }
            Integer number = parseWholeNumber(value);
            if (number != null && number >= minimum && number <= maximum) {
                return number;
            }
            String range = maximum == Integer.MAX_VALUE
                    ? "of at least " + minimum : "from " + minimum + " to " + maximum;
            System.out.println("Enter a whole number " + range + ".");
        }
    }

    /**
     * Tries to parse a signed decimal integer without interrupting a form.
     *
     * @param value the text to parse
     * @return the integer, or null for malformed input or overflow
     */
    static Integer parseWholeNumber(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Picks a queue and the visitors who want to join or leave it.
     *
     * @param action command verb to build
     * @param park park whose records are being used
     * @return queue command for the selected venue and visitors, or {@code null}
     */
    private String queueAction(String action, ThemePark park) {
        String venue = venueCode(park, "Choose an attraction", null, false);
        if (venue == null) {
            return null;
        }
        if ("queue".equals(action)) {
            return command("queue", venue, guestIds(park, Integer.MAX_VALUE, true));
        }
        return command("leave", venue, visitorId(park, false));
    }

    /**
     * Selects staff assignments, inspection outcomes and attraction cycles.
     *
     * @param park park whose records are being used
     * @return staff or operating command, or {@code null} if cancelled
     */
    private String operations(ThemePark park) {
        int action = pick("Staff and operations", "Assign an operator", "Release an operator",
                "Inspect a ride", "Run one attraction", "Run two attractions together");
        if (action == 0) {
            return null;
        }
        String venue = venueCode(park, "Choose an attraction", null, action == 3);
        if (venue == null) {
            return null;
        }
        switch (action) {
            case 1: return command("assign", venue, staffId(park));
            case 2: return command("release", venue);
            case 3: return command("inspect", venue, select("Inspection", "start", "pass", "fail"));
            case 4: return command("cycle", venue);
            case 5:
                return command("parallel", venue,
                        venueCode(park, "Choose the second attraction", venue, false));
            default: return null;
        }
    }

    /**
     * Selects a wristband, programme or passport action.
     *
     * @param park park whose records are being used
     * @return wristband, sunset or passport command, or {@code null} if cancelled
     */
    private String afterDark(ThemePark park) {
        switch (pick("Wristbands, after dark and stamps", "Flip a wristband",
                "Start the sunset programme",
                "Choose a Chariot team", "Enter a portrait", "Stamp at an attraction exit",
                "Use the Lovers stamp", "Use the handwheel stamp", "View a passport")) {
            case 1: return command("band", visitorId(park, false));
            case 2: return "sunset";
            case 3:
                String guest = visitorId(park, false);
                return guest == null
                        ? null : command("team", guest, select("Chariot team", "black", "white"));
            case 4: return command("portrait", visitorId(park, false));
            case 5:
                String venue = venueCode(park, "Choose the exit", null, false);
                return venue == null ? null : command("stamp", venue, visitorId(park, false));
            case 6: return command("press lovers", guestIds(park, 2, false));
            case 7: return command("press wheel", visitorId(park, false));
            case 8: return command("book", visitorId(park, true));
            default: return null;
        }
    }

    /**
     * Selects a report or uses the default backup unless a custom path is chosen.
     *
     * @param park park whose records are being used
     * @return report or backup command, or {@code null} if cancelled
     */
    private String reports(ThemePark park) {
        switch (pick("Reports and backups", "Attendance totals", "Visit history",
                "Save to default backup", "Load the default backup", "Save to a chosen file",
                    "Load a chosen file")) {
            case 1: return "report";
            case 2:
                String venue = venueCode(park, "Choose an attraction", null, false);
                return venue == null ? null
                        : command("history", venue, select("History order", "service", "age",
                            "name"));
            case 3: return "save";
            case 4: return "load";
            case 5: return command("save", backupFile());
            case 6: return command("load", backupFile());
            default: return null;
        }
    }

    /**
     * Reads the path when the user chooses a named backup.
     *
     * @return entered backup path, or {@code null} if cancelled
     */
    private String backupFile() {
        System.out.print("Backup path (Enter to cancel): ");
        String path = input.hasNextLine() ? input.nextLine().trim() : "";
        return path.isEmpty() ? null : path;
    }

    /**
     * Shows the map codes by name and excludes options the action cannot use.
     *
     * @param park park whose records are being used
     * @param prompt prompt shown to the operator
     * @param exclude map code to omit, or {@code null} to show all matching attractions
     * @param inspection whether to list only attractions that support inspections
     * @return map code for the selected attraction, or {@code null} if cancelled
     */
    private String venueCode(ThemePark park, String prompt, String exclude, boolean inspection) {
        List<Attraction> venues = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        for (Attraction venue : park.getAttractions()) {
            String code = venue.getAttractionId();
            if (!code.equals(exclude) && (!inspection || venue instanceof Inspectable)) {
                venues.add(venue);
                labels.add(code + " | " + venue.getName() + ParkConsole.ageNotice(venue));
            }
        }
        if (venues.isEmpty()) {
            System.out.println("No attractions match this choice.");
            return null;
        }
        int chosen = pick(prompt, labels, "Back");
        return chosen == 0 ? null : venues.get(chosen - 1).getAttractionId();
    }

    /**
     * Picks the staff number from the displayed staff records.
     *
     * @param park park whose records are being used
     * @return selected staff number as text, or {@code null} if cancelled
     */
    private String staffId(ThemePark park) {
        List<Staff> staff = park.getStaffMembers();
        if (staff.isEmpty()) {
            System.out.println("Register a member of staff first.");
            return null;
        }
        List<String> labels = new ArrayList<>();
        for (Staff member : staff) {
            labels.add(member.toString());
        }
        int chosen = pick("Choose a staff member", labels, "Back");
        return chosen == 0 ? null : String.valueOf(staff.get(chosen - 1).getStaffId());
    }

    /**
     * Picks one wristband from the visitors applicable to the action.
     *
     * @param park park whose records are being used
     * @param includeDeparted whether to show visitors who have checked out
     * @return selected wristband number as text, or {@code null} if cancelled
     */
    private String visitorId(ThemePark park, boolean includeDeparted) {
        List<Visitor> visitors = visitors(park, includeDeparted);
        if (visitors.isEmpty()) {
            System.out.println("No visitors match this choice.");
            return null;
        }
        int chosen = pick("Choose a visitor", visitorLabels(visitors), "Back");
        return chosen == 0 ? null : String.valueOf(visitors.get(chosen - 1).getVisitorId());
    }

    /**
     * Selects the existing party or collects visitors in the order chosen.
     *
     * @param park park whose records are being used
     * @param capacity maximum number of guests selectable for the operation
     * @param allowParty whether to offer the confirmed party as a selection
     * @return selected wristband tokens or party shortcut, or {@code null} if cancelled
     */
    private String guestIds(ThemePark park, int capacity, boolean allowParty) {
        if (allowParty && !park.getParty().isEmpty()) {
            int mode = pick("Who is joining?", "Choose visitors", "Use the confirmed party");
            if (mode == 0) {
                return null;
            }
            if (mode == 2) {
                return "party";
            }
        }
        List<Visitor> remaining = visitors(park, false);
        if (remaining.isEmpty()) {
            System.out.println("Register a visitor first.");
            return null;
        }
        List<String> chosen = new ArrayList<>();
        while (true) {
            List<String> labels = chosen.size() < capacity
                    ? visitorLabels(remaining) : new ArrayList<>();
            if (!chosen.isEmpty()) {
                labels.add("Confirm " + chosen.size() + (chosen.size() == 1
                        ? " visitor" : " visitors"));
            }
            int index = pick("Choose a visitor (" + chosen.size() + " selected)", labels, "Cancel");
            if (index == 0) {
                return null;
            }
            if (!chosen.isEmpty() && index == labels.size()) {
                return String.join(" ", chosen);
            }
            Visitor guest = remaining.remove(index - 1);
            chosen.add(String.valueOf(guest.getVisitorId()));
            System.out.println("Selected " + guest);
        }
    }

    /**
     * Lists the available wristbands by name, then by number.
     *
     * @param park park whose records are being used
     * @param includeDeparted whether to show visitors who have checked out
     * @return eligible visitors available in the selection list
     */
    private List<Visitor> visitors(ThemePark park, boolean includeDeparted) {
        List<Visitor> available = new ArrayList<>();
        for (Visitor guest : park.getVisitors()) {
            if (includeDeparted || !guest.hasLeftPark()) {
                available.add(guest);
            }
        }
        available.sort(new VisitorNameComparator());
        return available;
    }

    /**
     * Identifies each visitor and marks archived records when shown.
     *
     * @param visitors visitors to process in list order
     * @return labels in the same order as the visitor list
     */
    private List<String> visitorLabels(List<Visitor> visitors) {
        List<String> labels = new ArrayList<>();
        for (Visitor guest : visitors) {
            labels.add(guest + (guest.hasLeftPark() ? " | checked out" : ""));
        }
        return labels;
    }

    /**
     * Returns the label of a selected command argument.
     *
     * @param prompt prompt shown to the operator
     * @param options choices in their displayed order
     * @return selected option text, or {@code null} if cancelled
     */
    private String select(String prompt, String... options) {
        int chosen = pick(prompt, options);
        return chosen == 0 ? null : options[chosen - 1];
    }

    /**
     * Shows a fixed list of actions with a back option.
     *
     * @param prompt prompt shown to the operator
     * @param options choices in their displayed order
     * @return one-based choice, or zero if cancelled or input ends
     */
    private int pick(String prompt, String... options) {
        return pick(prompt, Arrays.asList(options), "Back");
    }

    /**
     * Repeats the same choice after a typo, and treats 0 or end of input as back.
     *
     * @param prompt prompt shown to the operator
     * @param options choices in their displayed order
     * @param back label for the zero option
     * @return one-based choice, or zero if cancelled or input ends
     */
    private int pick(String prompt, List<String> options, String back) {
        System.out.println(prompt);
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }
        System.out.println("0. " + back);
        while (true) {
            System.out.print("Choose 0-" + options.size() + ": ");
            if (!input.hasNextLine()) {
                return 0;
            }
            String answer = input.nextLine().trim();
            Integer index = parseWholeNumber(answer);
            if (index != null && index >= 0 && index <= options.size()) {
                return index;
            }
            System.out.println("Enter a number from 0 to " + options.size() + ".");
        }
    }

    /**
     * Stops a command when any required choice was cancelled.
     *
     * @param action command verb to build
     * @param arguments tokens to append to the command verb
     * @return command line, or {@code null} if an argument was cancelled
     */
    private String command(String action, String... arguments) {
        StringBuilder command = new StringBuilder(action);
        for (String argument : arguments) {
            if (argument == null) {
                return null;
            }
            command.append(' ').append(argument);
        }
        return command.toString();
    }
}
