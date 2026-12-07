package use_case.find_floor;

/**
 * Output boundary for the Find Floor use case
 */

public interface FindFloorOutputBoundary {

    /**
     * Shows where the call number is shelved
     *
     * @param outputData the floor, section, and call number range
     */
    void prepareSuccessView(FindFloorOutputData outputData);

    /**
     * Explains why no location could be shown
     *
     * @param errorMessage the message for the student
     */
    void prepareFailView(String errorMessage);
}
