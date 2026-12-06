package use_case.call_number_classification;

import entity.Classification;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * Finds the subjects related to a call number.
 * Checks which ranges match and finds their parent classifications.
 */
public class CallNumberClassificationInteractor {
    private final List<Classification> classifications;

    public CallNumberClassificationInteractor(List<Classification> classifications) {
        this.classifications = classifications;
    }

    /**
     * Finds all classifications whose ranges match the given call number.
     *
     * @param prefix the class letters of the call number
     * @param number the numerical part of the call number
     * @return a list of matching classifications, or an empty list if none match
     */
    public List<Classification> findMatches(String prefix, double number) {
        List<Classification> matches = new ArrayList<>();

        for (Classification classification : classifications) {
            if (classification.matches(prefix, number)) {
                matches.add(classification);
            }
        }
        return matches;
    }

    /**
     * Finds all matching classifications and their parent classifications.
     * Each classification is included only once, with parents before children.
     *
     * @param prefix the class letters of the call number
     * @param number the numerical part of the call number
     * @return a list of classifications, or an empty list if none match
     */
    public Classification findMostSpecificMatch(String prefix, double number) {
        List<Classification> matches = findMatches(prefix, number);

        if (matches.isEmpty()) {
            return null;
        }

        // Assume most specific comes first
        Classification mostSpecific = matches.get(0);

        for (Classification classification : matches) {

            double currentWidth = classification.getEnd() - classification.getStart();

            double smallestWidth = mostSpecific.getEnd() - mostSpecific.getStart();

            if (currentWidth < smallestWidth) {
                mostSpecific = classification;
            }
        }
        return mostSpecific;
    }

    /**
     * Finds all the classifications that match a call number
     *
     * @param prefix the class letters of the call number
     * @param number the numerical part of the call number
     * @return a list containing all the classifications in order from broader to most specific,
     *      or an empty string if the input is invalid
     */
    public List<Classification> findAllClassifications(String prefix, double number) {
        List<Classification> result = new ArrayList<>();
        List<Classification> matches = findMatches(prefix, number);

        for (Classification match : matches) {
            Set<String> visited = new HashSet<>();
            addWithParents(match, result, visited);
        }
        return result;
    }

    /**
     * Recursively adds a classification and its ancestors to the result list.
     * Parents are added before their children, without duplicates.
     *
     * @param current the classification being processed
     * @param result the list to which classifications are added
     * @param visited the IDs already visited in the current search
     */
    private void addWithParents(Classification current, List<Classification> result, Set<String> visited) {
        if (containsId(result, current.getId())){
            return;
        }

        // Check if this classification was already visited
        if (!visited.add(current.getId())) {
            throw new IllegalStateException("Cycle found in classifications: " + current.getId());
        }

        String parentId = current.getParentId();

        if (parentId != null && !parentId.isEmpty()) {
            for  (Classification classification : classifications) {
                if (classification.getId().equals(parentId)) {
                    addWithParents(classification, result, visited);
                    break;
                }
            }
        }
        if (!containsId(result, current.getId())){
            result.add(current);
        }
    }

    /**
     * Checks whether a classification with the given ID is already in the list.
     *
     * @param result the list of classifications to search
     * @param id the classification ID to look for
     * @return true if the ID is present, false otherwise
     */
    private boolean containsId(List<Classification> result, String id) {

        for (Classification classification : result) {
            if (classification.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }
}