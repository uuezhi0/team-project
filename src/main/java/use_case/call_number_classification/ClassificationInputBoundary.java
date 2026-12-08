package use_case.call_number_classification;

/** Defines the operations for searching classifications by call number or topic. */
public interface ClassificationInputBoundary {

  /**
   * Searches for subjects associated with a call number.
   *
   * @param callNumberText the call number entered by the user
   */
  void execute(String callNumberText);

  /**
   * Searches for classifications associated with a topic.
   *
   * @param topic the subject words entered by the user
   */
  void executeTopic(String topic);
}
