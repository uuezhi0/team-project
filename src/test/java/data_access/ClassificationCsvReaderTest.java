package data_access;

import entity.Classification;
import org.junit.jupiter.api.Test;
import use_case.call_number_classification.CallNumberClassificationInteractor;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassificationCsvReaderTest {

    @Test
    void testLoadClassifications() throws IOException {
        List<Classification> classifications = ClassificationCsvReader.load();

        // Check that the CSV was loaded
        assertFalse(classifications.isEmpty());
    }

    @Test
    void testLoadClassificationWithEmptyValues() throws IOException {
        List<Classification> classifications = ClassificationCsvReader.load();

        Classification science = findById(classifications, "Q");

        assertNotNull(science);
        assertEquals("Science", science.getSubject());
        assertTrue(Double.isNaN(science.getStart()));
        assertTrue(Double.isNaN(science.getEnd()));
        assertEquals("", science.getParentId());
    }

    @Test
    void testLoadClassificationWithNumbers() throws IOException {
        List<Classification> classifications = ClassificationCsvReader.load();

        Classification computers = findById(classifications, "QA75.5-76.95");

        assertNotNull(computers);
        assertEquals("QA", computers.getPrefix());
        assertEquals(75.5, computers.getStart(), 0.00001);
        assertEquals(76.95, computers.getEnd(), 0.00001);
        assertEquals("Electronic computers. Computer science", computers.getSubject());
        assertEquals("QA71-90", computers.getParentId());
    }

    @Test
    void testCsvWorksWithInteractor() throws IOException {
        List<Classification> classifications = ClassificationCsvReader.load();

        CallNumberClassificationInteractor interactor =
                new CallNumberClassificationInteractor(classifications);

        List<Classification> result =
                interactor.findAllClassifications("QA", 76.73);

        assertNotNull(findById(result, "Q"));
        assertNotNull(findById(result, "QA75.5-76.95"));
    }

    private Classification findById(List<Classification> classifications, String id) {
        for (Classification classification : classifications) {
            if (classification.getId().equals(id)) {
                return classification;
            }
        }
        return null;
    }
}
