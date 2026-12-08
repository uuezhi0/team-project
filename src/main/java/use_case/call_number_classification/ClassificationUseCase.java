package use_case.call_number_classification;

import entity.CallNumber;
import java.util.Collections;
import java.util.List;
import entity.Classification;

/**
 * Handles a request to explain a call number.
 */
public class ClassificationUseCase implements ClassificationInputBoundary {
    private final CallNumberClassificationInteractor interactor;
    private final ClassificationOutputBoundary outputBoundary;

    /**
     * Creates the use case.
     *
     * @param interactor finds matching classifications
     * @param outputBoundary sends results to the presenter
     */
    public ClassificationUseCase(CallNumberClassificationInteractor interactor,
                                 ClassificationOutputBoundary outputBoundary) {
        this.interactor = interactor;
        this.outputBoundary = outputBoundary;
    }

    /**
     * Finds classifications for the entered call number.
     *
     * @param callNumberText the text entered by the user
     */
    @Override
    public void execute(String callNumberText) {
        try {
            CallNumber callNumber = new CallNumber(callNumberText);
            ClassificationLookupResult result = interactor.lookup(callNumber);
            outputBoundary.prepareSuccessView(result);
        } catch (IllegalArgumentException exception) {
            outputBoundary.prepareFailView(exception.getMessage());
        }
    }

    /**
     * Finds classifications whose subject contains the topic.
     *
     * @param topic the subject words entered by the user
     */
    @Override
    public void executeTopic(String topic) {
        if (topic == null || topic.trim().isEmpty()) {
            outputBoundary.prepareTopicView(Collections.emptyList(), "");
            return;
        }

        List<List<Classification>> paths = interactor.findTopicPaths(topic);
        outputBoundary.prepareTopicView(paths, topic.trim());
    }

}
