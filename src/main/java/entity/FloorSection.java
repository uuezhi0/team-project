package entity;

/**
 * One colour-coded section of the Stacks in Robarts e.g. floor 11, rED
 * shelving call numbers from "HD 1445 B" to "HT 151 C"
 */
public class FloorSection {
    private final int floor;            // 11
    private final String colour;        // "Red"
    private final CallNumber start;     // HD 1445 B
    private final CallNumber end;       // HT 151 C

    /**
     * Creates a section of the stacks
     *
     * @param floor     the floor number e.g. 11
     * @param colour    the section colour e.g "Red"
     * @param start     the first call number shelved in this section
     * @param end       the last call number shelved in this section
     */
    public FloorSection(int floor, String colour, CallNumber start, CallNumber end) {
        this.floor = floor;
        this.colour = colour;
        this.start = start;
        this.end = end;
    }

    public int getFloor() {
        return floor;
    }

    public String getColour() {
        return colour;
    }

    public CallNumber getStart() {
        return start;
    }

    public CallNumber getEnd() {
        return end;
    }

    /**
     * Returns whether this section starts at or before the given call number
     *
     * @param callNumber the call number to check
     * @return true if the callNumber is shelved at or after this section's start
     */
    public boolean startsAtOrBefore(CallNumber callNumber) {
        return start.compareTo(callNumber) <= 0;
    }
}
