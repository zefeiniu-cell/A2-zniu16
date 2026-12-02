import java.util.Comparator;

/**
 * Orders Arcana After Dark visit records for the name report.
 *
 * @author Zefei Niu
 */
public final class VisitorNameComparator implements Comparator<Visitor> {
    /**
     * Compares names first and uses wristband numbers to break ties.
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int nameOrder = first.getName().compareTo(second.getName());
        if (nameOrder != 0) {
            return nameOrder;
        }
        return Integer.compare(first.getVisitorId(), second.getVisitorId());
    }
}
