package entity;

import java.util.List;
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

    /**
     * Returns whether the given call number is shelved in this section.
     *
     * <p>Range-end signs often give a shortened end, such as "FC" or "HD 1445 B".
     * A shortened end covers every call number that begins with it, so "FC 3000"
     * is inside a section that ends at "FC", and "HD 1445 .B5" is inside a
     * section that ends at "HD 1445 B".</p>
     *
     * @param callNumber the call number to check
     * @return true if the call number is between this section's start and end
     */

    public boolean contains(CallNumber callNumber) {
        if (!startsAtOrBefore(callNumber)) {
            return false;
        }
        return callNumber.compareTo(end) <= 0 || beginsWith(callNumber, end);
    }

    /**
     *Returns whether a call number begins with a shortened call number,
     * e.g. "FC 3000" begins with "FC", and "HD 1445 .B5" begins with "HD 1445 B".
     * @param callNumber the full call number
     * @param prefix     the shortened call number
     * @return true if every part given in the prefix matches the call number
     */

    private static boolean beginsWith (CallNumber callNumber, CallNumber prefix) {
        // Step 1: the class letters must match exactly
        if (!callNumber.getClassLetters().equals(prefix.getClassLetters())) {
            return false;
        }

        // Step 2: a class only prefix like "FC" covers the whole class
        if (!prefix.hasClassNumber()) {
            return true;
        }
        if (callNumber.getClassNumber() != prefix.getClassNumber()) {
            return false;
        }

        // Step 3: each cutter in the prefix must start the matching cutter,
        // so "B" covers "B5" but not "C2"
        final List<String> cutters = callNumber.getCutters();
        final List<String> prefixCutters = prefix.getCutters();
        if (cutters.size() < prefixCutters.size()) {
            return false;
        }
        for (int i = 0; i < prefixCutters.size(); i++) {
            if (!cutters.get(i).startsWith(prefixCutters.get(i))) {
                return false;
            }
        }
        // Step 4: a prefix with a year or volume must match it exactly
        return prefix.getRemainder().isEmpty()
                || prefix.getRemainder().equals(callNumber.getRemainder());

    }

}
