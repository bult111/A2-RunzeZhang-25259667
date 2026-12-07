import java.util.Comparator;

/**
 * A visitor to the theme park.
 *
 * <p>Adds three things the rest of the system relies on: a natural order by age
 * ({@link Comparable}), identity by visitor ID ({@link #equals}/{@link #hashCode}) so a
 * {@code HashSet} can count a person once, and a second ordering by name and ticket
 * type ({@link #BY_NAME_THEN_TICKET}) for reviewing a history.</p>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Second ordering rule for a history: name first, ticket type breaking the ties. */
    public static final Comparator<Visitor> BY_NAME_THEN_TICKET = new Comparator<Visitor>() {
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareToIgnoreCase(second.getName());
            return byName != 0 ? byName : first.ticketType.compareTo(second.ticketType);
        }
    };

    private String ticketType;

    /** @param ticketType not blank */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("a ticket type must not be empty");
        }
        this.ticketType = ticketType.trim();
    }

    /** Overloaded constructor: a visitor without a special ticket is a standard one. */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "Standard");
    }

    public String getTicketType() {
        return ticketType;
    }

    public String getVisitorId() {
        return getId();
    }

    @Override
    public String getRole() {
        return "Visitor";
    }

    /** Natural order: youngest first; visitors of the same age are ordered by ID. */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        return byAge != 0 ? byAge : getId().compareTo(other.getId());
    }

    /** Two visitors are the same person when their IDs match, not their names. */
    @Override
    public boolean equals(Object other) {
        return other instanceof Visitor && getId().equals(((Visitor) other).getId());
    }

    /** Must agree with equals: equal visitors give the same hash code. */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    protected String baseInfo() {
        return super.baseInfo() + ", ticketType=" + ticketType;
    }
}
