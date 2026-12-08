package interface_adapter.call_number_classification;

import use_case.call_number_classification.ClassificationInputBoundary;

/** Sends the call number entered in the UI to the use case. */
public class ClassificationController {
  private final ClassificationInputBoundary inputBoundary;

  /**
   * Creates a controller for classification searches.
   *
   * @param inputBoundary the input boundary that handles classification searches
   */
  public ClassificationController(ClassificationInputBoundary inputBoundary) {
    this.inputBoundary = inputBoundary;
  }

  /**
   * Sends a call number to the use case to find its classifications.
   *
   * @param callNumberText the call number entered by the user
   */
  public void execute(String callNumberText) {
    inputBoundary.execute(callNumberText);
  }

  /**
   * Sends a subject search to the use case.
   *
   * @param topic the subject words to find
   */
  public void executeTopic(String topic) {
    inputBoundary.executeTopic(topic);
  }
}
