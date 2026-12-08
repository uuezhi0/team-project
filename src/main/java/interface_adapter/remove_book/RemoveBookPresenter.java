package interface_adapter.remove_book;

import interface_adapter.reading_list.ReadingListViewModel;
import use_case.remove_book.RemoveBookOutputBoundary;
import use_case.remove_book.RemoveBookOutputData;

public class RemoveBookPresenter implements RemoveBookOutputBoundary {
    private final ReadingListViewModel readingListViewModel;

    public RemoveBookPresenter(ReadingListViewModel readingListViewModel) {
        this.readingListViewModel = readingListViewModel;
    }

    @Override
    public void prepareSuccessView(RemoveBookOutputData outputData) {
        // clear any previous error messages
        readingListViewModel.getReadingListState().setErrorMessage(null);

        readingListViewModel.getReadingListState().setSuccessMessage("Book removed successfully.");
        readingListViewModel.setBooks(outputData.getBooks());
        readingListViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        readingListViewModel.getReadingListState().setErrorMessage(errorMessage);

        // clear any previous success messages
        readingListViewModel.getReadingListState().setSuccessMessage(null);

        readingListViewModel.notifyStateChanged();
    }
}
