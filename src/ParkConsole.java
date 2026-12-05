import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Runs the live reception desk and attraction controls for Arcana After Dark.
 *
 * @author Zefei Niu
 */
public final class ParkConsole {
    /** Map code of the Ferris wheel used by the cabin command. */
    private static final String WHEEL = "10-R01";
    /** Map code of the bumper cars with after-dark teams. */
    private static final String CHARIOT = "07-R01";
    /** Map code of the night voyage that opens at sunset. */
    private static final String MOON = "18-R01";
    /** Map code of the portrait house with the invitation scene. */
    private static final String PORTRAITS = "15-R01";
    /** Map code used to register the Hanged Man Roller Coaster. */
    private static final String COASTER = "12-R01";

    /** Highest age accepted when registering a person at the desk. */
    private static final int MAX_AGE = 120;

    /* Each working directory keeps its own default backup. */
    /** The filename used when saving or loading without a path. */
    private static final File DEFAULT_SAVE = new File("arcana-live.txt");

    /** Park currently being operated at this desk. */
    private ThemePark park = new ThemePark();
    /** Reader and writer for park backup files. */
    private final ParkSave saves = new ParkSave();
    /** Scanner shared by the desk and its menu. */
    private final Scanner input;
    /** Numbered menu and input prompts used by the desk. */
    private final ParkMenu menu;

    /** Exit where each visitor can currently collect a stamp. */
    private final Map<Integer, String> atExit = new HashMap<>();

    /**
     * Sets up the venues for a new day at the desk.
     *
     * @param input scanner for the shared console input
     */
    ParkConsole(Scanner input) {
        this.input = input;
        menu = new ParkMenu(input);
        park.registerAttraction(new Ride(WHEEL, "Wheel of Fortune Ferris Wheel", 4));
        park.registerAttraction(new Show("10-S01", "Wheel of Fortune Puppet Theatre", 12));
        park.registerAttraction(new Show("08-S01", "Strength Puppet Show", 12));
        Ride coaster = new Ride(COASTER, "Hanged Man Roller Coaster", 4);
        coaster.setAgeLimits(12, 65);
        park.registerAttraction(coaster);
        park.registerAttraction(new Ride("13-R01", "Death Midnight Carousel", 4));
        Ride portraits = new Ride(PORTRAITS, "Devil Portrait House", 4);
        portraits.setAgeLimits(12, Integer.MAX_VALUE);
        park.registerAttraction(portraits);
        Ride bumperCars = new Ride(CHARIOT, "Chariot Bumper Cars", 4);
        bumperCars.setAgeLimits(8, Integer.MAX_VALUE);
        park.registerAttraction(bumperCars);
        park.registerAttraction(new Ride(MOON, "Moon Night Voyage", 4));
        park.registerAttraction(new Show("17-S01", "Star Fountain Show", 24));
    }

    /**
     * Accepts desk commands until the user returns to the main menu.
     *
     * @throws InterruptedException if the calling thread is interrupted while waiting for a worker
     */
    void run() throws InterruptedException {
        System.out.println("Arcana After Dark | The Fool's Reception");
        System.out.println("Choose a menu number. Type help to see the command shortcuts.");
        while (true) {
            menu.showDeskOptions();
            String option = ask("Park desk > ");
            if (option == null || "0".equals(option) || "exit".equalsIgnoreCase(option)) {
                break;
            }
            if (option.isEmpty()) {
                continue;
            }
            try {
                boolean guided = option.length() == 1 && option.charAt(0) >= '1'
                        && option.charAt(0) <= '5';
                String command = menu.selectAction(option, park);
                if (command != null) {
                    dispatch(command, guided);
                }
            } catch (InvalidAgeException | IllegalArgumentException
                    | IllegalStateException exception) {
                System.out.println("Try again | " + exception.getMessage());
            }
        }
        System.out.println("Returning to the main menu.");
    }

