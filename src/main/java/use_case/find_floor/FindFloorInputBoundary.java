package use_case.find_floor;

/**
 * Input boundary for finding which floor of the Robarts stacks shelves a call number.
 */

public interface FindFloorInputBoundary {
    /**
     * Finds the floor for the given call number.
     *
     * @param inputData the call number to look up.
     */
    void execute(FindFloorInputData inputData);
}
