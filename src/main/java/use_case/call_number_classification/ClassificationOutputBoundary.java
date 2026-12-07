package use_case.call_number_classification;

import entity.Classification;

import java.util.List;

/**
 * Sends successful results or errors to the presenter.
 */
public interface ClassificationOutputBoundary {
    void prepareSuccessView(ClassificationLookupResult result);

    void prepareFailView(String errorMessage);

    void prepareTopicView(List<List<Classification>> paths, String topic);
}
