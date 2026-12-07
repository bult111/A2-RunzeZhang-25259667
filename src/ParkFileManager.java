import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves a whole {@link Park} to one text file and loads it back again.
 *
 * <p>One record per line, fields separated by {@code |}:</p>
 * <pre>
 * STAFF  |id|name|age|jobTitle
 * VISITOR|id|name|age|ticketType
 * ATTR   |type|id|name|maxPerCycle|operatorId|cycles|extra
 * WAITING|attractionId|visitorId
 * SERVED |attractionId|visitorId
 * </pre>
 *
 * <p>One file is used because a park is a single snapshot. {@code type} is {@code RIDE}
 * or {@code SHOW}, {@code operatorId} is {@code -} when nobody is assigned, and
 * {@code extra} is a ride's top speed or a show's duration. WAITING and SERVED lines are
 * written in queue order and service order, so both orders survive the round trip.</p>
 *
 * <p>Reading is deliberately forgiving: a missing or unreadable file is reported and the
 * program carries on, and a single bad line is reported and skipped instead of costing the
 * rest of the park's data. Reading happens in two passes - people first, so that the
 * attractions can refer to them - and every record is validated and fully parsed before
 * anything is added to the park. All readers and writers are opened with
 * try-with-resources, so the file is always closed.</p>
 */
public class ParkFileManager {

    /** Field counts each record type must have. */
    private static final int STAFF_FIELDS = 5;
    private static final int VISITOR_FIELDS = 5;
    private static final int ATTR_FIELDS = 8;
    private static final int REFERENCE_FIELDS = 3;

    private final String filePath;

    public ParkFileManager(String filePath) {
        this.filePath = filePath;
    }

    // ------------------------------------------------------------------ saving

