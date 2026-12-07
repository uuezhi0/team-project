package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.FloorSection;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.junit.jupiter.api.Test;
import use_case.find_floor.FindFloorInputData;
import use_case.find_floor.FindFloorInteractor;
import use_case.find_floor.FindFloorOutputBoundary;
import use_case.find_floor.FindFloorOutputData;

public class CsvFloorDataAccessObjectTest {
    @Test
    void loadsEveryRowOfRobartsFloors() {
        final List<FloorSection> sections = new CsvFloorDataAccessObject().getFloorSections();
        assertEquals(22, sections.size());
        final FloorSection first = sections.get(0);
        assertEquals(9, first.getFloor());
        assertEquals("Blue", first.getColour());
        assertEquals("AC 1 A", first.getStart().getCode());
        assertEquals("AP 56 G", first.getEnd().getCode());
    }

    @Test
    void returnsCopyOfSections() {
        final CsvFloorDataAccessObject dao = new CsvFloorDataAccessObject();
        dao.getFloorSections().clear();
        assertEquals(22, dao.getFloorSections().size());
    }

    @Test
    void missingFileThrows() {
        assertThrows(UncheckedIOException.class,
                () -> new CsvFloorDataAccessObject("/no_such_file.csv"));
    }

    @Test
    void realDataPlacesBooksOnExpectedFloors() throws IOException {
        assertEquals("9 Red", locate("BF 698 .M3"));
        assertEquals("10 Yellow", locate("FC 3061 .B4"));
        assertEquals("11 Red", locate("HF5415 .K67 2019"));
        assertEquals("12 Yellow", locate("PL 2658 .E8"));
        assertEquals("13 Blue", locate("PN 1995 .B6"));
        assertEquals("13 Yellow", locate("PS 8600 .A1"));
        assertEquals("13 Yellow", locate("Z 665 .A1"));
        assertEquals("13 Yellow", locate("TR 183 .A1"));
        assertEquals("13 Yellow", locate("U 21 .A1"));
        assertEquals("13 Yellow", locate("VM 15 .A1"));
        assertEquals("12 Blue", locate("LB 1025 .A1"));
        assertEquals("12 Blue", locate("NA 2500 .A1"));
    }

    @Test
    void realDataPlacesCallNumberPastLastSignOfEachFloor() throws IOException {
        // Each floor's last range-end sign (photographed Dec 2026),
        // a call number on it, and one just after it
        assertEquals("9 Blue", locate("D 1050 .E5"));     // D 1050 E
        assertEquals("9 Blue", locate("D 1051"));
        assertEquals("10 Yellow", locate("FC 4349 .A1"));  // FC 4349
        assertEquals("10 Yellow", locate("FC 4350"));
        assertEquals("11 Yellow", locate("KZD 4326 .S5")); // KZD 4326 S
        assertEquals("11 Yellow", locate("KZD 4327"));
        assertEquals("12 Yellow", locate("PM 9001 .M5"));  // PM 9001 M
        assertEquals("12 Yellow", locate("PM 9002"));
        assertEquals("13 Yellow", locate("ZA 5078 .G5"));  // ZA 5078 G
        assertEquals("13 Yellow", locate("ZA 5079"));
    }

    @Test
    void realDataDoesNotPlaceClassesRobartsDoesNotHave() throws IOException {
        // Classes missing from the floor directory, e.g. M (music) and Q (science)
        for (String callNumber : new String[]{
                "ML 410 .B4", "PZ 7 .A1", "QA76.73 .J38", "R 100 .A1", "TS 155 .A1"}) {
            assertTrue(locate(callNumber).contains("ask at a library service desk"), callNumber);
        }
    }

    @Test
    void realDataRejectsClassesThatDontExist() throws IOException {
        // UJ sorts just past Robarts' U–UH section, but U stops at UH;
        // W is the National Library of Medicine's scheme, not LC
        for (String callNumber : new String[]{"UJ 1 .A1", "W 100 .A1"}) {
            assertTrue(locate(callNumber).contains("isn't a Library of Congress class"), callNumber);
        }
    }

    /**
     * Runs the whole use case on the real CSV and returns "floor colour", or the error.
     */
    private static String locate(String callNumber) throws IOException {
        final String[] result = new String[1];
        final FindFloorOutputBoundary presenter = new FindFloorOutputBoundary() {
            @Override
            public void prepareSuccessView(FindFloorOutputData data) {
                result[0] = data.getFloor() + " " + data.getColour();
            }

            @Override
            public void prepareFailView(String errorMessage) {
                result[0] = errorMessage;
            }
        };
        new FindFloorInteractor(new CsvFloorDataAccessObject(), new ClassificationCsvReader(), presenter)
                .execute(new FindFloorInputData(callNumber));
        assertNotNull(result[0]);
        return result[0];
    }
}
