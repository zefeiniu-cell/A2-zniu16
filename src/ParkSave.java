import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes and rebuilds an Arcana After Dark park from a UTF-8 text backup.
 * Staff and visitor rows come first. Each attraction row is followed by its
 * waiting and served rows, which identify the attraction and wristband number.
 *
 * @author Zefei Niu
 */
public final class ParkSave {

    /** Creates a reader and writer for park backups. */
    public ParkSave() {
    }

    /**
     * Writes the park to a temporary file and replaces the backup after writing succeeds.
     *
     * @param park park whose records are being used
     * @param file destination for the backup
     * @return true if the backup was saved
     */
    public boolean save(ThemePark park, File file) {
        File temporary = null;
        try {
            File destination = file.getAbsoluteFile();
            File folder = destination.getParentFile();
            if (folder == null || !folder.isDirectory()) {
                throw new IOException("The destination folder does not exist.");
            }
            if (destination.exists() && !destination.isFile()) {
                throw new IOException("The destination is not a file.");
            }
            temporary = File.createTempFile("arcana-", ".tmp", folder);
            BufferedWriter writer = openWriter(temporary);
            try {
                writePark(writer, park);
            } finally {
                writer.close();
            }
            replaceBackup(temporary, destination);
            System.out.println("Saved park to " + destination);
            return true;
        } catch (IOException exception) {
            System.out.println("Could not save " + file.getName() + " | " + exception.getMessage());
            return false;
        } finally {
            if (temporary != null && temporary.exists() && !temporary.delete()) {
                temporary.deleteOnExit();
            }
        }
    }

    /**
     * Keeps the previous backup available until the completed file is in place.
     *
     * @param temporary file containing the completed new backup
     * @param destination normal backup file path
     * @throws IOException if the file operation fails
     */
    private void replaceBackup(File temporary, File destination) throws IOException {
        File previous = null;
        if (destination.exists()) {
            previous = File.createTempFile("arcana-previous-", ".txt", destination.getParentFile());
            if (!previous.delete() || !destination.renameTo(previous)) {
                previous.deleteOnExit();
                throw new IOException("Could not set aside the previous backup.");
            }
        }
        if (!temporary.renameTo(destination)) {
            if (previous != null && !previous.renameTo(destination)) {
                throw new IOException("Could not restore the previous backup. It is at " + previous
                        + ".");
            }
            throw new IOException("Could not put the completed backup in place.");
        }
        if (previous != null && !previous.delete()) {
            previous.deleteOnExit();
        }
    }

    /**
     * Opens a UTF-8 text file for reading one record at a time.
     *
     * @param file backup file to open
     * @return reader that decodes the file as UTF-8
     * @throws IOException if the file operation fails
     */
    static BufferedReader openReader(File file) throws IOException {
        return new BufferedReader(new FileReader(file, StandardCharsets.UTF_8));
    }

