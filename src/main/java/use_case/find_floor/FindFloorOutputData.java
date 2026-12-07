package use_case.find_floor;

/**
 *  Where a call number is shelved: the floor, the colour-coded section
 *  and the call number range shelved in that section
 */
public class FindFloorOutputData {
    private final String callNumber;
    private final int floor;
    private final String colour;
    private final String rangeStart;
    private final String rangeEnd;

    /**
     * Creates the result of a successful lookup.
     *
     * @param callNumber the call number that was looked up, cleaned up
     * @param floor      the floor e.g. 12
     * @param colour     the section colour e.g. "Red"
     * @param rangeStart the first call number shelved in the section
     * @param rangeEnd   the last call number shelved in the section
     */
    public FindFloorOutputData(String callNumber, int floor, String colour,String rangeStart,
                               String rangeEnd) {
        this.callNumber = callNumber;
        this.floor = floor;
        this.colour = colour;
        this.rangeStart = rangeStart;
        this.rangeEnd = rangeEnd;
    }

    public String getCallNumber() {
        return callNumber;
    }

    public int getFloor() {
        return floor;
    }

    public String getColour() {
        return colour;
    }

    public String getRangeStart() {
        return rangeStart;
    }

    public String getRangeEnd() {
        return rangeEnd;
    }
}
