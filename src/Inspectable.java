/**
 * The contract for "something staff must inspect for safety".
 *
 * <p>An interface, not an abstract class: a {@link Ride} is an attraction and a
 * {@link Toilet} is a facility, they share no ancestor, yet both must be inspectable.
 * An interface lets otherwise-unrelated types share a capability, which is why
 * {@link Staff#performInspection(Inspectable, String)} can inspect either one.</p>
 *
 * <p>Only the inspection contract belongs here - nothing about queues or cycles,
 * because a toilet has to honour exactly the same contract as a ride. A
 * {@link Show} deliberately does not implement it.</p>
 */
public interface Inspectable {

    /** Closes the item so it cannot be used while the inspection is under way. */
    void closeForInspection();

    /** Records the outcome of the inspection. */
    void recordInspectionResult(String result);

    /** Reopens the item once the inspection has finished. */
    void reopenAfterInspection();

    /** @return {@code true} while the item is closed for an inspection */
    boolean isClosed();

    /** @return a readable status line describing the item and its inspection state */
    String getInspectionStatus();
}
