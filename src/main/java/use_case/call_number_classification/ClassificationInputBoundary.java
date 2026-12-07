package use_case.call_number_classification;

/**
 * Allows the UI to search classifications by call number or by topic.
 */
public interface ClassificationInputBoundary {
    void execute(String callNumberText);

    void executeTopic(String topic);
}