    /**
     * Routes one command to the appropriate reception or operating action.
     *
     * @param command complete command entered at the desk
     * @param guided whether the numbered menu supplied the command
     * @throws InvalidAgeException if a supplied age is negative
     * @throws InterruptedException if the calling thread is interrupted while waiting for a worker
     */
    private void dispatch(String command, boolean guided)
            throws InvalidAgeException, InterruptedException {
        String[] words = command.split("\\s+");
        String action = words[0].toLowerCase(java.util.Locale.ROOT);
        switch (action) {
            case "help": showHelp(); break;
            case "map": showMap(); break;
            case "newvenue": registerVenue(command); break;
            case "visitor": registerVisitor(guided); break;
            case "staff": registerStaff(guided); break;
            case "list": listPeople(words); break;
            case "find": findPerson(words); break;
            case "edit": editPerson(words, guided); break;
            case "remove": removePerson(words); break;
            case "band": visitor(argument(words, 1, "band ID")).flipWristband(); break;
            case "party": confirmParty(words); break;
            case "queue": joinLine(attraction(argument(words, 1, "queue CODE ID...")),
                    guests(words, 2, "queue CODE ID...")); break;
            case "cabin": boardCabin(guests(words, 1, "cabin ID...")); break;
            case "line": attraction(argument(words, 1, "line CODE")).displayQueue(); break;
            case "leave": leaveLine(words); break;
            case "assign": assignOperator(words); break;
            case "release": attraction(argument(words, 1, "release CODE")).removeOperator(); break;
            case "inspect": inspectRide(words); break;
            case "cycle": operate(attraction(argument(words, 1, "cycle CODE"))); break;
            case "parallel": operateTogether(words); break;
            case "history": showHistory(words); break;
            case "sunset": lightThePark(); break;
            case "team": chooseTeam(words); break;
            case "portrait": poseForPortrait(words); break;
            case "stamp": stampAtExit(words); break;
            case "press": pressAtStation(words); break;
            case "book": showPassport(words); break;
            case "report": park.reportAttendance(); break;
            case "save": saves.save(park, backupPath(command)); break;
            case "load": restore(backupPath(command)); break;
            default: System.out.println("Unknown action. Enter help for the desk commands.");
        }
    }

    /**
     * Explains the input choices at the desk.
     */
    private void showHelp() {
        System.out.println("Reception | visitor, staff, list visitors/staff, find"
                + " visitor/staff ID");
        System.out.println("Records   | edit visitor/staff ID, remove visitor/staff ID");
        System.out.println("Guests    | band ID, party ID..., cabin ID...");
        System.out.println("Park map  | map, queue CODE ID..., line CODE, leave CODE ID");
        System.out.println("New venue | newvenue ride/show CODE SEATS MIN MAX NAME");
        System.out.println("For no age limits enter MIN 0 and MAX " + Integer.MAX_VALUE + ".");
        System.out.println("Staff     | assign CODE STAFF-ID, release CODE, inspect CODE"
                + " start/pass/fail");
        System.out.println("Operate   | cycle CODE, parallel CODE CODE, history CODE"
                + " service/age/name, report");
        System.out.println("After dark| sunset, team ID black/white, portrait ID, stamp CODE ID");
        System.out.println("Passport  | press lovers ID ID, press wheel ID, book ID");
        System.out.println("Files     | save [path], load [path], help, exit");
        System.out.println("Use the word party in a queue or cabin command to select every"
                + " confirmed companion.");
        System.out.println("The map shows the age limits for individual attractions.");
    }

    /**
     * Builds the selected attraction and registers it under its map code.
     *
     * @param command the command with the attraction name after the fixed fields
     * @throws IllegalArgumentException if the attraction type or details are invalid
     */
    private void registerVenue(String command) {
        String[] fields = command.split("\\s+", 7);
        if (fields.length != 7) {
            throw new IllegalArgumentException("Use newvenue ride/show CODE SEATS MIN MAX NAME.");
        }
        String type = fields[1];
        String code = fields[2].toUpperCase(java.util.Locale.ROOT);
        int seats = number(fields[3]);
        String name = fields[6];
        Attraction attraction;
        if ("ride".equalsIgnoreCase(type)) {
            attraction = new Ride(code, name, seats);
        } else if ("show".equalsIgnoreCase(type)) {
            attraction = new Show(code, name, seats);
        } else {
            throw new IllegalArgumentException("Choose Ride or Show.");
        }
        attraction.setAgeLimits(number(fields[4]), number(fields[5]));
        park.registerAttraction(attraction);
    }

