package interface_adapter.call_number_classification;

import org.junit.jupiter.api.Test;
import use_case.call_number_classification.CallNumberClassificationInteractor;
import use_case.call_number_classification.ClassificationUseCase;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassificationUseCaseTest {

    @Test
    void testEmptyTopic() {
        ClassificationViewModel viewModel = new ClassificationViewModel();

        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(() -> List.of());

        ClassificationPresenter presenter =
                new ClassificationPresenter(viewModel);

        ClassificationUseCase useCase =
                new ClassificationUseCase(interactor, presenter);

        useCase.executeTopic("");

        assertEquals(
                "Please enter a topic, e.g. Computer science.",
                viewModel.getMessage()
        );
        assertTrue(viewModel.getClassifications().isEmpty());
    }

    @Test
    void testInvalidCallNumber() {
        ClassificationViewModel viewModel = new ClassificationViewModel();

        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(() -> List.of());

        ClassificationPresenter presenter =
                new ClassificationPresenter(viewModel);

        ClassificationUseCase useCase =
                new ClassificationUseCase(interactor, presenter);

        useCase.execute("123");

        assertTrue(viewModel.getMessage()
                .contains("Not a valid call number"));

        assertTrue(viewModel.getClassifications().isEmpty());
    }
}
