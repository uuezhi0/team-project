package use_case.find_floor;

import entity.CallNumber;
import entity.FloorSection;
import java.util.List;

/**
 * Finds which floor of the Robarts stacks shelves a call number.
 */
public class FindFloorInteractor implements FindFloorInputBoundary {
    static final String EXAMPLE = "PN6728 .P4 S245515 2013";

    private final FindFloorDataAccessInterface floorDataAccess;
    private final FindFloorOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param floorDataAccess where the floor sections come from
     * @param presenter       where the result is sent
     */
    public FindFloorInteractor(FindFloorDataAccessInterface floorDataAccess,
                               FindFloorOutputBoundary presenter) {
        this.floorDataAccess = floorDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(FindFloorInputData inputData) {
        final String text = inputData.getCallNumber();

        // Step 1: the user must enter something
        if (text == null || text.trim().isEmpty()) {
            presenter.prepareFailView("Enter a call number, for example " + EXAMPLE + ".");
            return;
        }

        // Step 2: check it is a valid call number (extension 2a)
        final CallNumber callNumber;
        try {
            callNumber = new CallNumber(text);
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(formatMessage(text));
            return;
        }

        // A book's call number always has a class number. e.g the 6728 in PN6728
        if (!callNumber.hasClassNumber()) {
            presenter.prepareFailView(formatMessage(text));
            return;
        }

        // Step 3: find the section whose range includes it.
        final FloorSection section = findSection(floorDataAccess.getFloorSections(), callNumber);
        if (section == null) {
            //  Extension 3a: not in any section, or in a class Robarts doesn't have
            presenter.prepareFailView("We don't know where " + callNumber.getCode()
                    + " is shelved in Robarts. Please ask at a library service desk.");
            return;
        }
        // Step 4: show the floor and its range
        presenter.prepareSuccessView(new FindFloorOutputData(
                callNumber.getCode(),
                section.getFloor(),
                section.getColour(),
                section.getStart().getCode(),
                section.getEnd().getCode()));
    }

    /**
     * Finds the section that shelves a call number. A call number on a shared
     * boundary goes to the first section that contains it. A call number in a gap
     * within one class (e.g. between "HT 151 C" and "HT 151 E") goes to the section
     * just before the gap.
     *
     * @param sections   the sections of the stacks
     * @param callNumber the call number to look for
     * @return the section, or null if it is not in any section or gap
     */
    static FloorSection findSection(List<FloorSection> sections, CallNumber callNumber) {
        // Step 1: a section whose start-to-end range includes it
        for (FloorSection section : sections) {
            if (section.contains(callNumber)) {
                return section;
            }
        }

        // Step 2: otherwise it may be in a gap. Find the section with the latest
        // start at or before it, and check that some section starts after it
        FloorSection before = null;
        boolean sectionAfter = false;
        for (FloorSection section : sections) {
            if (!section.startsAtOrBefore(callNumber)) {
                sectionAfter = true;
            } else if (before == null || section.getStart().compareTo(before.getStart()) > 0) {
                before = section;
            }
        }

        // Step 3: only fill a gap within the same class, e.g. "HT 151 D4" between
        // "HT 151 C" and "HT 151 E". A gap between classes, like M between "LT" and "N",
        // is a class Robarts doesn't have
        if (sectionAfter && before != null
                && before.getEnd().getClassLetters().equals(callNumber.getClassLetters())) {
            return before;
        }
        return null;


    }

    private static String formatMessage(String text) {
        return "\"" + text.trim() + "\" is not a valid Library of Congress call number. "
                + "A call number starts with one to three letters and a number, for example "
                + EXAMPLE + ".";
    }
}