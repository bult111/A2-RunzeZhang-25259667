import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Entry point of the theme park system and the scripted simulation that demonstrates all
 * eight parts of the brief.
 *
 * <p>There is no user interface, so the console output is the only window into the running
 * system: every method that changes state prints a clear {@code [INFO]} or
 * {@code [WARNING]} line.</p>
 *
 * <p>{@link #main(String[])} is segmented into eight commented sections and nothing else -
 * each section calls a small {@code demoPartX()} method, so the behaviour lives in the
 * model classes rather than in {@code main}.</p>
 */
public class AssignmentTwo {

    /** Where Part 7 saves the park. */
    private static final String BACKUP_FILE = "park_backup.txt";

    /**
     * Runs the whole demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.out.println("###########################################################");
        System.out.println("#  PROG2004 Assessment 2 - theme park management system");
        System.out.println("###########################################################");

        // ============ PART 1 - MODELLING THE PARK'S PEOPLE ============
        demoPartOne();

        // ====== PART 2 - MODELLING THE PARK'S ATTRACTIONS ============
        demoPartTwo();

        // ============ PART 3 - THE WAITING LINE (FIFO) ==============
        demoPartThree();

        // ============ PART 4 - THE VISIT HISTORY ===================
        demoPartFour();

        // ============ PART 5 - OPERATING AN ATTRACTION ==============
        demoPartFive();

        // ============ PART 6 - MANAGING THE PARK ===================
        demoPartSix();

        // ============ PART 7 - BACKING UP / RESTORING ==============
        demoPartSeven();

        // ============ PART 8 - RUNNING THE PARK CONCURRENTLY =======
        demoPartEight();

        System.out.println();
        System.out.println("###### END OF DEMONSTRATION - all eight parts completed ######");
    }

    // ------------------------------------------------------------------ Part 1

    /** Part 1: create staff and visitors, print them, and order visitors by age. */
    private static void demoPartOne() {
        header("PART 1 - MODELLING THE PARK'S PEOPLE");

        Staff john = new Staff("10001", "John", 30, "Ride Operator");
        Staff mia = new Staff("10002", "Mia", 27);                    // overloaded: default job title
        System.out.println("-- Staff (printing uses toString) --");
        System.out.println("   " + john);
        System.out.println("   " + mia);

        Visitor alice = new Visitor("20001", "Alice", 18, "Premium");
        Visitor bob = new Visitor("20002", "Bob", 25);                // overloaded: default ticket
        Visitor charlie = new Visitor("20003", "Charlie", 16);
        Visitor diana = new Visitor("20004", "Diana", 34, "Premium");

        List<Visitor> visitors = new ArrayList<>();
        visitors.add(diana);
        visitors.add(alice);
        visitors.add(bob);
        visitors.add(charlie);
        System.out.println("-- Visitors in the order they were created --");
        for (Visitor visitor : visitors) {
            System.out.println("   " + visitor);
        }

        System.out.println("-- Ordered by age (Visitor implements Comparable) --");
        Collections.sort(visitors);
        for (Visitor visitor : visitors) {
            System.out.println("   " + visitor);
        }

        System.out.println("-- Same person, two objects (equals/hashCode use the ID) --");
        Visitor aliceAgain = new Visitor("20001", "Alice", 18, "Premium");
        Visitor otherAlice = new Visitor("20006", "Alice", 25, "Standard");
        System.out.println("   alice.equals(aliceAgain) = " + alice.equals(aliceAgain)
                + ", same hash code = " + (alice.hashCode() == aliceAgain.hashCode()));
        System.out.println("   alice.equals(otherAlice, same name but ID 20006) = "
                + alice.equals(otherAlice));

        System.out.println("-- Invalid data is rejected, valid changes are logged --");
        try {
            new Visitor("20A01", "Broken", 20);
        } catch (IllegalArgumentException e) {
            System.out.println("   [WARNING] " + e.getMessage());
        }
        try {
            alice.setAge(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("   [WARNING] " + e.getMessage());
        }
        alice.setAge(19);
        System.out.println("   Alice is now " + alice.getAge() + ".");
    }

    // ------------------------------------------------------------------ Part 2

    /** Part 2: ride, show and toilet; operators; one staff method inspects a ride and a toilet. */
    private static void demoPartTwo() {
        header("PART 2 - MODELLING THE PARK'S ATTRACTIONS");

        Staff john = new Staff("10001", "John", 30, "Ride Operator");
        Staff mia = new Staff("10002", "Mia", 27, "Safety Inspector");
        Ride coaster = new Ride("R001", "Roller Coaster", 3, 90);
        Show show = new Show("S001", "Magic Show", 10, 25);
        Toilet toilet = new Toilet("30001", "Main Plaza");

        System.out.println("-- The three kinds of facility --");
        System.out.println("   " + coaster);
        System.out.println("   " + show);
        System.out.println("   " + toilet);

        System.out.println("-- Assigning, removing and reassigning an operator --");
        coaster.assignOperator(john);
        coaster.removeOperator();
        coaster.assignOperator(john);

        System.out.println("-- An interface, not inheritance: what can be inspected? --");
        System.out.println("   coaster: Attraction = " + (coaster instanceof Attraction)
                + ", Inspectable = " + (coaster instanceof Inspectable));
        System.out.println("   show   : Attraction = " + (show instanceof Attraction)
                + ", Inspectable = " + (show instanceof Inspectable));
        // A toilet is not checked against Attraction: it is a facility, not an attraction,
        // so it shares no type with one - yet the interface lets staff inspect both.
        System.out.println("   toilet : Inspectable = " + (toilet instanceof Inspectable));

        System.out.println("-- One staff method inspects a ride and then a toilet --");
        mia.performInspection(coaster, "Passed - brakes and restraints checked");
        mia.performInspection(toilet, "Passed - cleaned and restocked");
    }

    // ------------------------------------------------------------------ Part 3

    /** Part 3: add visitors to a line, display it, serve the next one, display it again. */
    private static void demoPartThree() {
        header("PART 3 - THE WAITING LINE (FIRST IN, FIRST OUT)");

        Ride wheel = new Ride("R002", "Ferris Wheel", 2, 40);
        Visitor alice = new Visitor("20001", "Alice", 18, "Premium");
        Visitor bob = new Visitor("20002", "Bob", 25);
        Visitor charlie = new Visitor("20003", "Charlie", 16);
        Visitor diana = new Visitor("20004", "Diana", 34, "Premium");

        System.out.println("-- An empty line --");
        wheel.displayWaitingLine();
        System.out.println("   size = " + wheel.getWaitingLineSize()
                + ", empty = " + wheel.isWaitingLineEmpty()
                + ", peek = " + wheel.peekNextVisitor());
        wheel.serveNextVisitor();          // nothing to serve: warns instead of crashing

        System.out.println("-- Four visitors join, in this order --");
        wheel.joinWaitingLine(alice);
        wheel.joinWaitingLine(bob);
        wheel.joinWaitingLine(charlie);
        wheel.joinWaitingLine(diana);
        wheel.displayWaitingLine();
        System.out.println("   peek = " + wheel.peekNextVisitor().getName() + " (front of the line)");

        System.out.println("-- The next visitor is removed and served --");
        wheel.serveNextVisitor();
        wheel.displayWaitingLine();
    }

    // ------------------------------------------------------------------ Part 4

    /** Part 4: record visits, check membership, report the count, display two orders. */
    private static void demoPartFour() {
        header("PART 4 - THE VISIT HISTORY");

        Ride ghostTrain = new Ride("R003", "Ghost Train", 2, 30);
        Visitor alice = new Visitor("20001", "Alice", 18, "Premium");
        Visitor bob = new Visitor("20002", "Bob", 25);
        Visitor charlie = new Visitor("20003", "Charlie", 16);
        Visitor olderAlice = new Visitor("20006", "Alice", 25, "Standard");   // same name, other person
        Visitor aliceAgain = new Visitor("20001", "Alice", 18, "Premium");    // the same person

        System.out.println("-- Recording visits (a List keeps repeat visits) --");
        ghostTrain.recordServedVisitor(bob);
        ghostTrain.recordServedVisitor(alice);
        ghostTrain.recordServedVisitor(aliceAgain);      // Alice comes back
        ghostTrain.recordServedVisitor(charlie);
        ghostTrain.recordServedVisitor(olderAlice);
        ghostTrain.displayVisitHistory();
        System.out.println("   size = " + ghostTrain.getVisitHistorySize());

        System.out.println("-- Does a visitor already appear? (matched by ID) --");
        System.out.println("   hasServed(a new Bob) = " + ghostTrain.hasServed(new Visitor("20002", "Bob", 25))
                + ", hasServed(Diana) = " + ghostTrain.hasServed(new Visitor("20004", "Diana", 34)));

        System.out.println("-- Order 1: by age, using Comparable --");
        ghostTrain.displayHistoryByAge();
        System.out.println("-- Order 2: by name then ticket, using a Comparator --");
        ghostTrain.displayHistoryByName();
        System.out.println("-- The real history still keeps its service order (sorts used copies) --");
        ghostTrain.displayVisitHistory();
    }

    // ------------------------------------------------------------------ Part 5

    /** Part 5: every refusal case, both success cases, and a show playing to an empty house. */
    private static void demoPartFive() {
        header("PART 5 - OPERATING AN ATTRACTION");

        Staff john = new Staff("10001", "John", 30, "Ride Operator");
        Staff mia = new Staff("10002", "Mia", 27, "Show Host");
        Ride coaster = new Ride("R001", "Roller Coaster", 3, 90);
        Show show = new Show("S001", "Magic Show", 10, 25);
        Visitor alice = new Visitor("20001", "Alice", 18, "Premium");
        Visitor bob = new Visitor("20002", "Bob", 25);
        Visitor charlie = new Visitor("20003", "Charlie", 16);
        Visitor diana = new Visitor("20004", "Diana", 34, "Premium");
        Visitor eve = new Visitor("20005", "Eve", 18);
        Visitor frank = new Visitor("20007", "Frank", 45);

        System.out.println("== Refusal 1: a ride with no operator ==");
        coaster.runCycle();
        coaster.assignOperator(john);

        System.out.println("== Refusal 2: a ride with nobody waiting ==");
        coaster.runCycle();

        System.out.println("== Cycle 1: five waiting, three seats ==");
        coaster.joinWaitingLine(alice);
        coaster.joinWaitingLine(bob);
        coaster.joinWaitingLine(charlie);
        coaster.joinWaitingLine(diana);
        coaster.joinWaitingLine(eve);
        coaster.displayWaitingLine();
        coaster.runCycle();
        coaster.displayWaitingLine();
        coaster.displayVisitHistory();

        System.out.println("== Cycle 2: the last two waiting visitors ride ==");
        coaster.runCycle();
        System.out.println("   waiting = " + coaster.getWaitingLineSize()
                + ", served = " + coaster.getVisitHistorySize()
                + ", cycles = " + coaster.getCycleCount());

        System.out.println("== Refusal 3: a ride closed for inspection ==");
        coaster.joinWaitingLine(frank);
        coaster.closeForInspection();
        coaster.runCycle();
        coaster.reopenAfterInspection();
        System.out.println("== After the inspection the queue is dispatched again ==");
        coaster.runCycle();

        System.out.println("== A show performs even with nobody waiting ==");
        show.assignOperator(mia);
        show.runCycle();
        System.out.println("   served = " + show.getVisitHistorySize()
                + ", cycles = " + show.getCycleCount() + " (the empty house still counts)");

        System.out.println("== Refusal 4: a show with no operator ==");
        show.removeOperator();
        show.runCycle();
        show.assignOperator(mia);

        System.out.println("== Three visitors watch the next performance ==");
        show.joinWaitingLine(bob);
        show.joinWaitingLine(charlie);
        show.joinWaitingLine(diana);
        show.runCycle();
        System.out.println("   served = " + show.getVisitHistorySize()
                + ", cycles = " + show.getCycleCount());
    }

    // ------------------------------------------------------------------ Part 6

    /** Part 6: register attractions, look one up by ID, report seats and distinct visitors. */
    private static void demoPartSix() {
        header("PART 6 - MANAGING THE PARK");

        Park park = new Park("Dream World");
        Staff john = new Staff("10001", "John", 30, "Ride Operator");
        Staff mia = new Staff("10002", "Mia", 27, "Show Host");
        Ride coaster = new Ride("R001", "Roller Coaster", 3, 90);
        Ride wheel = new Ride("R002", "Ferris Wheel", 2, 40);
        Show show = new Show("S001", "Magic Show", 10, 25);

        System.out.println("-- Registering attractions (HashMap: ID -> attraction) --");
        park.registerAttraction(coaster);
        park.registerAttraction(wheel);
        park.registerAttraction(show);
        System.out.println("-- A second attraction with an ID already in use is refused --");
        park.registerAttraction(new Ride("R001", "Copy of the Coaster", 3, 90));

        coaster.assignOperator(john);
        wheel.assignOperator(john);
        show.assignOperator(mia);

        // The same four visitors attend several attractions, which is the point of the
        // two different counts.
        Visitor alice = new Visitor("20001", "Alice", 18, "Premium");
        Visitor bob = new Visitor("20002", "Bob", 25);
        Visitor charlie = new Visitor("20003", "Charlie", 16);
        Visitor david = new Visitor("20004", "David", 34, "Premium");

        coaster.joinWaitingLine(alice);
        coaster.joinWaitingLine(bob);
        coaster.joinWaitingLine(charlie);
        wheel.joinWaitingLine(david);
        wheel.joinWaitingLine(alice);
        show.joinWaitingLine(bob);
        show.joinWaitingLine(david);
        show.joinWaitingLine(charlie);
        show.joinWaitingLine(alice);
        coaster.runCycle();
        wheel.runCycle();
        show.runCycle();

        System.out.println("-- Alice rides the coaster a second time --");
        coaster.joinWaitingLine(alice);
        coaster.runCycle();

        System.out.println("-- Looking attractions up directly by identifier --");
        park.lookup("R002");
        park.lookup("S001");
        park.lookup("X999");

        System.out.println("-- Every attraction, then the two park-wide totals --");
        park.displaySummary();
        System.out.println("   coaster seats = " + park.getSeatCount("R001")
                + ", wheel seats = " + park.getSeatCount("R002")
                + ", show seats = " + park.getSeatCount("S001"));
        System.out.println("   total seats = " + park.getTotalSeatsServed()
                + " but only " + park.getDistinctVisitorCount() + " different visitors");
    }

    // ------------------------------------------------------------------ Part 7

    /** Part 7: save the park, restore it into a fresh park, and survive bad files. */
    private static void demoPartSeven() {
        header("PART 7 - BACKING UP AND RESTORING THE PARK");

        Park original = new Park("Dream World");
        Staff john = new Staff("10001", "John", 30, "Ride Operator");
        Staff mia = new Staff("10002", "Mia", 27, "Safety Inspector");
        Visitor alice = new Visitor("20001", "Alice", 18, "Premium");
        Visitor bob = new Visitor("20002", "Bob", 25);
        Visitor charlie = new Visitor("20003", "Charlie", 16);
        Visitor david = new Visitor("20004", "David", 34, "Premium");

        Ride coaster = new Ride("R001", "Roller Coaster", 3, 90);
        Ride wheel = new Ride("R002", "Ferris Wheel", 2, 40);
        Show show = new Show("S001", "Magic Show", 10, 25);
        original.registerAttraction(coaster);
        original.registerAttraction(wheel);
        original.registerAttraction(show);
        coaster.assignOperator(john);
        wheel.assignOperator(john);
        show.assignOperator(mia);

        coaster.joinWaitingLine(alice);
        coaster.joinWaitingLine(bob);
        coaster.joinWaitingLine(charlie);
        wheel.joinWaitingLine(david);
        wheel.joinWaitingLine(alice);
        show.joinWaitingLine(bob);
        show.joinWaitingLine(david);
        show.joinWaitingLine(charlie);
        show.joinWaitingLine(alice);
        coaster.runCycle();
        wheel.runCycle();
        show.runCycle();

        // Alice rides the coaster again, so its history holds a repeat visit.
        coaster.joinWaitingLine(alice);
        coaster.joinWaitingLine(david);
        coaster.runCycle();

        // Leave one visitor waiting in each attraction, so queues are saved as well.
        coaster.joinWaitingLine(bob);
        wheel.joinWaitingLine(charlie);
        show.joinWaitingLine(david);

        original.displaySummary();
        System.out.println("== Saving the park to one text file ==");
        ParkFileManager manager = new ParkFileManager(BACKUP_FILE);
        manager.savePark(original);

        System.out.println("== Restoring into a brand-new, empty park ==");
        Park restored = new Park("Restored");
        manager.loadPark(restored);
        restored.displaySummary();

        System.out.println("-- Waiting lines and histories, as restored from the file --");
        for (Attraction attraction : restored.getAttractionList()) {
            attraction.displayWaitingLine();
            attraction.displayVisitHistory();
        }

        System.out.println("-- Comparing every saved detail of the two parks --");
        System.out.println("   samePark(original, restored) = " + samePark(original, restored));
        System.out.println("-- Proof that the comparison looks at the data, not just the IDs --");
        Visitor tampered = restored.getAttraction("R001").getVisitHistory().get(0);
        tampered.setName("Alice Changed");
        System.out.println("   after renaming one restored visitor: samePark = "
                + samePark(original, restored));

        System.out.println("== Failure 1: the backup file does not exist ==");
        Park emptyPark = new Park("Empty");
        new ParkFileManager("park_backup_missing.txt").loadPark(emptyPark);
        System.out.println("   the park is still usable with " + emptyPark.getAttractionCount()
                + " attraction(s), and the program is still running.");

        System.out.println("== Failure 2: the file exists but contains damaged lines ==");
        writeDamagedBackup("park_backup_damaged.txt");
        Park recovered = new Park("Recovered");
        new ParkFileManager("park_backup_damaged.txt").loadPark(recovered);
        recovered.displaySummary();
        System.out.println("-- The recovered park still works --");
        Attraction recoveredCoaster = recovered.getAttraction("R001");
        if (recoveredCoaster != null) {
            recoveredCoaster.runCycle();
        }
    }

    // ------------------------------------------------------------------ Part 8

    /** Part 8: run three attractions at once on a thread pool and check the shared total. */
    private static void demoPartEight() {
        header("PART 8 - RUNNING THE PARK CONCURRENTLY");

        Staff john = new Staff("10001", "John", 30, "Ride Operator");
        Staff mia = new Staff("10002", "Mia", 27, "Show Host");
        Ride coaster = new Ride("R001", "Roller Coaster", 3, 90);
        Ride wheel = new Ride("R002", "Ferris Wheel", 2, 40);
        Show show = new Show("S001", "Magic Show", 4, 25);
        coaster.assignOperator(john);
        wheel.assignOperator(john);
        show.assignOperator(mia);

        // Enough visitors for the first cycles; the show's last performance is then empty.
        addVisitors(coaster, 21000, 9);
        addVisitors(wheel, 22000, 6);
        addVisitors(show, 23000, 7);

        List<Attraction> running = new ArrayList<>();
        running.add(coaster);
        running.add(wheel);
        running.add(show);

        ParkCounter counter = new ParkCounter();
        System.out.println("[INFO] Handing 3 attractions x 3 cycles to a pool of 3 worker threads.");
        System.out.println("[INFO] Every task adds its visitors to the one synchronized ParkCounter.");

        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<?>> tasks = new ArrayList<>();
        boolean interrupted = false;
        int failedTasks = 0;
        try {
            for (Attraction attraction : running) {
                tasks.add(pool.submit(new AttractionTask(attraction, 3, counter)));
            }
            // Wait for every task before the totals are read. The exception handling sits
            // inside the loop, so one failed or interrupted wait never lets the program
            // report a total while another attraction is still running.
            for (Future<?> task : tasks) {
                boolean finished = false;
                while (!finished) {
                    try {
                        task.get();
                        finished = true;
                    } catch (InterruptedException e) {
                        interrupted = true;      // remember it and keep waiting for the rest
                    } catch (ExecutionException e) {
                        failedTasks++;
                        System.out.println("[ERROR] An attraction task failed: " + e.getCause());
                        finished = true;
                    }
                }
            }
        } finally {
            pool.shutdown();
        }
        if (interrupted) {
            Thread.currentThread().interrupt();  // restore the flag once every task is done
            System.out.println("[WARNING] The main thread was interrupted, but every task was "
                    + "allowed to finish before the totals were read.");
        }
        if (failedTasks > 0) {
            System.out.println("[WARNING] " + failedTasks + " task(s) failed; the totals below "
                    + "cover the work that did complete.");
        }

        int inHistories = 0;
        for (Attraction attraction : running) {
            inHistories += attraction.getVisitHistorySize();
        }
        System.out.println("[TOTAL] Park-wide visitors served: "
                + counter.getTotalVisitorsServed());
        System.out.println("[CHECK] Same as the visitors in the attractions' histories: "
                + (inHistories == counter.getTotalVisitorsServed()));
    }

    /** One worker thread's job: run an attraction for a few cycles, adding to the counter. */
    private static class AttractionTask implements Runnable {

        private final Attraction attraction;
        private final int cycles;
        private final ParkCounter counter;

        AttractionTask(Attraction attraction, int cycles, ParkCounter counter) {
            this.attraction = attraction;
            this.cycles = cycles;
            this.counter = counter;
        }

        @Override
        public void run() {
            String threadName = Thread.currentThread().getName();
            System.out.println("[THREAD] " + threadName + " started " + attraction.getName() + ".");
            for (int cycle = 0; cycle < cycles; cycle++) {
                int served = attraction.runCycle();
                counter.addVisitorsServed(served);      // the synchronized shared update
            }
            System.out.println("[THREAD] " + threadName + " finished " + attraction.getName() + ".");
        }
    }

    // --------------------------------------------------------------- helpers

    /** Prints a banner before each of the eight parts. */
    private static void header(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }

    /**
     * Compares a saved park with the park restored from the file.
     *
     * <p>Every detail that the backup is meant to preserve is compared: the attraction data,
     * the subclass-specific field, the operator, and the waiting line and history in their
     * original order, repeats included. Comparing only visitor IDs would not catch a changed
     * name, age or ticket type, so the visitor data is compared field by field.</p>
     *
     * @return {@code true} only if every saved detail matches
     */
    private static boolean samePark(Park original, Park restored) {
        if (original.getAttractionCount() != restored.getAttractionCount()) {
            return false;
        }
        for (Attraction attraction : original.getAttractionList()) {
            Attraction copy = restored.getAttraction(attraction.getAttractionId());
            if (copy == null || !sameAttraction(attraction, copy)) {
                return false;
            }
        }
        return true;
    }

    /** @return true if every stored detail of the two attractions matches */
    private static boolean sameAttraction(Attraction first, Attraction second) {
        if (!first.getAttractionId().equals(second.getAttractionId())
                || !first.getName().equals(second.getName())
                || !first.getAttractionType().equals(second.getAttractionType())
                || first.getMaxVisitorsPerCycle() != second.getMaxVisitorsPerCycle()
                || first.getCycleCount() != second.getCycleCount()) {
            return false;
        }
        // The extra field that only one kind of attraction has.
        if (first instanceof Ride && second instanceof Ride) {
            if (((Ride) first).getMaxSpeedKmh() != ((Ride) second).getMaxSpeedKmh()) {
                return false;
            }
        } else if (first instanceof Show && second instanceof Show) {
            if (((Show) first).getDurationMinutes() != ((Show) second).getDurationMinutes()) {
                return false;
            }
        } else {
            return false;   // one is a ride and the other is a show
        }
        return sameStaff(first.getOperator(), second.getOperator())
                && sameVisitorList(first.getWaitingLine(), second.getWaitingLine())
                && sameVisitorList(first.getVisitHistory(), second.getVisitHistory());
    }

    /** @return true if both are null, or both hold exactly the same staff data */
    private static boolean sameStaff(Staff first, Staff second) {
        if (first == null || second == null) {
            return first == second;
        }
        return first.getId().equals(second.getId())
                && first.getName().equals(second.getName())
                && first.getAge() == second.getAge()
                && first.getJobTitle().equals(second.getJobTitle());
    }

    /**
     * Compares the full data of two visitors. {@code Visitor.equals} only compares IDs, so it
     * cannot be used here: a visitor restored with the wrong name, age or ticket type would
     * still be "equal" by ID.
     */
    private static boolean sameVisitor(Visitor first, Visitor second) {
        return first.getId().equals(second.getId())
                && first.getName().equals(second.getName())
                && first.getAge() == second.getAge()
                && first.getTicketType().equals(second.getTicketType());
    }

    /** Compares two visitor lists in order, so the queue order and repeat visits must match. */
    private static boolean sameVisitorList(List<Visitor> first, List<Visitor> second) {
        if (first.size() != second.size()) {
            return false;
        }
        for (int i = 0; i < first.size(); i++) {
            if (!sameVisitor(first.get(i), second.get(i))) {
                return false;
            }
        }
        return true;
    }

    /** Fills an attraction's line with generated visitors, to keep Part 8 short. */
    private static void addVisitors(Attraction attraction, int firstNumber, int howMany) {
        for (int i = 0; i < howMany; i++) {
            int number = firstNumber + i;
            attraction.joinWaitingLine(new Visitor(String.valueOf(number),
                    "Guest" + number, 20 + (number % 30)));
        }
    }

    /**
     * Writes a backup file that mixes good records with every kind of damage the loader must
     * survive, so Part 7 can demonstrate the error handling.
     */
    private static void writeDamagedBackup(String path) {
        String[] lines = {
            "# damaged on purpose, to test the error handling",
            "STAFF|10001|John|30|Ride Operator",
            "STAFF|10001|John Again|31|Cleaner",              // duplicate staff ID
            "STAFF|10002|Broken|notANumber|Cleaner",          // age is not a number
            "STAFF|10003",                                     // too few fields
            "STAFF|10004||30|Attendant",                      // empty name
            "VISITOR|20001|Alice|18|Premium",
            "VISITOR|20001|Alice Clone|20|Standard",          // duplicate visitor ID
            "VISITOR|20002|Bob|25",                           // too few fields
            "ATTR|RIDE|R001|Roller Coaster|3|10001|1|90",
            "ATTR|RIDE|R003|Test Ride|3|10001|abc|90",        // cycle count is not a number
            "ATTR|RIDE|R004|Bad Capacity|three|10001|1|40",   // capacity is not a number
            "ATTR|RIDE|R001|Copy Coaster|3|10001|1|90",       // duplicate attraction ID
            "ATTR|RIDE|R005|Empty Operator|2||1|30",          // empty operator field
            "ATTR|SHOW|S001|Magic Show|10|10009|1|25",        // unknown operator
            "ATTR|COASTER|R005|Mystery Ride|2|10001|1|30",    // unknown attraction type
            "WAITING|R001|20001",
            "WAITING|R001|29999",                             // unknown visitor
            "WAITING|R001",                                   // too few fields
            "SERVED|R001|20001",
            "SERVED|R999|20001",                              // unknown attraction
            "THIS LINE IS NOT A RECORD"                       // unknown record type
        };
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            System.out.println("[INFO] Damaged test file written to '" + path
                    + "' (" + lines.length + " lines).");
        } catch (IOException e) {
            System.out.println("[ERROR] Could not create the damaged test file: " + e.getMessage());
        }
    }
}
