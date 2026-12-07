import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The shared superclass of everything visitors queue for and are served by.
 *
 * <p>The shared state lives here once - identifier, name, capacity per cycle, operator,
 * waiting line, visit history and cycle counter - along with all the behaviour that
 * works on it. The one thing it cannot decide is whether a cycle may run, so
 * {@link #runCycle()} stays abstract and each subclass supplies its own rule
 * (abstraction and polymorphism). The class is abstract, so no "generic attraction" can
 * be created.</p>
 *
 * <p>Collections: a {@link Queue} backed by a {@link LinkedList} for the line, because
 * visitors are served strictly in arrival order; a {@link List} backed by an
 * {@link ArrayList} for the history, because the same visitor may be served several
 * times and the history must be sortable.</p>
 */
public abstract class Attraction {

    private final String attractionId;
    private final String name;
    private final int maxVisitorsPerCycle;

    /** The staff member operating this attraction, or null when unattended. */
    private Staff operator;

    /** Visitors waiting here, served first in first out. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Visitors already served, in service order (repeat visits are kept). */
    private final List<Visitor> visitHistory = new ArrayList<>();

    private int cycleCount;

    /**
     * @param maxVisitorsPerCycle how many visitors one cycle serves, above zero
     * @throws IllegalArgumentException if the identifier, name or capacity is invalid
     */
    protected Attraction(String attractionId, String name, int maxVisitorsPerCycle) {
        if (attractionId == null || attractionId.trim().isEmpty()) {
            throw new IllegalArgumentException("an attraction needs an identifier");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("an attraction needs a name");
        }
        if (maxVisitorsPerCycle <= 0) {
            throw new IllegalArgumentException("max visitors per cycle must be above zero");
        }
        this.attractionId = attractionId.trim();
        this.name = name.trim();
        this.maxVisitorsPerCycle = maxVisitorsPerCycle;
    }

    // ---------------------------------------------------------------- basics

    public String getAttractionId() {
        return attractionId;
    }

    public String getName() {
        return name;
    }

    public int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    /** Used when the park is rebuilt from a backup file. */
    public void setCycleCount(int cycleCount) {
        if (cycleCount < 0) {
            throw new IllegalArgumentException("Cycle count cannot be negative: " + cycleCount);
        }
        this.cycleCount = cycleCount;
    }

    /** @return "Ride" or "Show" */
    public abstract String getAttractionType();

    // -------------------------------------------------------------- operator

    public Staff getOperator() {
        return operator;
    }

    public boolean hasOperator() {
        return operator != null;
    }

    /** Assigns (or replaces) the member of staff who operates this attraction. */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            System.out.println("[WARNING] " + name + " cannot be given a null operator.");
            return;
        }
        this.operator = staff;
        System.out.println("[INFO] " + staff.getName() + " is now operating " + name + ".");
    }

    /** Removes the operator, which leaves the attraction unable to run. */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[WARNING] " + name + " has no operator to remove.");
            return;
        }
        System.out.println("[INFO] " + operator.getName() + " stopped operating " + name + ".");
        this.operator = null;
    }

    // -------------------------------------------------- Part 3: waiting line

    /** Adds a visitor to the back of the line; there is no cap on how many may wait. */
    public void joinWaitingLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[WARNING] " + name + " cannot queue a null visitor.");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("[INFO] " + visitor.getName() + " joined the " + name
                + " queue (waiting: " + waitingLine.size() + ").");
    }

    /** Removes and returns the visitor who is next to be served. */
    public Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();          // returns null for an empty queue
        if (next == null) {
            System.out.println("[WARNING] " + name + " has nobody waiting.");
            return null;
        }
        System.out.println("[INFO] Next for " + name + ": " + next.getName()
                + " (waiting: " + waitingLine.size() + ").");
        return next;
    }

    public Visitor peekNextVisitor() {
        return waitingLine.peek();
    }

    public int getWaitingLineSize() {
        return waitingLine.size();
    }

    public boolean isWaitingLineEmpty() {
        return waitingLine.isEmpty();
    }

    /** A copy of the line in queue order, for reports and for the backup file. */
    public List<Visitor> getWaitingLine() {
        return new ArrayList<>(waitingLine);
    }

    /** Part 3: prints the whole line in the order the visitors will be served. */
    public void displayWaitingLine() {
        System.out.println("[LINE] " + name + " waiting line (" + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("       empty");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {   // queue order == first in first out
            System.out.println("       " + (position++) + ". " + visitor);
        }
    }

    // ------------------------------------------------- Part 4: visit history

    /** Records that this attraction served a visitor; repeat visits are kept. */
    public void recordServedVisitor(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[WARNING] " + name + " cannot record a null visitor.");
            return;
        }
        visitHistory.add(visitor);
        System.out.println("[INFO] " + visitor.getName() + " was served by " + name
                + " (served today: " + visitHistory.size() + ").");
    }

    /** @return true if this visitor (matched by ID) appears in the history */
    public boolean hasServed(Visitor visitor) {
        return visitHistory.contains(visitor);
    }

    public int getVisitHistorySize() {
        return visitHistory.size();
    }

    /** A copy of the history in service order. */
    public List<Visitor> getVisitHistory() {
        return new ArrayList<>(visitHistory);
    }

    /** Part 4: prints the history in service order. */
    public void displayVisitHistory() {
        System.out.println("[HISTORY] " + name + " in service order (" + visitHistory.size() + "):");
        printVisitors(visitHistory);
    }

    /** Part 4: history ordered by age, using the Comparable that Visitor implements. */
    public void displayHistoryByAge() {
        List<Visitor> copy = new ArrayList<>(visitHistory);   // sort a copy, keep the real order
        Collections.sort(copy);
        System.out.println("[HISTORY] " + name + " ordered by age (Comparable):");
        printVisitors(copy);
    }

    /** Part 4: history ordered by name then ticket type, using a Comparator. */
    public void displayHistoryByName() {
        List<Visitor> copy = new ArrayList<>(visitHistory);
        Collections.sort(copy, Visitor.BY_NAME_THEN_TICKET);
        System.out.println("[HISTORY] " + name + " ordered by name then ticket (Comparator):");
        printVisitors(copy);
    }

    private void printVisitors(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("       (none)");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.println("       " + (position++) + ". " + visitor);
        }
    }

    // ------------------------------------------------- Part 5: running a cycle

    /** Shared helper: moves up to the cycle capacity from the front of the line into the history. */
    protected List<Visitor> takeVisitorsFromQueue() {
        List<Visitor> served = new ArrayList<>();
        while (served.size() < maxVisitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.poll();
            served.add(visitor);
            visitHistory.add(visitor);
        }
        return served;
    }

    /** Shared helper: records the completed cycle and reports it. */
    protected void completeCycle(int visitorsServed) {
        cycleCount++;
        System.out.println("[INFO] Cycle " + cycleCount + " completed at " + name
                + " (" + visitorsServed + " served).");
    }

    /**
     * Runs one cycle following this attraction's own rule.
     *
     * @return visitors served, or 0 when it refused (or a show played to nobody)
     */
    public abstract int runCycle();

    // -------------------------------------------------------------- printing

    /** The shared part of the printable state; subclasses append their own fields. */
    protected String state() {
        return "id=" + attractionId + ", name=" + name + ", maxPerCycle=" + maxVisitorsPerCycle
                + ", operator=" + (operator == null ? "none" : operator.getName())
                + ", waiting=" + waitingLine.size() + ", served=" + visitHistory.size()
                + ", cycles=" + cycleCount;
    }

    @Override
    public String toString() {
        return getAttractionType() + "[" + state() + "]";
    }
}
