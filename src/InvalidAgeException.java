/**
 * Reports a negative age during registration at Arcana After Dark.
 *
 * @author Zefei Niu
 */
public class InvalidAgeException extends Exception {
    /**
     * Creates a message containing the rejected age.
     *
     * @param age the negative age supplied during registration
     */
    public InvalidAgeException(int age) {
        super("Age must be zero or greater. Received " + age + ".");
    }
}
