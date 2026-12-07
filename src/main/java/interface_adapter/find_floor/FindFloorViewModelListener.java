package interface_adapter.find_floor;

/**
 * Something that redraws itself when the Find Floor state changes.
 */

public interface FindFloorViewModelListener {
    /**
     * Called after the Find Floor state has changed.
     */
    void stateChanged();
}
