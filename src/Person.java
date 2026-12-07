/**
 * The shared superclass of everyone in the park: staff and visitors.
 *
 * <p>Holds the identity data every person has (a numeric ID, a name and an age). The
 * fields are private and every accessor validates its argument, so outside code can read
 * a person but can never put one into an invalid state (encapsulation).</p>
 */
public abstract class Person {

    /** Digits only, as the brief requires. Never changes. */
    private final String id;

    private String name;
    private int age;

    /**
     * @param id   digits only
     * @param name not blank
     * @param age  0 - 120
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Person(String id, String name, int age) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("an ID must not be empty");
        }
        String trimmedId = id.trim();
        for (int i = 0; i < trimmedId.length(); i++) {
            if (!Character.isDigit(trimmedId.charAt(i))) {
                throw new IllegalArgumentException("an ID must be digits only: " + id);
            }
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a name must not be empty");
        }
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("an age must be 0-120: " + age);
        }
        this.id = trimmedId;
        this.name = name.trim();
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /** Renames this person and logs the change, since the console is the only output. */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("a name must not be empty");
        }
        this.name = name.trim();
        System.out.println("[INFO] Person " + id + " is now called " + this.name + ".");
    }

    public int getAge() {
        return age;
    }

    /** Changes the age and logs the change. */
    public void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("an age must be 0-120: " + age);
        }
        this.age = age;
        System.out.println("[INFO] Person " + id + " is now " + age + " years old.");
    }

    /** @return "Staff" or "Visitor" - each subclass answers for itself */
    public abstract String getRole();

    /** The attributes every person has; subclasses append their own. */
    protected String baseInfo() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }

    /** Printing the object shows all of its details, as the brief asks. */
    @Override
    public String toString() {
        return getRole() + "[" + baseInfo() + "]";
    }
}
