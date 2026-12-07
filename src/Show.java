import java.util.List;

/**
 * A live show, for example a magic show.
 *
 * <p>Shares the waiting line, history, operator and cycle counter with every other
 * attraction, but follows its own rule: a performance goes ahead even to an empty house,
 * and an empty performance still counts as a cycle. It still needs an operator, and it
 * deliberately does <b>not</b> implement {@link Inspectable} - performers need no
 * technical inspection - which is why it cannot be passed to
 * {@link Staff#performInspection(Inspectable, String)}.</p>
 */
public class Show extends Attraction {

    private final int durationMinutes;

    /** @param durationMinutes above zero */
    public Show(String attractionId, String name, int maxVisitorsPerCycle, int durationMinutes) {
        super(attractionId, name, maxVisitorsPerCycle);
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("a show's duration must be above zero");
        }
        this.durationMinutes = durationMinutes;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public String getAttractionType() {
        return "Show";
    }

    /**
     * Needs an operator but not an audience: the line may be empty, and the cycle is
     * counted anyway.
     */
    @Override
    public int runCycle() {
        if (!hasOperator()) {
            System.out.println("[WARNING] " + getName() + " cannot perform: no operator.");
            return 0;
        }
        List<Visitor> admitted = takeVisitorsFromQueue();
        if (admitted.isEmpty()) {
            System.out.println("[INFO] " + getName() + " performs to an empty house.");
        } else {
            for (Visitor visitor : admitted) {
                System.out.println("[INFO] " + visitor.getName() + " is watching " + getName() + ".");
            }
        }
        completeCycle(admitted.size());
        return admitted.size();
    }

    @Override
    protected String state() {
        return super.state() + ", durationMinutes=" + durationMinutes;
    }
}
