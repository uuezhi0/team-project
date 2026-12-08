package interface_adapter.find_floor;

import interface_adapter.ViewManagerModel;
import use_case.find_floor.FindFloorOutputBoundary;
import use_case.find_floor.FindFloorOutputData;

/**
 * Puts the Find Floor result into the view model and switches to the Find Floor view, so the result
 * shows even when the lookup started from another view.
 */
public class FindFloorPresenter implements FindFloorOutputBoundary {
  private final ViewManagerModel viewManagerModel;
  private final FindFloorViewModel findFloorViewModel;

  /**
   * Creates a presenter that updates the Find Floor view.
   *
   * @param viewManagerModel switches which view is on screen
   * @param findFloorViewModel holds the state the Find Floor view displays
   */
  public FindFloorPresenter(
      ViewManagerModel viewManagerModel, FindFloorViewModel findFloorViewModel) {
    this.viewManagerModel = viewManagerModel;
    this.findFloorViewModel = findFloorViewModel;
  }

  @Override
  public void prepareSuccessView(FindFloorOutputData outputData) {
    final FindFloorState state = findFloorViewModel.getFindFloorState();
    state.setCallNumber(outputData.getCallNumber());
    state.setLocation(
        outputData.getFloor(),
        outputData.getColour(),
        outputData.getRangeStart(),
        outputData.getRangeEnd());
    showFindFloorView();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    findFloorViewModel.getFindFloorState().setError(errorMessage);
    showFindFloorView();
  }

  private void showFindFloorView() {
    findFloorViewModel.notifyStateChanged();
    viewManagerModel.setState(FindFloorViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }
}