    /**
     * Opens a UTF-8 text file for writing records.
     *
     * @param file backup file to open
     * @return writer that encodes the file as UTF-8
     * @throws IOException if the file operation fails
     */
    static BufferedWriter openWriter(File file) throws IOException {
        return new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8));
    }

    /**
     * Loads a fresh park and reports bad rows without interrupting the rest of the file.
     *
     * @param file backup to read
     * @return the restored park, or null when the file could not be read
     */
    public ThemePark load(File file) {
        if (!file.exists()) {
            System.out.println("Backup file not found: " + file.getName());
            return null;
        }
        if (!file.isFile()) {
            System.out.println("Could not read backup | The selected path is not a file.");
            return null;
        }
        ThemePark park = new ThemePark();
        int skipped = 0;
        try {
            BufferedReader reader = openReader(file);
            try {
                int lineNumber = 0;
                String line;
                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    if (!line.trim().isEmpty()) {
                        try {
                            readRecord(park, line, lineNumber);
                        } catch (MalformedRecordException exception) {
                            skipped++;
                            System.out.println("Skipped " + exception.getMessage());
                        }
                    }
                }
            } finally {
                reader.close();
            }
        } catch (IOException exception) {
            System.out.println("Could not read backup " + file + " | " + exception.getMessage());
            return null;
        }
        System.out.println("Loaded " + file.getAbsolutePath() + " | skipped records " + skipped);
        return park;
    }

    /**
     * Writes the people referenced by the park, then the counters and attractions.
     *
     * @param writer buffered writer for the backup
     * @param park park whose records are being used
     * @throws IOException if the file operation fails
     */
    private void writePark(BufferedWriter writer, ThemePark park) throws IOException {
        List<Attraction> attractions = park.getAttractions();
        Map<Integer, Staff> staff = new HashMap<>();
        Map<Integer, Visitor> visitors = new HashMap<>();
        for (Staff member : park.getStaffMembers()) {
            rememberStaff(staff, member);
        }
        for (Visitor visitor : park.getVisitors()) {
            rememberVisitor(visitors, visitor);
        }
        // Include anyone attached directly to an attraction through its own methods.
        for (Attraction attraction : attractions) {
            if (attraction.getOperator() != null) {
                rememberStaff(staff, attraction.getOperator());
            }
            for (Visitor visitor : attraction.getWaitingVisitors()) {
                rememberVisitor(visitors, visitor);
            }
            for (Visitor visitor : attraction.getVisitHistory()) {
                rememberVisitor(visitors, visitor);
            }
        }

        List<Integer> staffIds = new ArrayList<>(staff.keySet());
        Collections.sort(staffIds);
        for (int id : staffIds) {
            Staff member = staff.get(id);
            writeLine(writer, "STAFF|" + id + "|" + encode(member.getName())
                    + "|" + member.getAge() + "|" + encode(member.getRole()));
        }
        long nextId = park.getNextVisitorId();
        List<Integer> visitorIds = new ArrayList<>(visitors.keySet());
        Collections.sort(visitorIds);
        for (int id : visitorIds) {
            Visitor visitor = visitors.get(id);
            String checkout = visitor.hasLeftPark() ? "|true" : "";
            writeLine(writer, "VISITOR|" + id + "|" + encode(visitor.getName())
                    + "|" + visitor.getAge() + "|" + visitor.welcomesInteraction() + checkout);
            nextId = Math.max(nextId, (long) id + 1);
        }
        writeLine(writer, "NEXT|" + nextId);
        for (Attraction attraction : attractions) {
            writeAttraction(writer, attraction);
        }
        writeExperience(writer, park, visitors, visitorIds);
    }

    /**
     * Writes the reception party, programme and passport entries when present.
     *
     * @param writer buffered writer for the backup
     * @param park park whose records are being used
     * @param visitors visitor records written to the backup
     * @param visitorIds wristband numbers included in this backup
     * @throws IOException if the file operation fails
     */
    private void writeExperience(BufferedWriter writer, ThemePark park,
            Map<Integer, Visitor> visitors, List<Integer> visitorIds) throws IOException {
        if (park.isAfterSunset()) {
            writeLine(writer, "SUNSET|true");
        }
        List<Integer> party = park.getParty();
        if (!party.isEmpty()) {
            StringBuilder row = new StringBuilder("PARTY");
            for (int id : party) {
                row.append('|').append(id);
            }
            writeLine(writer, row.toString());
        }
        for (int id : visitorIds) {
            String team = park.getChariotTeam(id);
            if (team != null) {
                writeLine(writer, "TEAM|" + id + "|" + team);
            }
            for (String page : visitors.get(id).getStamps()) {
                writeLine(writer, "STAMP|" + id + "|" + encode(page));
            }
        }
    }

    /**
     * Keeps one record per staff number and rejects any conflicting details.
     *
     * @param staff saved staff records indexed by staff number
     * @param member staff member whose record is needed
     * @throws IOException if the same staff number refers to conflicting records
     */
    private void rememberStaff(Map<Integer, Staff> staff, Staff member) throws IOException {
        int id = member.getStaffId();
        Staff known = staff.get(id);
        if (known != null && (!known.getName().equals(member.getName())
                || known.getAge() != member.getAge()
                    || !known.getRole().equals(member.getRole()))) {
            throw new IOException("Conflicting staff details for number " + id + ".");
        }
        staff.put(id, member);
    }

    /**
     * Keeps one record per wristband number and rejects any conflicting details.
     *
     * @param visitors saved visitor records indexed by wristband number
     * @param visitor visitor identified by their wristband
     * @throws IOException if the same wristband number refers to conflicting records
     */
    private void rememberVisitor(Map<Integer, Visitor> visitors, Visitor visitor)
            throws IOException {
        int id = visitor.getVisitorId();
        Visitor known = visitors.get(id);
        if (known != null && (!known.getName().equals(visitor.getName())
                || known.getAge() != visitor.getAge()
                || known.welcomesInteraction() != visitor.welcomesInteraction()
                || known.hasLeftPark() != visitor.hasLeftPark())) {
            throw new IOException("Conflicting visitor details for wristband " + id + ".");
        }
        if (known == null) {
            visitors.put(id, visitor);
        }
    }

    /**
     * Writes an attraction followed by its waiting line and visit history.
     *
     * @param writer buffered writer for the backup
     * @param attraction attraction to write to the backup
     * @throws IOException if the file operation fails
     */
    private void writeAttraction(BufferedWriter writer, Attraction attraction) throws IOException {
        String code = attraction.getAttractionId();
        Staff operator = attraction.getOperator();
        int operatorId = operator == null ? 0 : operator.getStaffId();
        String details = code + "|" + encode(attraction.getName()) + "|"
                + attraction.getCapacityPerCycle() + "|" + attraction.getCyclesRun() + "|"
                    + operatorId;
        String ages = "|" + attraction.getMinimumAge() + "|" + attraction.getMaximumAge();
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            writeLine(writer, "RIDE|" + details + "|" + ride.isInspectionInProgress()
                    + "|" + encode(ride.getLastInspectionResult()) + ages);
        } else if (attraction instanceof Show) {
            writeLine(writer, "SHOW|" + details + ages);
        } else {
            throw new IOException("Unknown attraction type for " + code + ".");
        }
        for (Visitor visitor : attraction.getWaitingVisitors()) {
            writeLine(writer, "QUEUE|" + code + "|" + visitor.getVisitorId());
        }
        for (Visitor visitor : attraction.getVisitHistory()) {
            writeLine(writer, "VISIT|" + code + "|" + visitor.getVisitorId());
        }
    }

    /**
     * Writes one complete record on its own line.
     *
     * @param writer buffered writer for the backup
     * @param line text of one backup row
     * @throws IOException if the file operation fails
     */
    private void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.newLine();
    }

    /**
     * Rebuilds the object described by a row and attaches its line number to any error.
     *
     * @param park park whose records are being used
     * @param line text of one backup row
     * @param lineNumber one-based row number in the backup
     * @throws MalformedRecordException if a backup row cannot be parsed or applied
     */
    private void readRecord(ThemePark park, String line, int lineNumber)
            throws MalformedRecordException {
        String[] fields = line.split("\\|", -1);
        try {
            switch (fields[0]) {
                case "STAFF":
                    requireFields(fields, 5);
                    int staffId = Integer.parseInt(fields[1]);
                    Staff member = park.registerStaff(staffId, decode(fields[2]),
                            Integer.parseInt(fields[3]), decode(fields[4]));
                    if (member == null) {
                        throw new IllegalArgumentException("Duplicate staff number " + staffId
                                + ".");
                    }
                    break;
                case "VISITOR":
                    readVisitor(park, fields);
                    break;
                case "NEXT":
                    requireFields(fields, 2);
                    park.restoreNextVisitorId(Long.parseLong(fields[1]));
                    break;
                case "RIDE":
                    readAttraction(park, fields, true);
                    break;
                case "SHOW":
                    readAttraction(park, fields, false);
                    break;
                case "QUEUE":
                case "VISIT":
                    readAttendance(park, fields);
                    break;
                case "SUNSET":
                    requireFields(fields, 2);
                    if (!readBoolean(fields[1])) {
                        throw new IllegalArgumentException("A sunset record must be true.");
                    }
                    park.beginSunset();
                    break;
                case "PARTY":
                    List<Visitor> party = new ArrayList<>();
                    for (int i = 1; i < fields.length; i++) {
                        party.add(registeredVisitor(park, fields[i]));
                    }
                    if (party.isEmpty()) {
                        throw new IllegalArgumentException("No wristbands found on the party row.");
                    }
                    park.setParty(party);
                    break;
                case "TEAM":
                    requireFields(fields, 3);
                    park.chooseChariotTeam(registeredVisitor(park, fields[1]), fields[2]);
                    break;
                case "STAMP":
                    requireFields(fields, 3);
                    String page = decode(fields[2]);
                    if (page.trim().isEmpty()) {
                        throw new IllegalArgumentException("Missing passport page.");
                    }
                    registeredVisitor(park, fields[1]).collectStamp(page);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown record type " + fields[0] + ".");
            }
        } catch (IllegalArgumentException | IllegalStateException | InvalidAgeException exception) {
            throw new MalformedRecordException(lineNumber, exception.getMessage());
        }
    }

    /**
     * Restores a wristband, including checkout when a backup records it.
     *
     * @param park park whose records are being used
     * @param fields columns split from the backup row
     * @throws InvalidAgeException if a supplied age is negative
     */
    private void readVisitor(ThemePark park, String[] fields) throws InvalidAgeException {
        boolean leftPark = false;
        if (fields.length == 6) {
            leftPark = readBoolean(fields[5]);
        } else {
            requireFields(fields, 5);
        }
        Visitor visitor = new Visitor(Integer.parseInt(fields[1]), decode(fields[2]),
                Integer.parseInt(fields[3]), readBoolean(fields[4]));
        if (leftPark) {
            visitor.leavePark();
        }
        park.restoreVisitor(visitor);
    }

    /**
     * Looks up the original wristband record for a saved experience.
     *
     * @param park park whose records are being used
     * @param id wristband number to look up
     * @return saved visitor with the requested wristband number
     */
    private Visitor registeredVisitor(ThemePark park, String id) {
        Visitor visitor = park.findVisitor(Integer.parseInt(id));
        if (visitor == null) {
            throw new IllegalArgumentException("Unknown wristband number " + id + ".");
        }
        return visitor;
    }

    /**
     * Checks the full attraction record before registering the rebuilt object.
     *
     * @param park park whose records are being used
     * @param fields columns split from the backup row
     * @param isRide whether the row represents a ride
     */
    private void readAttraction(ThemePark park, String[] fields, boolean isRide) {
        int oldFieldCount = isRide ? 8 : 6;
        boolean hasAges = fields.length == oldFieldCount + 2;
        if (fields.length != oldFieldCount && !hasAges) {
            throw new IllegalArgumentException("Expected " + oldFieldCount + " or "
                    + (oldFieldCount + 2) + " fields for " + fields[0] + ".");
        }
        String code = fields[1];
        String name = decode(fields[2]);
        int capacity = Integer.parseInt(fields[3]);
        int cycles = Integer.parseInt(fields[4]);
        int staffId = Integer.parseInt(fields[5]);
        Attraction attraction;
        if (isRide) {
            Ride ride = new Ride(code, name, capacity);
            ride.restoreInspection(readBoolean(fields[6]), decode(fields[7]));
            attraction = ride;
        } else {
            attraction = new Show(code, name, capacity);
        }
        if (hasAges) {
            int minimum = Integer.parseInt(fields[oldFieldCount]);
            int maximum = Integer.parseInt(fields[oldFieldCount + 1]);
            attraction.setAgeLimits(minimum, maximum);
        }
        attraction.restoreCyclesRun(cycles);
        if (staffId != 0) {
            Staff operator = park.findStaff(staffId);
            if (operator == null) {
                throw new IllegalArgumentException("Unknown operator number " + staffId + ".");
            }
            attraction.assignOperator(operator);
        }
        if (!park.registerAttraction(attraction)) {
            throw new IllegalArgumentException("Duplicate attraction code " + code + ".");
        }
    }

    /**
     * Resolves the attraction and visitor before adding a waiting or served record.
     *
     * @param park park whose records are being used
     * @param fields columns split from the backup row
     */
    private void readAttendance(ThemePark park, String[] fields) {
        requireFields(fields, 3);
        if (fields[2].isEmpty()) {
            throw new IllegalArgumentException("Missing wristband number.");
        }
        int visitorId = Integer.parseInt(fields[2]);
        Attraction attraction = park.findAttraction(fields[1]);
        if (attraction == null) {
            throw new IllegalArgumentException("Unknown attraction code " + fields[1] + ".");
        }
        Visitor visitor = park.findVisitor(visitorId);
        if (visitor == null) {
            throw new IllegalArgumentException("Unknown wristband number " + visitorId + ".");
        }
        if ("QUEUE".equals(fields[0])) {
            attraction.addVisitorToQueue(visitor);
        } else {
            attraction.recordVisit(visitor);
        }
    }

    /**
     * Checks the column count before any values are used.
     *
     * @param fields columns split from the backup row
     * @param expected required number of columns
     */
    private void requireFields(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " fields for "
                    + fields[0] + ", found " + fields.length + ".");
        }
    }

    /**
     * Reads a written boolean and rejects other values.
     *
     * @param field text containing a stored boolean
     * @return boolean value represented by the field
     */
    private boolean readBoolean(String field) {
        if ("true".equals(field)) {
            return true;
        }
        if ("false".equals(field)) {
            return false;
        }
        throw new IllegalArgumentException("Expected true or false, found " + field + ".");
    }

    /**
     * Escapes the separator, percent signs and line breaks in a text field.
     *
     * @param value text that may contain a separator or line break
     * @return text escaped for use in a backup column
     */
    private String encode(String value) {
        return value.replace("%", "%25").replace("|", "%7C")
                .replace("\r", "%0D").replace("\n", "%0A");
    }

    /**
     * Decodes a text field, restoring literal percent signs last.
     *
     * @param value stored text with backup escape sequences
     * @return original text restored from the escaped column
     */
    private String decode(String value) {
        return value.replace("%7C", "|").replace("%0D", "\r")
                .replace("%0A", "\n").replace("%25", "%");
    }
}