    /**
     * Writes the park's attractions, their operators, waiting lines and histories.
     *
     * @return {@code true} if the file was written completely
     */
    public boolean savePark(Park park) {
        // One record per person, even when that person appears in several queues.
        Map<String, Staff> staff = new HashMap<>();
        Map<String, Visitor> visitors = new HashMap<>();
        List<String> lines = new ArrayList<>();

        for (Attraction attraction : park.getAttractionList()) {
            if (attraction.getOperator() != null) {
                staff.put(attraction.getOperator().getId(), attraction.getOperator());
            }
            for (Visitor visitor : attraction.getWaitingLine()) {
                visitors.put(visitor.getVisitorId(), visitor);
            }
            for (Visitor visitor : attraction.getVisitHistory()) {
                visitors.put(visitor.getVisitorId(), visitor);
            }
        }
        for (Staff member : staff.values()) {
            lines.add("STAFF|" + member.getId() + "|" + member.getName() + "|"
                    + member.getAge() + "|" + member.getJobTitle());
        }
        for (Visitor visitor : visitors.values()) {
            lines.add("VISITOR|" + visitor.getVisitorId() + "|" + visitor.getName() + "|"
                    + visitor.getAge() + "|" + visitor.getTicketType());
        }
        for (Attraction attraction : park.getAttractionList()) {
            String extra = (attraction instanceof Ride)
                    ? String.valueOf(((Ride) attraction).getMaxSpeedKmh())
                    : String.valueOf(((Show) attraction).getDurationMinutes());
            String operatorId = (attraction.getOperator() == null)
                    ? "-" : attraction.getOperator().getId();
            lines.add("ATTR|" + attraction.getAttractionType().toUpperCase() + "|"
                    + attraction.getAttractionId() + "|" + attraction.getName() + "|"
                    + attraction.getMaxVisitorsPerCycle() + "|" + operatorId + "|"
                    + attraction.getCycleCount() + "|" + extra);
        }
        for (Attraction attraction : park.getAttractionList()) {
            for (Visitor visitor : attraction.getWaitingLine()) {
                lines.add("WAITING|" + attraction.getAttractionId() + "|" + visitor.getVisitorId());
            }
        }
        for (Attraction attraction : park.getAttractionList()) {
            for (Visitor visitor : attraction.getVisitHistory()) {
                lines.add("SERVED|" + attraction.getAttractionId() + "|" + visitor.getVisitorId());
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not save to '" + filePath + "': " + e.getMessage());
            return false;
        }
        System.out.println("[INFO] Park backup saved to '" + filePath + "' ("
                + lines.size() + " record(s)).");
        return true;
    }

    // --------------------------------------------------------------- restoring

    /**
     * Reads the file back into the given, normally empty, park.
     *
     * @return {@code true} if the file was read; {@code false} if it was missing or unreadable
     */
    public boolean loadPark(Park park) {
        List<String> lines = readLines();
        if (lines == null) {
            return false;
        }

        Map<String, Staff> staff = new HashMap<>();
        Map<String, Visitor> visitors = new HashMap<>();
        int skipped = 0;

        // Pass 1: the people, because the other records refer to them.
        for (String line : lines) {
            String[] fields = split(line);
            if (fields[0].equals("STAFF")) {
                if (fields.length != STAFF_FIELDS) {
                    skipped++;
                    System.out.println("[WARNING] A STAFF record needs " + STAFF_FIELDS
                            + " fields, skipped: " + line);
                    continue;
                }
                try {
                    Staff member = new Staff(fields[1], fields[2],
                            Integer.parseInt(fields[3]), fields[4]);
                    if (staff.containsKey(member.getId())) {
                        skipped++;
                        System.out.println("[WARNING] Duplicate staff ID " + member.getId()
                                + ", skipped: " + line);
                        continue;
                    }
                    staff.put(member.getId(), member);
                } catch (NumberFormatException e) {
                    skipped++;
                    System.out.println("[WARNING] The age is not a number, skipped: " + line);
                } catch (IllegalArgumentException e) {
                    skipped++;
                    System.out.println("[WARNING] " + e.getMessage() + ", skipped: " + line);
                }
            } else if (fields[0].equals("VISITOR")) {
                if (fields.length != VISITOR_FIELDS) {
                    skipped++;
                    System.out.println("[WARNING] A VISITOR record needs " + VISITOR_FIELDS
                            + " fields, skipped: " + line);
                    continue;
                }
                try {
                    Visitor visitor = new Visitor(fields[1], fields[2],
                            Integer.parseInt(fields[3]), fields[4]);
                    if (visitors.containsKey(visitor.getVisitorId())) {
                        skipped++;
                        System.out.println("[WARNING] Duplicate visitor ID "
                                + visitor.getVisitorId() + ", skipped: " + line);
                        continue;
                    }
                    visitors.put(visitor.getVisitorId(), visitor);
                } catch (NumberFormatException e) {
                    skipped++;
                    System.out.println("[WARNING] The age is not a number, skipped: " + line);
                } catch (IllegalArgumentException e) {
                    skipped++;
                    System.out.println("[WARNING] " + e.getMessage() + ", skipped: " + line);
                }
            }
        }

        // Pass 2: the attractions, their operators, the queues and the histories.
        for (String line : lines) {
            String[] fields = split(line);
            String type = fields[0];
            if (type.equals("ATTR")) {
                if (fields.length != ATTR_FIELDS) {
                    skipped++;
                    System.out.println("[WARNING] An ATTR record needs " + ATTR_FIELDS
                            + " fields, skipped: " + line);
                    continue;
                }
                // The operator field must be "-" or a staff ID, so an empty one is corruption.
                // This is checked before anything is created or registered.
                String operatorId = fields[5];
                if (operatorId.isEmpty()) {
                    skipped++;
                    System.out.println("[WARNING] An ATTR record has an empty operator field "
                            + "(use '-' for no operator), skipped: " + line);
                    continue;
                }
                // Everything is converted and checked before the park is touched.
                int maxPerCycle;
                int cycleCount;
                int extra;
                try {
                    maxPerCycle = Integer.parseInt(fields[4]);
                    cycleCount = Integer.parseInt(fields[6]);
                    extra = Integer.parseInt(fields[7]);
                } catch (NumberFormatException e) {
                    skipped++;
                    System.out.println("[WARNING] An ATTR value is not a number, skipped: " + line);
                    continue;
                }
                Attraction attraction;
                try {
                    if (fields[1].equals("RIDE")) {
                        attraction = new Ride(fields[2], fields[3], maxPerCycle, extra);
                    } else if (fields[1].equals("SHOW")) {
                        attraction = new Show(fields[2], fields[3], maxPerCycle, extra);
                    } else {
                        skipped++;
                        System.out.println("[WARNING] Unknown attraction type '" + fields[1]
                                + "', skipped: " + line);
                        continue;
                    }
                    attraction.setCycleCount(cycleCount);
                } catch (IllegalArgumentException e) {
                    skipped++;
                    System.out.println("[WARNING] " + e.getMessage() + ", skipped: " + line);
                    continue;
                }
                // Only now, with a complete and valid object, does the park change.
                if (!park.registerAttraction(attraction)) {
                    skipped++;
                    continue;
                }
                if (!operatorId.equals("-")) {
                    Staff operator = staff.get(operatorId);
                    if (operator == null) {
                        System.out.println("[WARNING] Attraction " + fields[2]
                                + " refers to unknown operator " + operatorId
                                + "; it was restored without one.");
                    } else {
                        attraction.assignOperator(operator);
                    }
                }
            } else if (type.equals("WAITING") || type.equals("SERVED")) {
                if (fields.length != REFERENCE_FIELDS) {
                    skipped++;
                    System.out.println("[WARNING] A " + type + " record needs "
                            + REFERENCE_FIELDS + " fields, skipped: " + line);
                    continue;
                }
                Attraction attraction = park.getAttraction(fields[1]);
                Visitor visitor = visitors.get(fields[2]);
                if (attraction == null) {
                    skipped++;
                    System.out.println("[WARNING] Unknown attraction '" + fields[1]
                            + "', skipped: " + line);
                } else if (visitor == null) {
                    skipped++;
                    System.out.println("[WARNING] Unknown visitor '" + fields[2]
                            + "', skipped: " + line);
                } else if (type.equals("WAITING")) {
                    attraction.joinWaitingLine(visitor);
                } else {
                    attraction.recordServedVisitor(visitor);
                }
            } else if (!type.equals("STAFF") && !type.equals("VISITOR")) {
                skipped++;
                System.out.println("[WARNING] Unknown record type, skipped: " + line);
            }
        }

        System.out.println("[INFO] Park restored from '" + filePath + "': "
                + park.getAttractionCount() + " attraction(s), " + staff.size() + " staff, "
                + visitors.size() + " visitor(s), " + skipped + " record(s) skipped.");
        return true;
    }

    // ----------------------------------------------------------------- helpers

    /**
     * Reads the backup file into a list of records, dropping blank lines and comments.
     *
     * @return the records, or {@code null} if the file is missing or cannot be read
     */
    private List<String> readLines() {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[ERROR] Backup file '" + filePath
                    + "' does not exist, so there is nothing to restore. The program carries on.");
            return null;
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    lines.add(trimmed);
                }
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not read '" + filePath + "': " + e.getMessage());
            return null;
        }
        return lines;
    }

    /**
     * Splits one record into trimmed fields. The limit of -1 keeps empty fields, because
     * an empty field is still a field and the count check must see it.
     */
    private static String[] split(String line) {
        String[] fields = line.split("\\|", -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }
}
