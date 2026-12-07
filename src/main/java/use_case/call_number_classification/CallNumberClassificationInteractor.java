package use_case.call_number_classification;

import entity.Classification;
import entity.CallNumber;
import use_case.call_number_classification.ClassificationDataAccessInterface;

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

    /**
     * Creates an interactor using classification data.
     *
     * @param dataAccess provides the classifications
     */
    public CallNumberClassificationInteractor(ClassificationDataAccessInterface dataAccess) {
        this.classifications = dataAccess.getAllClassifications();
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
     * Finds classifications related to a topic.
     * Also finds the parents of each matching classification.
     *
     * @param topic the subject to search for
     * @return a list of classification paths
     */
    public List<List<Classification>> findTopicPaths(String topic) {
        List<List<Classification>> paths = new ArrayList<>();

        if (topic == null || topic.trim().isEmpty()) {
            return paths;
        }

        String searchText = topic.trim().toLowerCase(java.util.Locale.ROOT);

        for (Classification classification : classifications) {
            if (classification.getSubject().toLowerCase(java.util.Locale.ROOT)
                    .contains(searchText)) {

                List<Classification> path = new ArrayList<>();

                addWithParents(classification, path, new HashSet<>());

                paths.add(path);
            }
        }

        return paths;
    }


    /**
     * Finds the matching classification with the smallest numerical range.
     *
     * @param prefix the class letters of the call number
     * @param number the numerical part of the call number
     * @return the matching classification with the smallest range, or null if none match
     */
    public Classification findMostSpecificMatch(String prefix, double number) {
        List<Classification> matches = findMatches(prefix, number);

        if (matches.isEmpty()) {
            return null;
        }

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
     * Finds classifications for a complete call number.
     *
     * @param callNumber the call number to look up
     * @return the matching classifications and their parents
     */
    public List<Classification> findAllClassifications(CallNumber callNumber) {
        if (!callNumber.hasClassNumber()) {
            return findBroadClassifications(callNumber.getClassLetters());
        }

        return findAllClassifications(callNumber.getClassLetters(), callNumber.getClassNumber());
    }

    /**
     * Finds classifications and checks whether a numerical range matched.
     *
     * @param callNumber the call number to look up
     * @return the classifications and whether the match was exact
     */
    public ClassificationLookupResult lookup(CallNumber callNumber) {
        String prefix = callNumber.getClassLetters();

        if (!callNumber.hasClassNumber()) {
            List<Classification> result = findBroadClassifications(prefix);
            return new ClassificationLookupResult(result, false);
        }

        double number = callNumber.getClassNumber();

        boolean exactMatch = !findMatches(prefix, number).isEmpty();

        List<Classification> result = findAllClassifications(prefix, number);

        return new ClassificationLookupResult(result, exactMatch);
    }

    /**
     * Finds all the classifications that match a call number
     *
     * @param prefix the class letters of the call number
     * @param number the numerical part of the call number
     * @return a list of classifications, or an empty list if none are found
     */
    public List<Classification> findAllClassifications(String prefix, double number) {
        List<Classification> result = new ArrayList<>();
        List<Classification> matches = findMatches(prefix, number);

        for (Classification match : matches) {
            Set<String> visited = new HashSet<>();
            addWithParents(match, result, visited);
        }

        // If no numerical ranges match, find a broader classification.
        if (result.isEmpty()) {
            return findBroadClassifications(prefix);
        }

        return result;
    }

    /**
     * Finds a broad classification when there is no specific match.
     *
     * @param prefix the class letters
     * @return the broad classification and its parents
     */
    private List<Classification> findBroadClassifications(String prefix) {
        List<Classification> result = new ArrayList<>();

        if (prefix == null || prefix.isEmpty()) {
            return result;
        }

        String rootId = prefix.substring(0, 1);
        Classification broadMatch = null;

        // Find a broad classification with the same prefix.
        for (Classification classification : classifications) {
            if (classification.getPrefix().equals(prefix)
                    && (rootId.equals(classification.getParentId())
                    || "".equals(classification.getParentId()))) {
                broadMatch = classification;
                break;
            }
        }

        // If none exists, try the main class (e.g. Q for QA).
        if (broadMatch == null) {
            for (Classification classification : classifications) {
                if (classification.getId().equals(rootId)) {
                    broadMatch = classification;
                    break;
                }
            }
        }

        if (broadMatch != null) {
            addWithParents(broadMatch, result, new HashSet<>());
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

    /**
     * Finds ancestors classifications based on topic
     *
     * @param topic the input
     * @return list of classifications that are ancestors of topic, or an empty list if none are found
     */
    public List<Classification> findByTopic(String topic) {
        List<Classification> matches = new ArrayList<>();

        if (topic == null || topic.trim().isEmpty()) {
            return matches;
        }

        for (Classification classification : classifications) {
            if (classification.getSubject().toLowerCase()
                    .contains(topic.trim().toLowerCase())) {
                matches.add(classification);
            }
        }

        return matches;
    }
}