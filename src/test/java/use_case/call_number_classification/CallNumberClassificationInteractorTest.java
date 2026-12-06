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

    @Test
    void testFindMatchesNoMatches() {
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

        List<Classification> result = interactor.findMatches("QA", 106.73);

        assertEquals(0, result.size());
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindMostSpecific() {

        Classification broad = new Classification(
                "QA75-76.95",
                "QA",
                75,
                76.95,
                "Calculating machines",
                "QA71-90",
                false,
                false
        );

        Classification specific = new Classification(
                "QA75.5-76.95",
                "QA",
                75.5,
                76.95,
                "Electronic computers. Computer science",
                "QA71-90",
                false,
                false
        );

        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(
                        List.of(broad, specific)
                );

        Classification result = interactor.findMostSpecificMatch("QA", 76.73);

        assertSame(specific, result);
    }
}
