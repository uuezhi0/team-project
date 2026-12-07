package use_case.find_floor;

import entity.CallNumber;
import entity.FloorSection;
import entity.Classification;
import use_case.call_number_classification.ClassificationDataAccessInterface;
import java.util.List;

/**
 * Finds which floor of the Robarts stacks shelves a call number.
 */
public class FindFloorInteractor implements FindFloorInputBoundary {
    static final String EXAMPLE = "PN6728 .P4 S245515 2013";

    private final FindFloorDataAccessInterface floorDataAccess;
    private final ClassificationDataAccessInterface classificationDataAccess;
    private final FindFloorOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param floorDataAccess where the floor sections come from
     * @param classificationDataAccess where the Library of Congress classes come from
     * @param presenter       where the result is sent
     */
    public FindFloorInteractor(FindFloorDataAccessInterface floorDataAccess,
                               ClassificationDataAccessInterface classificationDataAccess,
                               FindFloorOutputBoundary presenter) {
        this.floorDataAccess = floorDataAccess;
        this.classificationDataAccess = classificationDataAccess;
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

        // Step 2b: check its class exists (extension 2b). This must come before
        // the section search: a made-up class like DY sorts between real signs
        // (DT ... FC) and would otherwise be placed on a floor
        final String letters = callNumber.getClassLetters();
        final String subject = findSubject(letters);
        if (subject == null) {
            presenter.prepareFailView(letters + " isn't a Library of Congress class, so "
                    + callNumber.getCode() + " can't be a real call number. Check it for typos.");
            return;
        }

        // Step 3: find the section whose range includes it.
        final FloorSection section = findSection(floorDataAccess.getFloorSections(), callNumber);
        if (section == null) {
            // Extension 3a: a real class that Robarts doesn't shelve in its stacks
            presenter.prepareFailView("Robarts doesn't shelve " + callNumber.getCode() + " (" + subject
                    + ") in its stacks. It may be in another U of T library; please ask at a library service desk.");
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
     * Finds the subject of the broadest class with the given letters.
     * The classifications list broad classes before narrower ones, so the
     * first match is the broadest, e.g. "Mathematics" for QA.
     *
     * @param classLetters the class letters of a call number, e.g. "QA"
     * @return the subject, or null if no class has these letters
     */
    private String findSubject(String classLetters) {
        for (Classification classification : classificationDataAccess.getAllClassifications()) {
            if (classification.getPrefix().equals(classLetters)) {
                return classification.getSubject();
            }
        }
        return null;
    }

    /**
     * Finds the section that shelves a call number. A call number on a shared
     * boundary goes to the first section that contains it. A call number after
     * a section's end but still in the same class (e.g. "HT 151 D4" after
     * "HT 151 C", or "D 1051" after "D 1050 E") goes to that section.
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

        // Step 2: otherwise it may be past the last sign of its class. Find the
        // section with the latest start at or before it
        FloorSection before = null;
        for (FloorSection section : sections) {
            if (section.startsAtOrBefore(callNumber)
                    && (before == null || section.getStart().compareTo(before.getStart()) > 0)) {
                before = section;
            }
        }

        // Step 3: only use it if that section ends in the same class, e.g. "HT 151 D4"
        // after "HT 151 C", or "D 2000" after "D 1050 E". A different class, like M
        // after "LT", is a class Robarts doesn't have
        if (before != null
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