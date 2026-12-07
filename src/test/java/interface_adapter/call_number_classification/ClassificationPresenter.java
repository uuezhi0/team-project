
package interface_adapter.call_number_classification;

import entity.Classification;
import org.junit.jupiter.api.Test;
import use_case.call_number_classification.ClassificationLookupResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassificationPresenterTest {

    private Classification science() {
        return new Classification(
                "Q", "Q", Double.NaN, Double.NaN,
                "Science", "", false, false
        );
    }

    @Test
    void testExactMatchMessage() {
        ClassificationViewModel viewModel = new ClassificationViewModel();
        ClassificationPresenter presenter = new ClassificationPresenter(viewModel);

        ClassificationLookupResult result =
                new ClassificationLookupResult(List.of(science()), true);

        presenter.prepareSuccessView(result);

        assertEquals(
                "Matching subjects (including broader classifications):",
                viewModel.getMessage()
        );
        assertEquals("Q — Science", viewModel.getClassifications().get(0));
    }

    @Test
    void testFallbackMessage() {
        ClassificationViewModel viewModel = new ClassificationViewModel();
        ClassificationPresenter presenter = new ClassificationPresenter(viewModel);

        ClassificationLookupResult result =
                new ClassificationLookupResult(List.of(science()), false);

        presenter.prepareSuccessView(result);

        assertEquals(
                "No specific numerical range matched. Showing broader subjects:",
                viewModel.getMessage()
        );
    }

    @Test
    void testNoClassificationFound() {
        ClassificationViewModel viewModel = new ClassificationViewModel();
        ClassificationPresenter presenter = new ClassificationPresenter(viewModel);

        ClassificationLookupResult result =
                new ClassificationLookupResult(List.of(), false);

        presenter.prepareSuccessView(result);

        assertEquals(
                "No classification found for this call number.",
                viewModel.getMessage()
        );
    }

    @Test
    void testTopicWithNoMatches() {
        ClassificationViewModel viewModel = new ClassificationViewModel();
        ClassificationPresenter presenter = new ClassificationPresenter(viewModel);

        presenter.prepareTopicView(List.of(), "Computer science");

        assertEquals(
                "No matching subjects found. Try a broader topic.",
                viewModel.getMessage()
        );
    }
}