    /**
     * Lists the venues actually open for simulation and the current programme.
     */
    private void showMap() {
        System.out.println(park.isAfterSunset()
                ? "Programme | After dark" : "Programme | Daylight");
        System.out.println("Reception party | " + park.getParty());
        for (Attraction attraction : park.getAttractions()) {
            String status = "";
            if (MOON.equals(attraction.getAttractionId()) && !park.isAfterSunset()) {
                status = " | opens at sunset";
            } else if (attraction instanceof Ride && !((Ride) attraction).isOpen()) {
                status = " | closed for inspection";
            }
            System.out.println(attraction + ageNotice(attraction) + status);
        }
    }

    /**
     * Reads a real reception entry and lets the park issue its wristband.
     *
     * @param guided whether the numbered menu supplied the command
     * @throws InvalidAgeException if a supplied age is negative
     */
    private void registerVisitor(boolean guided) throws InvalidAgeException {
        String name = menu.requiredText("Visitor name");
        if (name == null) {
            return;
        }
        Integer age = menu.readNumber("Age", 0, MAX_AGE, null);
        if (age == null) {
            return;
        }
        String colour = guided ? menu.wristbandColour()
                : menu.requiredText("Wristband (orange/purple)");
        if (colour == null) {
            return;
        }
        if (!"orange".equalsIgnoreCase(colour) && !"purple".equalsIgnoreCase(colour)) {
            throw new IllegalArgumentException("Enter orange or purple for the wristband.");
        }
        park.registerVisitor(name, age, "orange".equalsIgnoreCase(colour));
    }

    /**
     * Reads a new member of staff from the desk instead of using a sample record.
     *
     * @param guided whether the numbered menu supplied the command
     * @throws InvalidAgeException if a supplied age is negative
     */
    private void registerStaff(boolean guided) throws InvalidAgeException {
        Integer staffNumber = menu.readNumber("Staff number", 1, Integer.MAX_VALUE, null);
        if (staffNumber == null) {
            return;
        }
        String name = menu.requiredText("Staff name");
        if (name == null) {
            return;
        }
        Integer age = menu.readNumber("Age", 0, MAX_AGE, null);
        if (age == null) {
            return;
        }
        String role = guided ? menu.badgeRole(null) : menu.requiredText("Badge role");
        if (role != null) {
            park.registerStaff(staffNumber, name, age, role);
        }
    }

    /**
     * Shows who is in the park or on the staff register.
     *
     * @param words command split into tokens
     */
    private void listPeople(String[] words) {
        String kind = argument(words, 1, "list visitors/staff");
        if ("visitors".equalsIgnoreCase(kind)) {
            park.displayVisitors();
        } else if ("staff".equalsIgnoreCase(kind)) {
            park.displayStaff();
        } else {
            throw new IllegalArgumentException("Use list visitors or list staff.");
        }
    }

    /**
     * Shows a registered visitor or staff member by number.
     *
     * @param words command split into tokens
     */
    private void findPerson(String[] words) {
        String kind = argument(words, 1, "find visitor/staff ID");
        int id = number(argument(words, 2, "find visitor/staff ID"));
        if ("visitor".equalsIgnoreCase(kind)) {
            park.findVisitor(id);
        } else if ("staff".equalsIgnoreCase(kind)) {
            park.findStaff(id);
        } else {
            throw new IllegalArgumentException("Use find visitor ID or find staff ID.");
        }
    }

    /**
     * Changes the entered details, keeping any fields left blank.
     *
     * @param words tokens containing the record type and number
     * @param guided whether the numbered menu supplied the command
     * @throws InvalidAgeException if a supplied age is negative
     */
    private void editPerson(String[] words, boolean guided) throws InvalidAgeException {
        String kind = argument(words, 1, "edit visitor/staff ID");
        boolean editVisitor = "visitor".equalsIgnoreCase(kind);
        if (!editVisitor && !"staff".equalsIgnoreCase(kind)) {
            throw new IllegalArgumentException("Use edit visitor ID or edit staff ID.");
        }
        String label = editVisitor ? "Wristband number" : "Staff number";
        Integer id = ParkMenu.parseWholeNumber(argument(words, 2, "edit visitor/staff ID"));
        if (id == null || id <= 0) {
            System.out.println(label + " must be a positive whole number.");
            id = menu.readNumber(label, 1, Integer.MAX_VALUE, null);
        }
        if (id == null) {
            return;
        }
        if (editVisitor) {
            editVisitorDetails(visitor(id.toString()));
        } else {
            Staff member = park.findStaff(id);
            if (member != null) {
                editStaffDetails(member, guided);
            }
        }
    }

