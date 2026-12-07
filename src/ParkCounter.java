/**
 * The park-wide tally of visitors served, shared by all of the Part 8 threads.
 *
 * <p>{@code total = total + served} is really a read, an add and a write, which two
 * threads can interleave so that one addition is lost. {@code synchronized} allows only
 * one thread at a time to run that sequence, so the final number is always correct.</p>
 */
public class ParkCounter {

    private int totalVisitorsServed;

    /**
     * Adds the visitors served by one cycle to the shared total.
     *
     * <p>A show performing to an empty house adds 0: the cycle still happened, but nobody
     * was served, so the visitor total must not change.</p>
     */
    public synchronized void addVisitorsServed(int visitorsServed) {
        if (visitorsServed < 0) {
            System.out.println("[WARNING] " + Thread.currentThread().getName()
                    + " tried to add a negative number of visitors.");
            return;
        }
        totalVisitorsServed += visitorsServed;
        System.out.println("[COUNTER] " + Thread.currentThread().getName() + " added "
                + visitorsServed + " visitor(s); park total is " + totalVisitorsServed + ".");
    }

    public synchronized int getTotalVisitorsServed() {
        return totalVisitorsServed;
    }
}
