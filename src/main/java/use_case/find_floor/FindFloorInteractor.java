package use_case.find_floor;

import entity.CallNumber;
import entity.FloorSection;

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
        for (FloorSection section : floorDataAccess.getFloorSections()) {
            if (section.contains(callNumber)) {
                // Step 4: show the floor and its range
                presenter.prepareSuccessView(new FindFloorOutputData(
                        callNumber.getCode(),
                        section.getFloor(),
                        section.getColour(),
                        section.getStart().getCode(),
                        section.getEnd().getCode()));
                return;
            }
        }

        // Extension 3a: not in any known range
        presenter.prepareFailView("We don't know where " + callNumber.getCode()
                + " is shelved in Robarts. Please ask at a library service desk.");
    }

    private static String formatMessage(String text) {
        return "\"" + text.trim() + "\" is not a valid Library of Congress call number. "
                + "A call number starts with one to three letters and a number, for example "
                + EXAMPLE + ".";
    }
}
