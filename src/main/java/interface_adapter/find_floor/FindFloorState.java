package interface_adapter.find_floor;

/**
 * What the Find Floor view shows: the call number that was looked up and
 * either where it is shelved or why it couldn't be found.
 */

public class FindFloorState {
    private String callNumber = "";
    private Integer floor = null;
    private String colour = null;
    private String rangeStart = null;
    private String rangeEnd = null;
    private String errorMessage = null;

    public String getCallNumber() {
        return callNumber;
    }

    public void setCallNumber(String callNumber) {
        this.callNumber = callNumber;
    }

    /**
     * @return the floor, or null if there is no location to show
     */
    public Integer getFloor() {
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

    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Records where the call number is shelved and clears any old error
     */
    public void setLocation(int floor, String colour, String rangeStart, String rangeEnd) {
        this.floor = floor;
        this.colour = colour;
        this.rangeStart = rangeStart;
        this.rangeEnd = rangeEnd;
        this.errorMessage = null;
    }

    /**
     * Records why no location could be shown and clears any old location.
     * The call number is cleared too, so the view keeps the student's input
     * in the text field instead of putting back the last valid one.
     */
    public void setError(String errorMessage) {
        this.callNumber = "";
        this.floor = null;
        this.colour = null;
        this.rangeStart = null;
        this.rangeEnd = null;
        this.errorMessage = errorMessage;
    }
}