    /**
     * Reads a visitor's new details before applying them together.
     *
     * @param guest the active visitor
     * @throws InvalidAgeException if the visitor rejects the submitted age
     */
    private void editVisitorDetails(Visitor guest) throws InvalidAgeException {
        String name = askEdit("Visitor name", guest.getName());
        if (name == null) {
            return;
        }
        int currentAge = guest.getAge();
        Integer age = menu.readNumber("Age [" + currentAge + "]", 0, MAX_AGE, currentAge);
        if (age != null) {
            guest.updateDetails(name, age);
            System.out.println("Updated " + guest);
        }
    }

    /**
     * Collects all edited fields before changing a staff record.
     *
     * @param member the staff member to update
     * @param guided whether to show the numbered badge choices
     * @throws InvalidAgeException if the staff record rejects the submitted age
     */
    private void editStaffDetails(Staff member, boolean guided) throws InvalidAgeException {
        String name = askEdit("Staff name", member.getName());
        if (name == null) {
            return;
        }
        int currentAge = member.getAge();
        Integer age = menu.readNumber("Age [" + currentAge + "]", 0, MAX_AGE, currentAge);
        if (age == null) {
            return;
        }
        String role = guided ? menu.badgeRole(member.getRole())
                : askEdit("Badge role", member.getRole());
        if (role != null) {
            member.updateDetails(name, age, role);
            System.out.println("Updated " + member);
        }
    }

    /**
     * Shows the field's current value and keeps it when Enter is pressed.
     *
     * @param label label shown at the console prompt
     * @param current existing value kept on an empty answer
     * @return new text, the current text for an empty answer, or {@code null} at end of input
     */
    private String askEdit(String label, String current) {
        String value = ask(label + " [" + current + "]: ");
        return "".equals(value) ? current : value;
    }

    /**
     * Checks a visitor out or removes a staff member from the register.
     *
     * @param words command split into tokens
     */
    private void removePerson(String[] words) {
        String kind = argument(words, 1, "remove visitor/staff ID");
        int id = number(argument(words, 2, "remove visitor/staff ID"));
        if ("visitor".equalsIgnoreCase(kind)) {
            if (park.checkOutVisitor(id)) {
                atExit.remove(id);
            }
        } else if ("staff".equalsIgnoreCase(kind)) {
            park.removeStaff(id);
        } else {
            throw new IllegalArgumentException("Use remove visitor ID or remove staff ID.");
        }
    }

    /**
     * Confirms the party after resolving every wristband entered at the desk.
     *
     * @param words command split into tokens
     */
    private void confirmParty(String[] words) {
        park.setParty(guests(words, 1, "party ID..."));
        System.out.println("Confirmed reception party | " + park.getParty());
    }

    /**
     * Resolves a list of wristbands, or all members of the current party.
     *
     * @param words command split into tokens
     * @param start index of the first wristband token
     * @param usage usage text shown when an argument is missing
     * @return selected visitors in the order they were requested
     */
    private List<Visitor> guests(String[] words, int start, String usage) {
        String selection = argument(words, start, usage);
        List<Visitor> selected = new ArrayList<>();
        if ("party".equalsIgnoreCase(selection) && words.length == start + 1) {
            for (int id : park.getParty()) {
                selected.add(visitor(String.valueOf(id)));
            }
            if (selected.isEmpty()) {
                throw new IllegalArgumentException("Confirm a party at reception first.");
            }
            return selected;
        }
        for (int i = start; i < words.length; i++) {
            Visitor guest = visitor(words[i]);
            if (selected.contains(guest)) {
                throw new IllegalArgumentException("Wristband " + guest.getVisitorId()
                        + " appears twice in this selection.");
            }
            selected.add(guest);
        }
        return selected;
    }

