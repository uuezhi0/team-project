package interface_adapter.call_number_classification;

import entity.Classification;
import java.util.ArrayList;
import java.util.List;
import use_case.call_number_classification.ClassificationLookupResult;
import use_case.call_number_classification.ClassificationOutputBoundary;

/** Converts classification results into messages for the user interface. */
public class ClassificationPresenter implements ClassificationOutputBoundary {
  private final ClassificationViewModel viewModel;

  /**
   * Creates a presenter for classification results.
   *
   * @param viewModel the view model used to display the results
   */
  public ClassificationPresenter(ClassificationViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Prepares the subjects and parent classifications for a call number.
   *
   * @param result the classification lookup result
   */
  @Override
  public void prepareSuccessView(ClassificationLookupResult result) {
    List<String> lines = new ArrayList<>();

    for (Classification classification : result.getClassifications()) {
      lines.add(classification.getId() + " — " + classification.getSubject());
    }

    String message;
    if (lines.isEmpty()) {
      message = "No classification found for this call number.";
    } else if (result.isExactMatch()) {
      message = "Matching subjects (including broader classifications):";
    } else {
      message = "No specific numerical range matched. Showing broader subjects:";
    }

    viewModel.update(lines, message);
  }

  /**
   * Prepares an error message when the call number is invalid.
   *
   * @param errorMessage the error message to display
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.update(new ArrayList<>(), errorMessage + " Example: QA76.73.J38 2018");
  }

  /**
   * Prepares topic matches and their parent classifications for the UI.
   *
   * @param paths one parent-to-child path for each matching subject
   * @param topic the words entered by the user
   */
  @Override
  public void prepareTopicView(List<List<Classification>> paths, String topic) {
    if (topic.isEmpty()) {
      viewModel.update(new ArrayList<>(), "Please enter a topic, e.g. Computer science.");
      return;
    }

    if (paths.isEmpty()) {
      viewModel.update(new ArrayList<>(), "No matching subjects found. Try a broader topic.");
      return;
    }

    List<String> lines = new ArrayList<>();

    for (List<Classification> path : paths) {
      if (path.isEmpty()) {
        continue;
      }

      Classification match = path.get(path.size() - 1);
      StringBuilder block = new StringBuilder();

      block
          .append("Match: ")
          .append(match.getSubject())
          .append(" (")
          .append(match.getId())
          .append(")\n");

      for (int i = 0; i < path.size(); i++) {
        Classification classification = path.get(i);

        for (int depth = 0; depth < i; depth++) {
          block.append("  ");
        }

        block.append(classification.getId()).append(" — ").append(classification.getSubject());

        if (i < path.size() - 1) {
          block.append('\n');
        }
      }

      lines.add(block.toString());
    }

    viewModel.update(lines, "Found " + lines.size() + " matching classification(s):");
  }
}
