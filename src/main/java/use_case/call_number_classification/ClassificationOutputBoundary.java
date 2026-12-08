package use_case.call_number_classification;

import entity.Classification;
import java.util.List;

/** Defines how classification results and errors are sent to the presenter. */
public interface ClassificationOutputBoundary {

  /**
   * Prepares matching subjects and their parent classifications for display.
   *
   * @param result the classification lookup result
   */
  void prepareSuccessView(ClassificationLookupResult result);

  /**
   * Prepares an error message for an invalid call number.
   *
   * @param errorMessage the error message to display
   */
  void prepareFailView(String errorMessage);

  /**
   * Prepares topic matches and their parent classifications for display.
   *
   * @param paths the parent-to-child classification paths for matching subjects
   * @param topic the topic entered by the user
   */
  void prepareTopicView(List<List<Classification>> paths, String topic);
}
