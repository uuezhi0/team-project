package use_case.call_number_classification;

import entity.Classification;
import java.util.List;

/**
 * Stores the classifications found for a call number and indicates whether a numerical range is matched.
 */
public class ClassificationLookupResult {
    private final List<Classification> classifications;
    private final boolean exactMatch;

    /**
     * Creates a classification lookup result.
     *
     * @param classifications the classifications found
     * @param exactMatch true if a numerical range matched
     */
    public ClassificationLookupResult(List<Classification> classifications, boolean exactMatch) {
        this.classifications = classifications;
        this.exactMatch = exactMatch;
    }

    /**
     * Returns the classifications found.
     *
     * @return the list of classifications
     */
    public List<Classification> getClassifications() {
        return classifications;
    }

    /**
     * Checks whether a numerical range matched.
     *
     * @return true for a numerical match, false for a fallback
     */
    public boolean isExactMatch() {
        return exactMatch;
    }
}
