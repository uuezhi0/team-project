package use_case.call_number_classification;

import entity.Classification;
import java.util.ArrayList;
import java.util.List;

public class CallNumberClassificationInteractor {
    private final List<Classification> classifications;

    public CallNumberClassificationInteractor(List<Classification> classifications) {
        this.classifications = classifications;
    }

    public List<Classification> findMatches(String prefix, double number) {
        List<Classification> matches = new ArrayList<>();

        for (Classification classification : classifications) {
            if (classification.matches(prefix, number)) {
                matches.add(classification);
            }
        }
        return matches;
    }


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

    public List<Classification> findAllClassifications(String prefix, double number) {
        List<Classification> result = new ArrayList<>();
        List<Classification> matches = findMatches(prefix, number);

        for (Classification match : matches) {
            addWithParents(match, result);
        }
        return result;
    }

    private void addWithParents(Classification current, List<Classification> result) {
        if (containsId(result, current.getId())){
            return;
        }

        String parentId = current.getParentId();

        if (parentId != null && !parentId.isEmpty()) {
            for  (Classification classification : classifications) {
                if (classification.getId().equals(parentId)) {
                    addWithParents(classification, result);
                    break;
                }
            }
        }
        if (!containsId(result, current.getId())){
            result.add(current);
        }
    }

    private boolean containsId(List<Classification> result, String id) {

        for (Classification classification : result) {
            if (classification.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }
}