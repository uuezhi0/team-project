package interface_adapter.load_reading_list;


import interface_adapter.reading_list.ReadingListViewModel;
import use_case.load_reading_list.LoadReadingListOutputBoundary;
import use_case.load_reading_list.LoadReadingListOutputData;

public class LoadReadingListPresenter
        implements LoadReadingListOutputBoundary {
    private final ReadingListViewModel readingListViewModel;

    public LoadReadingListPresenter(ReadingListViewModel readingListViewModel) {
        this.readingListViewModel = readingListViewModel;
    }

    // restore saved books without displaying save config
    @Override
    public void prepareSuccessView(LoadReadingListOutputData outputData) {
        readingListViewModel.getReadingListState().setErrorMessage(null);
        readingListViewModel.getReadingListState().setSuccessMessage(null);
        readingListViewModel.setBooks(outputData.getBooks());
        readingListViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        readingListViewModel.getReadingListState().setErrorMessage(errorMessage);
        readingListViewModel.getReadingListState().setSuccessMessage(null);
        readingListViewModel.notifyStateChanged();
    }
}
