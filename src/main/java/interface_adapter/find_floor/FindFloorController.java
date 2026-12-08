package interface_adapter.find_floor;

import use_case.find_floor.FindFloorInputBoundary;
import use_case.find_floor.FindFloorInputData;

/** Passes a call number from the view to the Find Floor use case. */
public class FindFloorController {
  private final FindFloorInputBoundary findFloorInteractor;

  /**
   * Creates a controller that sends lookups to the Find Floor use case.
   *
   * @param findFloorInteractor the use case that finds where a call number is shelved
   */
  public FindFloorController(FindFloorInputBoundary findFloorInteractor) {
    this.findFloorInteractor = findFloorInteractor;
  }

  /**
   * Looks up where a call number is shelved.
   *
   * @param callNumber the call number as the student typed or selected it
   */
  public void execute(String callNumber) {
    findFloorInteractor.execute(new FindFloorInputData(callNumber));
  }
}