    /**
     * Checks the whole selection before admitting anyone to a waiting line.
     *
     * @param attraction attraction the selected guests want to enter
     * @param selected visitors selected for the operation
     */
    private void joinLine(Attraction attraction, List<Visitor> selected) {
        checkMoonSchedule(attraction);
        for (Visitor guest : selected) {
            checkAdmissionAge(attraction, guest);
        }
        for (Attraction venue : park.getAttractions()) {
            List<Visitor> waiting = venue.getWaitingVisitors();
            for (Visitor guest : selected) {
                if (waiting.contains(guest)) {
                    throw new IllegalStateException("Wristband " + guest.getVisitorId()
                            + " is already waiting at " + venue.getAttractionId() + ".");
                }
            }
        }
        for (Visitor guest : selected) {
            atExit.remove(guest.getVisitorId());
            attraction.addVisitorToQueue(guest);
        }
        attraction.displayQueue();
    }

    /**
     * Lets a visitor leave the line and shows who is still waiting.
     *
     * @param words command split into tokens
     */
    private void leaveLine(String[] words) {
        Attraction venue = attraction(argument(words, 1, "leave CODE ID"));
        Visitor guest = visitor(argument(words, 2, "leave CODE ID"));
        if (venue.removeWaitingVisitor(guest)) {
            venue.displayQueue();
        } else {
            System.out.println("Wristband " + guest.getVisitorId() + " is not waiting at "
                    + venue.getAttractionId() + ".");
        }
    }

    /**
     * Operates one chosen Ferris wheel cabin without moving a party ahead of the line.
     *
     * @param selected visitors selected for the operation
     */
    private void boardCabin(List<Visitor> selected) {
        Ride wheel = (Ride) attraction(WHEEL);
        if (selected.size() > wheel.getCapacityPerCycle()) {
            throw new IllegalArgumentException("A cabin holds up to " + wheel.getCapacityPerCycle()
                    + ". Use a separate cabin command for each group.");
        }
        if (wheel.getOperator() == null || !wheel.isOpen()
                || !wheel.getWaitingVisitors().isEmpty()) {
            throw new IllegalStateException(
                    "A private cabin needs an open wheel with an operator and a clear line.");
        }
        joinLine(wheel, selected);
        operate(wheel);
        System.out.println("Cabin checked in with " + selected.size() + " rider(s).");
    }

    /**
     * Gives an attraction to a member of staff found in the register.
     *
     * @param words command split into tokens
     */
    private void assignOperator(String[] words) {
        Attraction venue = attraction(argument(words, 1, "assign CODE STAFF-ID"));
        Staff operator = park.findStaff(number(argument(words, 2, "assign CODE STAFF-ID")));
        if (operator != null) {
            park.assignOperator(venue, operator);
        }
    }

    /**
     * Changes a ride's inspection state through the existing inspection contract.
     *
     * @param words command split into tokens
     */
    private void inspectRide(String[] words) {
        Attraction venue = attraction(argument(words, 1, "inspect CODE start/pass/fail"));
        String result = argument(words, 2, "inspect CODE start/pass/fail");
        if (!(venue instanceof Inspectable)) {
            throw new IllegalArgumentException(venue.getName()
                    + " does not take ride inspections.");
        }
        Inspectable inspectable = (Inspectable) venue;
        if ("start".equalsIgnoreCase(result)) {
            inspectable.beginInspection();
        } else if ("pass".equalsIgnoreCase(result) || "fail".equalsIgnoreCase(result)) {
            inspectable.finishInspection("pass".equalsIgnoreCase(result));
        } else {
            throw new IllegalArgumentException("Choose start, pass or fail.");
        }
    }

    /**
     * Runs one chosen attraction and opens its exit after the cycle.
     *
     * @param attraction attraction to run for one cycle
     */
    private void operate(Attraction attraction) {
        prepareCycle(attraction);
        int oldVisits = attraction.getVisitHistory().size();
        if (attraction.runCycle()) {
            openExit(attraction, oldVisits);
        }
    }

