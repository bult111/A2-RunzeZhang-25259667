/**
 * A member of the park's staff, for example a ride operator.
 *
 * <p>Adds the information that suits the role (a job title) and the behaviour that
 * belongs to staff: inspecting anything that honours the {@link Inspectable}
 * contract.</p>
 */
public class Staff extends Person {

    private String jobTitle;

    /** @param jobTitle not blank */
    public Staff(String id, String name, int age, String jobTitle) {
        super(id, name, age);
        if (jobTitle == null || jobTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("a job title must not be empty");
        }
        this.jobTitle = jobTitle.trim();
    }

    /** Overloaded constructor: the caller does not always know the job title. */
    public Staff(String id, String name, int age) {
        this(id, name, age, "Attraction Attendant");
    }

    public String getJobTitle() {
        return jobTitle;
    }

    @Override
    public String getRole() {
        return "Staff";
    }

    /**
     * Inspects one ride, toilet, or anything else that implements {@link Inspectable}.
     *
     * <p>The parameter is the interface, not a concrete class, so the same method works
     * for types that share no ancestor. The item is closed for the inspection, the
     * result is recorded while it is closed, and then it is reopened.</p>
     *
     * @param item   the thing being inspected
     * @param result the outcome of the inspection
     */
    public void performInspection(Inspectable item, String result) {
        System.out.println("[INFO] " + getName() + " is inspecting: " + item.getInspectionStatus());
        item.closeForInspection();
        System.out.println("[INFO] closed during the inspection: isClosed() = " + item.isClosed());
        item.recordInspectionResult(result);
        item.reopenAfterInspection();
        System.out.println("[INFO] after the inspection: isClosed() = " + item.isClosed());
        System.out.println("[INFO] " + item.getInspectionStatus());
    }

    @Override
    protected String baseInfo() {
        return super.baseInfo() + ", jobTitle=" + jobTitle;
    }
}
