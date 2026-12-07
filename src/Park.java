import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages the whole collection of attractions in one park.
 *
 * <p>Two collections, each for a different job: a {@code HashMap} because management must
 * reach any attraction directly from its identifier in a single step, and a
 * {@code HashSet} because the park-wide visitor count must count a visitor who attended
 * three attractions only once.</p>
 *
 * <p>The two counts must not be confused: <b>seats served</b> come from each attraction's
 * history (a repeat visit counts again), while <b>distinct visitors</b> come from the set
 * (a repeat visitor counts once). A set can never replace the histories, or a repeat
 * visit would be lost.</p>
 */
public class Park {

    private final String parkName;

    /** Key = attraction ID, so a lookup needs no search. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    public Park(String parkName) {
        this.parkName = parkName;
    }

    /** Part 6: registers an attraction, refusing a duplicate identifier. */
    public boolean registerAttraction(Attraction attraction) {
        if (attractions.containsKey(attraction.getAttractionId())) {
            System.out.println("[WARNING] " + parkName + " already has "
                    + attraction.getAttractionId() + ".");
            return false;
        }
        attractions.put(attraction.getAttractionId(), attraction);
        System.out.println("[INFO] Registered " + attraction.getAttractionType() + " "
                + attraction.getAttractionId() + " (" + attraction.getName() + ") with " + parkName + ".");
        return true;
    }

    /** Direct lookup by identifier; silent, so the loader can use it freely. */
    public Attraction getAttraction(String attractionId) {
        return attractions.get(attractionId);
    }

    /** Part 6: looks an attraction up by identifier and reports what was found. */
    public void lookup(String attractionId) {
        Attraction attraction = attractions.get(attractionId);
        if (attraction == null) {
            System.out.println("[LOOKUP] " + attractionId + " -> no such attraction");
        } else {
            System.out.println("[LOOKUP] " + attractionId + " -> " + attraction.getName()
                    + ", " + attraction.getVisitHistorySize() + " seat(s) in "
                    + attraction.getCycleCount() + " cycle(s)");
        }
    }

    public int getAttractionCount() {
        return attractions.size();
    }

    public List<Attraction> getAttractionList() {
        return new ArrayList<>(attractions.values());
    }

    /** Part 6: seats served by one attraction (a repeat visit counts again). */
    public int getSeatCount(String attractionId) {
        Attraction attraction = attractions.get(attractionId);
        return attraction == null ? 0 : attraction.getVisitHistorySize();
    }

    /** Part 6: total seats served across the park. */
    public int getTotalSeatsServed() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getVisitHistorySize();
        }
        return total;
    }

    /** Part 6: the distinct visitors, united in a set so repeats appear only once. */
    public Set<Visitor> getDistinctVisitors() {
        Set<Visitor> visitors = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            visitors.addAll(attraction.getVisitHistory());
        }
        return visitors;
    }

    public int getDistinctVisitorCount() {
        return getDistinctVisitors().size();
    }

    /** Prints every attraction with its counts, then the two park-wide totals. */
    public void displaySummary() {
        System.out.println("[PARK] " + parkName + " (" + attractions.size() + " attraction(s)):");
        for (Attraction attraction : attractions.values()) {
            System.out.println("       " + attraction);
        }
        System.out.println("[TOTAL] seats served: " + getTotalSeatsServed()
                + ", distinct visitors: " + getDistinctVisitorCount());
    }
}