    /**
     * Starts two chosen venues and waits for both before opening their exits.
     *
     * @param words command split into tokens
     * @throws InterruptedException if the calling thread is interrupted while waiting for a worker
     */
    private void operateTogether(String[] words) throws InterruptedException {
        Attraction first = attraction(argument(words, 1, "parallel CODE CODE"));
        Attraction second = attraction(argument(words, 2, "parallel CODE CODE"));
        if (first == second) {
            throw new IllegalArgumentException("Choose two different attraction codes.");
        }
        Staff operator = first.getOperator();
        if (operator != null && operator.equals(second.getOperator())) {
            throw new IllegalStateException(
                    "Assign a different operator before running both attractions.");
        }
        prepareCycle(first);
        prepareCycle(second);
        int firstVisits = first.getVisitHistory().size();
        int secondVisits = second.getVisitHistory().size();
        AttendanceCounter attendance = new AttendanceCounter(park.reportAttendance());
        AttractionCycleTask firstTask = new AttractionCycleTask(first, attendance);
        AttractionCycleTask secondTask = new AttractionCycleTask(second, attendance);
        Thread firstWorker = new Thread(firstTask, "live-worker-1");
        Thread secondWorker = new Thread(secondTask, "live-worker-2");
        firstWorker.start();
        secondWorker.start();
        firstWorker.join();
        secondWorker.join();
        if (firstTask.getServed() >= 0) {
            openExit(first, firstVisits);
        }
        if (secondTask.getServed() >= 0) {
            openExit(second, secondVisits);
        }
        System.out.println("Park attendance after both cycles | " + attendance.getTotal());
    }

    /**
     * Checks programme and Chariot choices before changing a waiting line.
     *
     * @param attraction attraction about to run
     */
    private void prepareCycle(Attraction attraction) {
        checkMoonSchedule(attraction);
        String code = attraction.getAttractionId();
        boolean teamRound = CHARIOT.equals(code) && park.isAfterSunset();
        if (!teamRound && attraction.getMinimumAge() == 0
                && attraction.getMaximumAge() == Integer.MAX_VALUE) {
            return;
        }
        List<Visitor> waiting = attraction.getWaitingVisitors();
        int seats = Math.min(attraction.getCapacityPerCycle(), waiting.size());
        for (int i = 0; i < seats; i++) {
            Visitor guest = waiting.get(i);
            checkAdmissionAge(attraction, guest);
            int id = guest.getVisitorId();
            if (teamRound && park.getChariotTeam(id) == null) {
                throw new IllegalStateException("Choose a Chariot team for wristband " + id
                        + " before the special round.");
            }
        }
    }

    /**
     * Supplies the age restriction used by both the map and the selection menu.
     *
     * @param attraction the attraction whose rule will be shown
     * @return the age range to append, or an empty string for an unrestricted attraction
     */
    static String ageNotice(Attraction attraction) {
        int minimum = attraction.getMinimumAge();
        int maximum = attraction.getMaximumAge();
        if (maximum != Integer.MAX_VALUE) {
            return " | ages " + minimum + "-" + maximum;
        }
        return minimum == 0 ? "" : " | ages " + minimum + "+";
    }

    /**
     * Applies the same age rule at the queue entrance and at boarding.
     *
     * @param attraction the attraction the visitor wants to use
     * @param guest the visitor whose age is checked
     * @throws IllegalArgumentException if the age is outside the attraction's range
     */
    private void checkAdmissionAge(Attraction attraction, Visitor guest) {
        if (!attraction.allowsAge(guest.getAge())) {
            throw new IllegalArgumentException("Wristband " + guest.getVisitorId()
                    + " (age " + guest.getAge() + ") cannot enter " + attraction.getName()
                    + ageNotice(attraction) + ".");
        }
    }

    /**
     * Shows the current guests eligible for exit stamps or the portrait scene.
     *
     * @param attraction attraction that just completed a cycle
     * @param oldVisits number of visits before the cycle ran
     */
    private void openExit(Attraction attraction, int oldVisits) {
        String code = attraction.getAttractionId();
        List<Visitor> history = attraction.getVisitHistory();
        for (int i = oldVisits; i < history.size(); i++) {
            Visitor guest = history.get(i);
            int id = guest.getVisitorId();
            atExit.put(id, code);
            if (CHARIOT.equals(code) && park.isAfterSunset()) {
                System.out.println("Chariot | wristband " + id + " raced for "
                        + park.getChariotTeam(id));
            }
            if (PORTRAITS.equals(code) && guest.welcomesInteraction()) {
                System.out.println("Portrait invitation | wristband " + id
                        + " can step into the empty frame with portrait " + id + ".");
            }
        }
        if (history.size() > oldVisits) {
            System.out.println("Exit stamps available at " + code + ". Use stamp " + code + " ID.");
        }
    }

