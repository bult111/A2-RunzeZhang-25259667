/**
 * A park toilet: a facility, not an attraction, that still has to be inspected.
 *
 * <p>It exists to prove the point of the {@link Inspectable} interface: no waiting line,
 * no operator, no cycles, nothing in common with a ride, yet the same
 * {@link Staff#performInspection(Inspectable, String)} call works on both. It therefore
 * does not extend {@link Attraction}.</p>
 */
public class Toilet implements Inspectable {

    private final String facilityId;
    private final String location;
    private boolean closedForInspection;
    private String lastInspectionResult = "no inspection yet";

    public Toilet(String facilityId, String location) {
        if (facilityId == null || facilityId.trim().isEmpty()
                || location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("a toilet needs an identifier and a location");
        }
        this.facilityId = facilityId.trim();
        this.location = location.trim();
    }

    @Override
    public void closeForInspection() {
        closedForInspection = true;
        System.out.println("[INFO] Toilet " + facilityId + " (" + location + ") is closed for inspection.");
    }

    @Override
    public void recordInspectionResult(String result) {
        lastInspectionResult = result;
        System.out.println("[INFO] Inspection result for toilet " + facilityId + ": " + result);
    }

    @Override
    public void reopenAfterInspection() {
        closedForInspection = false;
        System.out.println("[INFO] Toilet " + facilityId + " (" + location + ") is open again.");
    }

    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    @Override
    public String getInspectionStatus() {
        return "Toilet " + facilityId + " (" + location + ") is "
                + (closedForInspection ? "CLOSED" : "OPEN")
                + ", last inspection: " + lastInspectionResult;
    }

    @Override
    public String toString() {
        return "Toilet[id=" + facilityId + ", location=" + location
                + ", closed=" + closedForInspection + "]";
    }
}
