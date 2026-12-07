package use_case.call_number_classification;

import entity.Classification;
import entity.CallNumber;
import data_access.ClassificationCsvReader;

import java.util.List;
import java.io.IOException;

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
                new CallNumberClassificationInteractor(() -> List.of(computers, algebra));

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
                new CallNumberClassificationInteractor(() -> List.of(computers, algebra));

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
                new CallNumberClassificationInteractor(() -> List.of(broad, specific));

        Classification result = interactor.findMostSpecificMatch("QA", 76.73);

        assertSame(specific, result);
    }


    @Test
    void testFindAllClassifications() {

        Classification science = new Classification(
                "Q",
                "Q",
                Double.NaN,
                Double.NaN,
                "Science",
                "",
                false,
                false
        );

        Classification mathematics = new Classification(
                "QA1-939",
                "QA",
                1,
                939,
                "Mathematics",
                "Q",
                false,
                false
        );

        Classification machines = new Classification(
                "QA71-90",
                "QA",
                71,
                90,
                "Instruments and machines",
                "QA1-939",
                false,
                false
        );

        Classification calculatingMachines = new Classification(
                "QA75-76.95",
                "QA",
                75,
                76.95,
                "Calculating machines",
                "QA71-90",
                false,
                false
        );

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

        // Interactor with all five classifications
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(
                        () -> List.of(
                                science,
                                mathematics,
                                machines,
                                calculatingMachines,
                                computers
                        )
                );

        // Search classifications for QA76.73
        List<Classification> result = interactor.findAllClassifications("QA", 76.73);

        // All five classifications were returned
        assertEquals(5, result.size());

        // Verify order (Parent comes first)
        assertEquals("Q", result.get(0).getId());
        assertEquals("QA1-939", result.get(1).getId());
        assertEquals("QA71-90", result.get(2).getId());

        assertTrue(result.stream().anyMatch(
                c -> c.getId().equals("QA75-76.95")
        ));

        assertTrue(result.stream().anyMatch(
                c -> c.getId().equals("QA75.5-76.95")
        ));
    }


    @Test
    void testFindAllClassificationsWithCycle() {
        // Create two classifications that point to each other
        Classification classificationA = new Classification(
                "QA70-90",
                "QA",
                70,
                90,
                "Classification A",
                "QA20-60",
                false,
                false
        );

        Classification classificationB = new Classification(
                "QA20-60",
                "QA",
                20,
                60,
                "Classification B",
                "QA70-90",
                false,
                false
        );

        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(() -> List.of(classificationA, classificationB));

        // Check that a cycle causes an exception
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> interactor.findAllClassifications("QA", 75)
        );

        assertTrue(exception.getMessage().contains("Cycle found"));
    }


    @Test
    void testFullCallNumber() throws IOException {
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(new ClassificationCsvReader());

        CallNumber callNumber = new CallNumber("QA76.73.J38 2018");

        List<Classification> result =
                interactor.findAllClassifications(callNumber);

        assertNotNull(findById(result, "Q"));
        assertNotNull(findById(result, "QA75.5-76.95"));
    }

    @Test
    void testNoSpecificMatch() throws IOException {
        List<Classification> classifications = ClassificationCsvReader.load();
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(() -> classifications);

        List<Classification> result =
                interactor.findAllClassifications(new CallNumber("QA9999"));

        assertNotNull(findById(result, "Q"));
        assertNotNull(findById(result, "QA1-939"));
    }

    @Test
    void testClassOnlyCallNumber() throws IOException {
        List<Classification> classifications = ClassificationCsvReader.load();
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(() -> classifications);

        List<Classification> result = interactor.findAllClassifications(new CallNumber("DA"));

        assertNotNull(findById(result, "D"));
        assertNotNull(findById(result, "DA1-995"));
    }

    private Classification findById(List<Classification> classifications, String id) {
        for (Classification classification : classifications) {
            if (classification.getId().equals(id)) {
                return classification;
            }
        }
        return null;
    }


    @Test
    void testExactClassificationMatch() throws IOException {
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(new ClassificationCsvReader());

        ClassificationLookupResult result =
                interactor.lookup(new CallNumber("QA76.73"));

        assertTrue(result.isExactMatch());
        assertNotNull(findById(result.getClassifications(), "QA75.5-76.95"));
    }

    @Test
    void testFallbackClassificationMatch() throws IOException {
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(new ClassificationCsvReader());

        ClassificationLookupResult result =
                interactor.lookup(new CallNumber("QA9999"));

        assertFalse(result.isExactMatch());
        assertNotNull(findById(result.getClassifications(), "QA1-939"));
    }

    @Test
    void testClassOnlyLookupResult() throws IOException {
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(new ClassificationCsvReader());

        ClassificationLookupResult result = interactor.lookup(new CallNumber("DA"));

        assertFalse(result.isExactMatch());
        assertNotNull(findById(result.getClassifications(), "DA1-995"));
    }

    @Test
    void testFindTopicPaths() throws IOException {
        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(
                        new ClassificationCsvReader()
                );

        List<List<Classification>> paths =
                interactor.findTopicPaths("Computer science");

        assertFalse(paths.isEmpty());

        boolean foundComputerScience = false;

        for (List<Classification> path : paths) {
            boolean hasComputerScience = path.stream()
                    .anyMatch(c -> c.getId().equals("QA75.5-76.95"));

            boolean hasScience = path.stream()
                    .anyMatch(c -> c.getId().equals("Q"));

            if (hasComputerScience && hasScience) {
                foundComputerScience = true;
            }
        }

        assertTrue(foundComputerScience);
    }

}
