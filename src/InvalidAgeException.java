/**
 * Reports a negative age during registration at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public class InvalidAgeException extends Exception {
    /** The version used by Java's exception serialization. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a message containing the rejected age.
     *
     * @param age the negative age supplied during registration
     */
    public InvalidAgeException(int age) {
        super("Age must be zero or greater. Received " + age + ".");
    }
}
