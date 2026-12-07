package use_case.call_number_classification;

import entity.Classification;
import java.util.List;

/**
 * Provides classification data to the use case.
 */
public interface ClassificationDataAccessInterface {

    /**
     * Gets all available classifications.
     *
     * @return a list of classifications
     */
    List<Classification> getAllClassifications();
}
