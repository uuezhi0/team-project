package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.FloorSection;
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
    assertEquals(16, sections.size());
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
    assertEquals(16, dao.getFloorSections().size());
  }

  @Test
  void missingFileThrows() {
    assertThrows(UncheckedIOException.class,
        () -> new CsvFloorDataAccessObject("/no_such_file.csv"));
  }

  @Test
  void realDataPlacesBooksOnExpectedFloors() {
    assertEquals("9 Red", locate("BF 698 .M3"));
    assertEquals("10 Yellow", locate("FC 3061 .B4"));
    assertEquals("11 Red", locate("HF5415 .K67 2019"));
    assertEquals("12 Yellow", locate("PL 2658 .E8"));
    assertEquals("13 Blue", locate("PN 1995 .B6"));
    assertEquals("13 Yellow", locate("PS 8600 .A1"));
  }

  /** Runs the whole use case on the real CSV and returns "floor colour", or the error. */
  private static String locate(String callNumber) {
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
      new FindFloorInteractor(new CsvFloorDataAccessObject(), presenter)
              .execute(new FindFloorInputData(callNumber));
      assertNotNull(result[0]);
      return result[0];
  }
}
