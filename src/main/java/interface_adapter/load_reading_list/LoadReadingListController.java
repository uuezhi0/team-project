package interface_adapter.load_reading_list;

import use_case.load_reading_list.LoadReadingListInputBoundary;

public class LoadReadingListController {
    private final LoadReadingListInputBoundary loadReadingListInteractor;

    public LoadReadingListController(LoadReadingListInputBoundary loadReadingListInteractor) {
        this.loadReadingListInteractor = loadReadingListInteractor;
    }

    public void execute() {
        loadReadingListInteractor.execute();
    }
}
