package use_case.find_floor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.CallNumber;
import entity.FloorSection;
import entity.Classification;
import use_case.call_number_classification.ClassificationDataAccessInterface;
import java.util.List;
import org.junit.jupiter.api.Test;

public class FindFloorInteractorTest {
    /** Floor 11 from robarts_floors.csv, kept in memory so the test needs no file. */
    private static final FindFloorDataAccessInterface FLOOR_11 = () -> List.of(
            section(11, "Blue", "G", "HD 1445 B"),
            section(11, "Red", "HD 1445 B", "HT 151 C"),
            section(11, "Yellow", "HT 151 E", "KZD 4326 S"));

    private static FloorSection section(int floor, String colour, String start, String end) {
        return new FloorSection(floor, colour, new CallNumber(start), new CallNumber(end));
    }

    /** The classes these tests use, kept in memory so the test needs no file. DY is left out on purpose. */
    private static final ClassificationDataAccessInterface CLASSES = () -> List.of(
            cls("F", "History of the Americas"),
            cls("G", "Geography"),
            cls("HD", "Industries"),
            cls("HF", "Commerce"),
            cls("HT", "Communities"),
            cls("KZD", "Space law"),
            cls("L", "Education"),
            cls("QA", "Mathematics"));

    private static Classification cls(String prefix, String subject) {
        return new Classification(prefix, prefix, 0, 0, subject, "", false, false);
    }

    /** Records what the interactor sends, so each test can check it. */
    private static class RecordingPresenter implements FindFloorOutputBoundary {
        private FindFloorOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(FindFloorOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private static RecordingPresenter run(String callNumber) {
        final RecordingPresenter presenter = new RecordingPresenter();
        new FindFloorInteractor(FLOOR_11, CLASSES, presenter).execute(new FindFloorInputData(callNumber));
        return presenter;
    }

    @Test
    void findsFloorAndRangeForCallNumber() {
        final RecordingPresenter presenter = run("HF5415 .K67 2019");
        assertNull(presenter.error);
        assertEquals("HF5415 .K67 2019", presenter.success.getCallNumber());
        assertEquals(11, presenter.success.getFloor());
        assertEquals("Red", presenter.success.getColour());
        assertEquals("HD 1445 B", presenter.success.getRangeStart());
        assertEquals("HT 151 C", presenter.success.getRangeEnd());
    }

    @Test
    void acceptsLowercaseAndExtraSpaces() {
        final RecordingPresenter presenter = run("  hf5415   .k67 ");
        assertEquals("HF5415 .K67", presenter.success.getCallNumber());
        assertEquals("Red", presenter.success.getColour());
    }

    @Test
    void callNumberJustBeforeSectionBoundaryStaysInEarlierSection() {
        assertEquals("Blue", run("HD1445 .A3").success.getColour());
    }

    @Test
    void callNumberCoveredByShortenedEndIsFound() {
        // The Blue section ends at "HD 1445 B", which covers HD1445 .B5
        assertEquals("Blue", run("HD1445 .B5").success.getColour());
    }

    @Test
    void classOnlyStartCoversWholeClass() {
        assertEquals("Blue", run("G70 .A1").success.getColour());
    }

    @Test
    void blankInputAsksForCallNumber() {
        final RecordingPresenter presenter = run("   ");
        assertNull(presenter.success);
        assertTrue(presenter.error.startsWith("Enter a call number"));
    }

    @Test
    void nullInputAsksForCallNumber() {
        assertTrue(run(null).error.startsWith("Enter a call number"));
    }

    @Test
    void invalidCallNumberExplainsFormat() {
        final RecordingPresenter presenter = run("123 abc");
        assertNull(presenter.success);
        assertTrue(presenter.error.contains("not a valid Library of Congress call number"));
        assertTrue(presenter.error.contains(FindFloorInteractor.EXAMPLE));
    }

    @Test
    void wordWithoutClassNumberIsInvalid() {
        // "HELLO" is rejected by CallNumber: letters with no class number must stand alone
        assertTrue(run("hello").error.contains("not a valid"));
    }

    @Test
    void callNumberInGapBetweenSectionsGoesToEarlierSection() {
        // Between the Red end (HT 151 C) and the Yellow start (HT 151 E)
        final RecordingPresenter presenter = run("HT151 .D4");
        assertNull(presenter.error);
        assertEquals(11, presenter.success.getFloor());
        assertEquals("Red", presenter.success.getColour());
    }

    @Test
    void callNumberOnSharedBoundaryGoesToEarlierSection() {
        // Blue ends and Red starts at "HD 1445 B"
        assertEquals("Blue", run("HD1445 .B").success.getColour());
    }

    @Test
    void callNumberJustAfterSharedBoundaryGoesToLaterSection() {
        assertEquals("Red", run("HD1445 .C2").success.getColour());
    }

    @Test
    void callNumberBeforeFirstSectionIsUnknown() {
        // Floor 11 starts at "G"; F comes before it
        final RecordingPresenter presenter = run("F1001 .A1");
        assertNull(presenter.success);
        assertTrue(presenter.error.contains("ask at a library service desk"));
    }

    @Test
    void callNumberPastLastSignGoesToLastSectionOfItsClass() {
        // After the Yellow end (KZD 4326 S), still in class KZD. KZD5000 still goes to Yellow.
        assertEquals("Yellow", run("KZD5000 .A1").success.getColour());
    }

    @Test
    void classAfterLastSectionIsUnknown() {
        // L is not on floor 11
        final RecordingPresenter presenter = run("L100 .A1");
        assertNull(presenter.success);
        assertTrue(presenter.error.contains("ask at a library service desk"));
    }

    @Test
    void callNumberOutsideAllSectionsIsUnknown() {
        final RecordingPresenter presenter = run("QA76.73 .J38");
        assertNull(presenter.success);
        assertTrue(presenter.error.contains("QA76.73 .J38"));
    }

    @Test
    void classThatDoesNotExistIsRejectedNotPlaced() {
        // DY isn't a real class, but it sorts between real signs, so without the class check it landed on a floor
        final RecordingPresenter presenter = run("DY12 .A5");
        assertNull(presenter.success);
        assertTrue(presenter.error.contains("isn't a Library of Congress class"));
    }

    @Test
    void realClassRobartsDoesNotShelveNamesTheSubject() {
        final RecordingPresenter presenter = run("QA76.73 .J38");
        assertNull(presenter.success);
        assertTrue(presenter.error.contains("Mathematics"));
    }
}