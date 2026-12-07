package use_case.find_floor;

/**
 * The call number a student wants to find in the Robarts stacks
 */
public class FindFloorInputData {
    private final String callNumber;

    /**
     * Creates the input for the Find Floor use case
     *
     * @param callNumber the call number as the student typed or selected it
     */
    public FindFloorInputData(String callNumber) {
        this.callNumber = callNumber;
    }

    public String getCallNumber() {
        return callNumber;
    }
}