    /**
     * Shows a venue's recorded visits in the requested order.
     *
     * @param words command split into tokens
     */
    private void showHistory(String[] words) {
        Attraction venue = attraction(argument(words, 1, "history CODE service/age/name"));
        String order = argument(words, 2, "history CODE service/age/name");
        if ("name".equalsIgnoreCase(order)) {
            venue.displayVisitHistoryByNameAndId();
        } else if ("age".equalsIgnoreCase(order)) {
            venue.displayVisitHistoryByAge();
        } else if ("service".equalsIgnoreCase(order)) {
            venue.displayVisitHistory();
        } else {
            throw new IllegalArgumentException(
                    "Choose service, age or name for the history order.");
        }
    }

    /**
     * Opens the Moon quay and switches on the black and white Chariot programme.
     */
    private void lightThePark() {
        park.beginSunset();
        System.out.println("The wheel lights up. Chariot raises its black and white flags."
                + " Moon Night Voyage boards.");
    }

    /**
     * Keeps the Moon closed until the lighting cue.
     *
     * @param attraction attraction whose operating schedule is being checked
     */
    private void checkMoonSchedule(Attraction attraction) {
        if (MOON.equals(attraction.getAttractionId()) && !park.isAfterSunset()) {
            throw new IllegalStateException(
                    "Moon Night Voyage boards after the sunset lighting cue.");
        }
    }

    /**
     * Records one person's team choice for Chariot.
     *
     * @param words command split into tokens
     */
    private void chooseTeam(String[] words) {
        Visitor guest = visitor(argument(words, 1, "team ID black/white"));
        String choice = argument(words, 2,
                "team ID black/white").toLowerCase(java.util.Locale.ROOT);
        park.chooseChariotTeam(guest, choice);
        System.out.println("Wristband " + guest.getVisitorId() + " chose the " + choice + " team.");
    }

    /**
     * Accepts an orange wristband visitor's invitation after the portrait walkthrough.
     *
     * @param words command split into tokens
     */
    private void poseForPortrait(String[] words) {
        Visitor guest = visitor(argument(words, 1, "portrait ID"));
        checkExit(PORTRAITS, guest);
        if (guest.welcomesInteraction()) {
            System.out.println("Wristband " + guest.getVisitorId()
                    + " steps into the empty portrait frame.");
        } else {
            System.out.println("The portrait lets wristband " + guest.getVisitorId()
                    + " pass in peace.");
        }
    }

    /**
     * Stamps a page while the selected visitor is still at that attraction's exit.
     *
     * @param words command split into tokens
     */
    private void stampAtExit(String[] words) {
        String code = attraction(argument(words, 1, "stamp CODE ID")).getAttractionId();
        Visitor guest = visitor(argument(words, 2, "stamp CODE ID"));
        checkExit(code, guest);
        pressStamp(guest, code);
    }

    /**
     * Handles the separate Lovers and brass handwheel stamp stations.
     *
     * @param words command split into tokens
     */
    private void pressAtStation(String[] words) {
        String station = argument(words, 1, "press lovers/wheel ID [ID]");
        List<Visitor> holders = guests(words, 2, "press lovers/wheel ID [ID]");
        if ("lovers".equalsIgnoreCase(station) && holders.size() <= 2) {
            System.out.println(holders.size() == 1
                    ? "One handle locks so the guest can press the second."
                    : "The two companions pull their handles together.");
            for (Visitor guest : holders) {
                atExit.remove(guest.getVisitorId());
                pressStamp(guest, "VI-Lovers");
            }
        } else if ("wheel".equalsIgnoreCase(station) && holders.size() == 1) {
            System.out.println("The brass handwheel turns one notch.");
            atExit.remove(holders.get(0).getVisitorId());
            pressStamp(holders.get(0), "X-Handwheel");
        } else {
            throw new IllegalArgumentException("Choose up to two for lovers, or one for wheel.");
        }
    }

    /**
     * Reveals a stamp after its page is pressed for the first time.
     *
     * @param guest visitor receiving the stamp
     * @param page identifier of the passport page
     */
    private void pressStamp(Visitor guest, String page) {
        boolean stamped = guest.collectStamp(page);
        System.out.println("Passport " + guest.getVisitorId() + " | " + page
                + (stamped ? " pressed. " + stampImage(page) : " already stamped."));
    }

