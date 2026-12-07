import java.util.List;

/**
 * A ride, for example a roller coaster.
 *
 * <p>Inherits the shared attraction machinery and adds the two things that make a ride
 * a ride: it only runs when it has an operator, at least one visitor is waiting and no
 * inspection is under way; and it is {@link Inspectable}, because it has machinery that
 * must be checked for safety.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private final int maxSpeedKmh;
    private boolean closedForInspection;
    private String lastInspectionResult = "no inspection yet";

    /** @param maxSpeedKmh above zero */
    public Ride(String attractionId, String name, int maxVisitorsPerCycle, int maxSpeedKmh) {
        super(attractionId, name, maxVisitorsPerCycle);
        if (maxSpeedKmh <= 0) {
            throw new IllegalArgumentException("a ride's top speed must be above zero");
        }
        this.maxSpeedKmh = maxSpeedKmh;
    }

    public int getMaxSpeedKmh() {
        return maxSpeedKmh;
    }

    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * Refuses to run when unattended, closed for an inspection, or with nobody waiting;
     * otherwise takes up to the capacity from the line and counts the cycle.
     */
    @Override
    public int runCycle() {
        if (!hasOperator()) {
            System.out.println("[WARNING] " + getName() + " cannot run: no operator.");
            return 0;
        }
        if (closedForInspection) {
            System.out.println("[WARNING] " + getName() + " cannot run: closed for inspection.");
            return 0;
        }
        if (isWaitingLineEmpty()) {
            System.out.println("[WARNING] " + getName() + " cannot run: nobody is waiting.");
            return 0;
        }
        List<Visitor> served = takeVisitorsFromQueue();
        for (Visitor visitor : served) {
            System.out.println("[INFO] " + visitor.getName() + " is riding " + getName() + ".");
        }
        completeCycle(served.size());
        return served.size();
    }

    // ------------------------------------------------ the Inspectable contract

    @Override
    public void closeForInspection() {
        closedForInspection = true;
        System.out.println("[INFO] " + getName() + " is closed for inspection.");
    }

    @Override
    public void recordInspectionResult(String result) {
        lastInspectionResult = result;
        System.out.println("[INFO] Inspection result for " + getName() + ": " + result);
    }

    @Override
    public void reopenAfterInspection() {
        closedForInspection = false;
        System.out.println("[INFO] " + getName() + " is open again.");
    }

    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    @Override
    public String getInspectionStatus() {
        return getName() + " is " + (closedForInspection ? "CLOSED" : "OPEN")
                + ", last inspection: " + lastInspectionResult;
    }

    @Override
    protected String state() {
        return super.state() + ", maxSpeedKmh=" + maxSpeedKmh + ", closed=" + closedForInspection;
    }
}
