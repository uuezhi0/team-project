package use_case.call_number_classification;

import entity.Classification;

import java.util.List;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CallNumberClassificationInteractorTest {

    @Test
    void testFindMatches() {
        Classification computers = new Classification(
                "QA75.5-76.95",
                "QA",
                75.5,
                76.95,
                "Electronic computers. Computer science",
                "QA71-90",
                false,
                false
        );

        Classification algebra = new Classification(
                "QA150-272.5",
                "QA",
                150,
                272.5,
                "Algebra",
                "QA1-939",
                false,
                false
        );

        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(List.of(computers, algebra));

        List<Classification> result = interactor.findMatches("QA", 76.73);

        assertEquals(1, result.size());
        assertEquals(computers, result.get(0));
    }

}
