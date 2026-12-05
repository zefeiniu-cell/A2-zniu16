/**
 * Identifies a damaged Arcana After Dark backup record by line number.
 *
 * @author Zefei Niu
 */
final class MalformedRecordException extends Exception {
    /** The version used by Java's exception serialization. */
    private static final long serialVersionUID = 1L;

    /**
     * Describes one bad line without interrupting the rest of the load.
     *
     * @param lineNumber one-based row number in the backup
     * @param reason reason the record could not be read
     */
    MalformedRecordException(int lineNumber, String reason) {
        super("line " + lineNumber + " | " + reason);
    }
}