    /**
     * Describes the picture hidden in the stamp die.
     *
     * @param page identifier of the passport page
     * @return message describing the image for this passport page
     */
    private String stampImage(String page) {
        switch (page) {
            case "VI-Lovers": return "Two joined hands appear.";
            case "X-Handwheel":
            case WHEEL: return "A little brass wheel appears.";
            case "13-R01": return "A white rose appears.";
            case MOON: return "Twin towers and a silver moon appear.";
            default: return "The venue's tarot seal appears.";
        }
    }

    /**
     * Checks that this visitor finished the relevant ride and is still at its exit.
     *
     * @param code map code of the attraction
     * @param visitor visitor identified by their wristband
     */
    private void checkExit(String code, Visitor visitor) {
        if (!code.equals(atExit.get(visitor.getVisitorId()))) {
            throw new IllegalStateException("Wristband " + visitor.getVisitorId()
                    + " has no current exit at " + code + ".");
        }
    }

    /**
     * Shows the visitor's collected pages, leaving unstamped pages a surprise.
     *
     * @param words command split into tokens
     */
    private void showPassport(String[] words) {
        Visitor guest = registeredVisitor(argument(words, 1, "book ID"));
        System.out.println("Passport " + guest.getVisitorId() + " | stamped pages "
                + guest.getStamps());
    }

    /**
     * Switches to a loaded park only after the backup was read successfully.
     *
     * @param path file to restore the park from
     */
    private void restore(File path) {
        ThemePark loaded = saves.load(path);
        if (loaded != null) {
            park = loaded;
            atExit.clear();
            System.out.println("Reception restored | party " + park.getParty());
        }
    }

    /**
     * Gets an explicit backup path or the live desk's default location.
     *
     * @param command complete command entered at the desk
     * @return requested file, or the default backup when the path is omitted
     */
    private File backupPath(String command) {
        String[] parts = command.split("\\s+", 2);
        if (parts.length == 1) {
            return DEFAULT_SAVE;
        }
        String path = parts[1].trim();
        if (path.length() > 1 && path.startsWith("\"") && path.endsWith("\"")) {
            path = path.substring(1, path.length() - 1);
        }
        return new File(path);
    }

    /**
     * Finds an attraction using its printed code.
     *
     * @param code map code of the attraction
     * @return registered attraction matching the supplied map code
     */
    private Attraction attraction(String code) {
        Attraction attraction = park.findAttraction(code.toUpperCase(java.util.Locale.ROOT));
        if (attraction == null) {
            throw new IllegalArgumentException("Use map to check the attraction code.");
        }
        return attraction;
    }

    /**
     * Finds a visitor who can still take part in park activities.
     *
     * @param id text of the wristband number to look up
     * @return registered visitor who is still in the park
     */
    private Visitor visitor(String id) {
        Visitor visitor = registeredVisitor(id);
        if (visitor.hasLeftPark()) {
            throw new IllegalStateException("Wristband " + id + " has already left the park.");
        }
        return visitor;
    }

    /**
     * Looks up a wristband, including visitors who have already checked out.
     *
     * @param id wristband number to look up
     * @return visitor record matching the supplied wristband number
     */
    private Visitor registeredVisitor(String id) {
        Visitor visitor = park.findVisitor(number(id));
        if (visitor == null) {
            throw new IllegalArgumentException(
                    "Register this visitor before using their wristband.");
        }
        return visitor;
    }

    /**
     * Reads the next line, returning null when the input has ended.
     *
     * @param prompt prompt shown to the operator
     * @return trimmed input line, or {@code null} at end of input
     */
    private String ask(String prompt) {
        System.out.print(prompt);
        return input.hasNextLine() ? input.nextLine().trim() : null;
    }

    /**
     * Checks that the command includes the given argument.
     *
     * @param words command split into tokens
     * @param index position of the required token
     * @param usage usage text shown when an argument is missing
     * @return token at the requested position
     */
    private String argument(String[] words, int index, String usage) {
        if (index >= words.length) {
            throw new IllegalArgumentException("Use " + usage + ".");
        }
        return words[index];
    }

    /**
     * Parses a whole number and reports mistyped input at the desk.
     *
     * @param text text expected to contain an integer
     * @return integer parsed from the text
     */
    private int number(String text) {
        Integer value = ParkMenu.parseWholeNumber(text);
        if (value == null) {
            throw new IllegalArgumentException("Enter a whole number for " + text + ".");
        }
        return value;
    }
}
