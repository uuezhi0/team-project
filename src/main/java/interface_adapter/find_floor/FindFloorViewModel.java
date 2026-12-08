package interface_adapter.find_floor;

import java.util.ArrayList;
import java.util.List;

/** Holds the Find Floor state and the text shown in the Find Floor view. */
public class FindFloorViewModel {
  public static final String VIEW_NAME = "Find in Robarts";
  public static final String TITLE_LABEL = "Find it in Robarts";
  public static final String CALL_NUMBER_LABEL = "Call number:";
  public static final String FIND_BUTTON_LABEL = "Find";

  private final List<FindFloorViewModelListener> listeners = new ArrayList<>();
  private final FindFloorState findFloorState = new FindFloorState();

  /**
   * Registers a listener to be told whenever the Find Floor state changes.
   *
   * @param listener the view or component to notify
   */
  public void addListener(FindFloorViewModelListener listener) {
    listeners.add(listener);
  }

  /** Tells every listener that the state has changed. */
  public void notifyStateChanged() {
    for (FindFloorViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }

  public FindFloorState getFindFloorState() {
    return findFloorState;
  }
}
